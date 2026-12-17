package com.example.data.converter

import android.content.Context
import android.net.Uri
import com.example.data.caps.ApprovalStatus
import com.example.data.caps.CapsQuestion
import com.example.data.caps.Difficulty
import com.example.data.caps.Grade
import com.example.data.caps.SubQuestionDto
import com.example.data.db.ExamPaperEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.UUID
import java.util.zip.ZipInputStream

data class ConversionResult(
    val paper: ExamPaperEntity,
    val questions: List<CapsQuestion>,
    val extractedRawText: String,
    val isScannedOcrNeeded: Boolean,
    val ocrNoticeMessage: String? = null
)

class ExamPaperConverter(private val context: Context) {

    suspend fun convertDocument(uri: Uri, fileName: String): ConversionResult = withContext(Dispatchers.IO) {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        val rawText: String
        var scannedOcrNeeded = false
        var ocrMessage: String? = null

        when (extension) {
            "docx" -> {
                rawText = extractTextFromDocx(uri)
                if (rawText.isBlank() || rawText.length < 30) {
                    scannedOcrNeeded = true
                    ocrMessage = "Scanned document detected: OCR required. The DOCX file contains no readable text paragraphs."
                }
            }
            "pdf" -> {
                val extracted = extractTextFromPdf(uri)
                rawText = extracted.text
                if (extracted.isLikelyScanned || rawText.trim().length < 40) {
                    scannedOcrNeeded = true
                    ocrMessage = "Scanned document detected: OCR required. This PDF appears to be a scanned document or photograph without an embedded text layer. Please upload a digital PDF, a DOCX file, or paste text directly."
                }
            }
            else -> {
                // Plain text or fallback
                rawText = readPlainText(uri)
                if (rawText.isBlank()) {
                    scannedOcrNeeded = true
                    ocrMessage = "Scanned document detected: OCR required. File is empty or not readable."
                }
            }
        }

        // Detect Grade, Paper, and Questions from text
        val detectedGrade = detectGrade(rawText)
        val detectedPaper = detectPaper(rawText)
        val extractedQuestions = parseQuestionsFromText(rawText, detectedGrade)

        val totalMarks = extractedQuestions.sumOf { it.totalMarks }
        val paperId = UUID.randomUUID().toString()

        val paperEntity = ExamPaperEntity(
            id = paperId,
            title = fileName.substringBeforeLast('.').replace("_", " ").replace("-", " ").capitalizeWords(),
            grade = detectedGrade.displayName,
            paperType = detectedPaper,
            sourceFileName = fileName,
            sourceFileType = extension.uppercase(),
            totalMarks = if (totalMarks > 0) totalMarks else 50,
            questionCount = extractedQuestions.size,
            isScannedOcrNeeded = scannedOcrNeeded,
            createdAt = System.currentTimeMillis()
        )

        ConversionResult(
            paper = paperEntity,
            questions = extractedQuestions.map { it.copy(paperId = paperId) },
            extractedRawText = rawText,
            isScannedOcrNeeded = scannedOcrNeeded,
            ocrNoticeMessage = ocrMessage
        )
    }

    private fun extractTextFromDocx(uri: Uri): String {
        val sb = StringBuilder()
        context.contentResolver.openInputStream(uri)?.use { stream ->
            ZipInputStream(stream).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (entry.name == "word/document.xml") {
                        val factory = XmlPullParserFactory.newInstance()
                        val parser = factory.newPullParser()
                        parser.setInput(zip, "UTF-8")
                        var eventType = parser.eventType
                        while (eventType != XmlPullParser.END_DOCUMENT) {
                            if (eventType == XmlPullParser.START_TAG) {
                                if (parser.name == "t") {
                                    val text = parser.nextText()
                                    sb.append(text)
                                } else if (parser.name == "p") {
                                    sb.append("\n")
                                }
                            }
                            eventType = parser.next()
                        }
                        break
                    }
                    entry = zip.nextEntry
                }
            }
        }
        return sb.toString().trim()
    }

    private data class PdfExtractResult(val text: String, val isLikelyScanned: Boolean)

    private fun extractTextFromPdf(uri: Uri): PdfExtractResult {
        val sb = StringBuilder()
        var textObjectsFound = 0
        var totalBytesRead = 0

        context.contentResolver.openInputStream(uri)?.use { stream ->
            val reader = BufferedReader(InputStreamReader(stream, Charsets.ISO_8859_1))
            var inTextObject = false
            var line: String? = reader.readLine()
            var linesCount = 0

            while (line != null && linesCount < 6000) {
                linesCount++
                totalBytesRead += line.length

                // Standard PDF literal text extraction
                if (line.contains("BT")) {
                    inTextObject = true
                }
                if (line.contains("ET")) {
                    inTextObject = false
                }

                // Look for text operators: (Text) Tj, [(T) (e) (x) (t)] TJ
                val tjRegex = Regex("""\(([^()]*)\)\s*Tj""")
                tjRegex.findAll(line).forEach { match ->
                    val txt = match.groupValues[1]
                    if (txt.isNotBlank()) {
                        sb.append(cleanPdfString(txt)).append(" ")
                        textObjectsFound++
                    }
                }

                val tjArrayRegex = Regex("""\[(.*?)\]\s*TJ""")
                tjArrayRegex.findAll(line).forEach { match ->
                    val arrayContent = match.groupValues[1]
                    val subMatches = Regex("""\(([^()]*)\)""").findAll(arrayContent)
                    subMatches.forEach { sub ->
                        val txt = sub.groupValues[1]
                        if (txt.isNotBlank()) {
                            sb.append(cleanPdfString(txt)).append(" ")
                            textObjectsFound++
                        }
                    }
                }

                line = reader.readLine()
            }
        }

        val extracted = sb.toString().trim()
        val isScanned = textObjectsFound < 5 || extracted.length < 50
        return PdfExtractResult(text = extracted, isLikelyScanned = isScanned)
    }

    private fun cleanPdfString(raw: String): String {
        return raw.replace("\\(", "(")
            .replace("\\)", ")")
            .replace("\\n", "\n")
            .replace("\\r", "")
            .replace("\\t", " ")
    }

    private fun readPlainText(uri: Uri): String {
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream)).readText()
        } ?: ""
    }

    private fun detectGrade(text: String): Grade {
        val lower = text.lowercase()
        return when {
            lower.contains("grade 12") || lower.contains("gr 12") || lower.contains("grade twelve") || lower.contains("calculus") -> Grade.GRADE_12
            lower.contains("grade 11") || lower.contains("gr 11") || lower.contains("grade eleven") -> Grade.GRADE_11
            lower.contains("grade 10") || lower.contains("gr 10") || lower.contains("grade ten") -> Grade.GRADE_10
            else -> Grade.GRADE_12 // Default to senior NSC grade
        }
    }

    private fun detectPaper(text: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("paper 2") || lower.contains("p2") || lower.contains("geometry") || lower.contains("trigonometry") -> "Paper 2"
            else -> "Paper 1"
        }
    }

    fun parseQuestionsFromText(text: String, grade: Grade): List<CapsQuestion> {
        if (text.isBlank()) return emptyList()

        // Match QUESTION 1, QUESTION 2, etc.
        val questionRegex = Regex("""(?i)(?:QUESTION|VRAAG)\s*(\d+)[:.\s]*(.*?)(?=(?:QUESTION|VRAAG)\s*\d+|$)""", RegexOption.DOT_MATCHES_ALL)
        val matches = questionRegex.findAll(text).toList()

        if (matches.isNotEmpty()) {
            return matches.mapIndexed { index, match ->
                val qNum = "QUESTION ${match.groupValues[1]}"
                val qBody = match.groupValues[2].trim()
                parseSingleQuestionBody(qNum, qBody, grade, index)
            }
        }

        // If no explicit QUESTION markers, split by numbered paragraphs 1., 2., 3.
        val numberedRegex = Regex("""(?m)^\s*(\d+)\.\s+(.*?)(?=^\s*\d+\.\s+|$)""", RegexOption.DOT_MATCHES_ALL)
        val numMatches = numberedRegex.findAll(text).toList()
        if (numMatches.isNotEmpty()) {
            return numMatches.mapIndexed { index, match ->
                val qNum = "QUESTION ${match.groupValues[1]}"
                val qBody = match.groupValues[2].trim()
                parseSingleQuestionBody(qNum, qBody, grade, index)
            }
        }

        // Fallback: return whole content as single structured question
        return listOf(
            parseSingleQuestionBody("QUESTION 1", text, grade, 0)
        )
    }

    private fun parseSingleQuestionBody(
        qNum: String,
        body: String,
        grade: Grade,
        index: Int
    ): CapsQuestion {
        // Look for sub-questions like 1.1, 1.2 or 1.1.1
        val subRegex = Regex("""(?m)^\s*(\d+\.\d+(?:\.\d+)?)\s+(.*?)(?=^\s*\d+\.\d+(?:\.\d+)?\s+|(?:\[\s*\d+\s*\])|$)""", RegexOption.DOT_MATCHES_ALL)
        val subMatches = subRegex.findAll(body).toList()

        val subQuestions = if (subMatches.isNotEmpty()) {
            subMatches.map { sm ->
                val subNum = sm.groupValues[1]
                val subText = sm.groupValues[2].trim()
                val marksMatch = Regex("""\[\s*(\d+)\s*(?:marks)?\s*\]""").find(subText)
                val marks = marksMatch?.groupValues?.get(1)?.toIntOrNull() ?: 3
                val cleanText = subText.replace(Regex("""\[\s*\d+\s*(?:marks)?\s*\]"""), "").trim()

                SubQuestionDto(
                    subNumber = subNum,
                    questionText = cleanText,
                    marks = marks,
                    expectedAnswer = "Editable expected solution for $subNum",
                    workedSolution = "Step-by-step worked solution for $subNum:\n1. Apply relevant CAPS formula/rule\n2. Substitute values and simplify\n3. Final result",
                    markingMemo = listOf(
                        "✓ Correct formula / initial step",
                        "✓ Accurate substitution and algebraic manipulation",
                        "✓ Final answer with correct notation"
                    )
                )
            }
        } else {
            val marksMatch = Regex("""\[\s*(\d+)\s*(?:marks)?\s*\]""").find(body)
            val marks = marksMatch?.groupValues?.get(1)?.toIntOrNull() ?: 6
            listOf(
                SubQuestionDto(
                    subNumber = "1.1",
                    questionText = body.take(300),
                    marks = marks,
                    expectedAnswer = "Solution extracted from exam paper.",
                    workedSolution = "Worked steps for extracted question:\n$body",
                    markingMemo = listOf("✓ Method", "✓ Simplification", "✓ Accuracy [Answer]")
                )
            )
        }

        val totalMarks = subQuestions.sumOf { it.marks }
        val detectedTopic = inferTopicName(body, grade)

        return CapsQuestion(
            questionNumber = qNum,
            grade = grade,
            topicId = detectedTopic.first,
            topicName = detectedTopic.second,
            subtopicName = "Converted Exam Paper Item",
            difficulty = Difficulty.MEDIUM,
            questionStem = body.lines().firstOrNull()?.take(150) ?: "Answer the following question:",
            totalMarks = totalMarks,
            subQuestions = subQuestions,
            workedSolution = subQuestions.joinToString("\n\n") { "${it.subNumber}:\n${it.workedSolution}" },
            markingMemorandum = subQuestions.joinToString("\n\n") { sub ->
                "${sub.subNumber} [${sub.marks} marks]:\n" + sub.markingMemo.joinToString("\n") { "  $it" }
            },
            approvalStatus = ApprovalStatus.AI_GENERATED,
            teacherNotes = "Converted from uploaded examination paper. Edit and verify calculations before approving."
        )
    }

    private fun inferTopicName(text: String, grade: Grade): Pair<String, String> {
        val lower = text.lowercase()
        return when {
            lower.contains("calculus") || lower.contains("derivative") || lower.contains("first principles") || lower.contains("tangent") ->
                Pair("g12_calculus", "Differential Calculus")
            lower.contains("sequence") || lower.contains("series") || lower.contains("arithmetic") || lower.contains("geometric") || lower.contains("sigma") ->
                Pair("g12_sequences", "Sequences & Series")
            lower.contains("trig") || lower.contains("sin") || lower.contains("cos") || lower.contains("tan") ->
                Pair("trig", "Trigonometry")
            lower.contains("circle") || lower.contains("radius") || lower.contains("chord") || lower.contains("cyclic") ->
                Pair("euclidean", "Euclidean Geometry")
            lower.contains("interest") || lower.contains("annuity") || lower.contains("loan") || lower.contains("inflation") ->
                Pair("finance", "Financial Mathematics")
            lower.contains("factor") || lower.contains("equation") || lower.contains("inequality") ->
                Pair("algebra", "Algebra, Equations & Inequalities")
            else ->
                Pair("general_caps", "CAPS Mathematics")
        }
    }

    private fun String.capitalizeWords(): String {
        return split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
    }
}
