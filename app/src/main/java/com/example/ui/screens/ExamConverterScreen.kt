package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.caps.ApprovalStatus
import com.example.data.caps.CapsQuestion
import com.example.data.caps.Grade
import com.example.data.converter.ConversionResult
import com.example.data.converter.ExamPaperConverter
import com.example.data.repository.QuestionRepository
import com.example.ui.components.EditQuestionDialog
import com.example.ui.components.QuestionCard
import com.example.ui.theme.AlgebrainPurpleContainer
import com.example.ui.theme.AlgebrainPurplePrimary
import com.example.ui.theme.StatusAiGenerated
import com.example.ui.theme.StatusAiGeneratedContainer
import com.example.ui.theme.StatusTeacherApproved
import kotlinx.coroutines.launch

@Composable
fun ExamConverterScreen(
    repository: QuestionRepository,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val converter = remember { ExamPaperConverter(context) }

    var isProcessing by remember { mutableStateOf(false) }
    var conversionResult by remember { mutableStateOf<ConversionResult?>(null) }
    var editingQuestion by remember { mutableStateOf<CapsQuestion?>(null) }
    var manualInputExpanded by remember { mutableStateOf(false) }
    var pastedExamText by remember { mutableStateOf("") }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            isProcessing = true
            scope.launch {
                val fileName = queryFileName(context, uri) ?: "exam_paper.pdf"
                try {
                    val result = converter.convertDocument(uri, fileName)
                    conversionResult = result
                    Toast.makeText(
                        context,
                        "Extracted ${result.questions.size} question(s) from $fileName",
                        Toast.LENGTH_SHORT
                    ).show()
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "Document read error: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    isProcessing = false
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
            // Hero Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AlgebrainPurpleContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Exam Paper Converter",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AlgebrainPurplePrimary
                                )
                            )
                            Text(
                                text = "Convert PDF and DOCX examination papers into structured CAPS assessments",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Converter",
                            tint = AlgebrainPurplePrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }

        // Upload Action Area
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(AlgebrainPurpleContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileUpload,
                            contentDescription = "Upload",
                            tint = AlgebrainPurplePrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Upload Exam Paper (PDF or DOCX)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Extracts questions, marks, topics, and builds full marking memoranda",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            filePickerLauncher.launch(
                                arrayOf(
                                    "application/pdf",
                                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                    "application/msword",
                                    "text/plain"
                                )
                            )
                        },
                        enabled = !isProcessing,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AlgebrainPurplePrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing Document & Extracting Math...")
                        } else {
                            Icon(Icons.Default.FileUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Select Examination Paper")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Sample Exam Paper button (allows instant testing in emulator)
                    OutlinedButton(
                        onClick = {
                            val sampleExam = """
                            DEPARTMENT OF BASIC EDUCATION
                            NATIONAL SENIOR CERTIFICATE: MATHEMATICS PAPER 1 (GRADE 12)
                            
                            QUESTION 1
                            1.1 Solve for x:
                            1.1.1 3x² - 5x - 2 = 0 [3]
                            1.1.2 x² - 4x > 5 [4]
                            1.1.3 √(x + 3) = x - 3 [4]
                            
                            QUESTION 2
                            2.1 Given the geometric series: 72 + 24 + 8 + ...
                            2.1.1 Determine the 8th term (T_8). [2]
                            2.1.2 Calculate the sum to infinity (S_∞). [3]
                            2.1.3 Calculate the minimum value of k for which S_k > 107.9. [4]
                            
                            QUESTION 3
                            3.1 Determine f'(x) from first principles if f(x) = x² - 4x. [5]
                            """.trimIndent()

                            val parsedQuestions = converter.parseQuestionsFromText(sampleExam, Grade.GRADE_12)
                            val paperEntity = com.example.data.db.ExamPaperEntity(
                                id = java.util.UUID.randomUUID().toString(),
                                title = "NSC Mathematics Exemplar Paper 1",
                                grade = "Grade 12",
                                paperType = "Paper 1",
                                sourceFileName = "sample_nsc_maths_paper1.pdf",
                                sourceFileType = "PDF",
                                totalMarks = parsedQuestions.sumOf { it.totalMarks },
                                questionCount = parsedQuestions.size,
                                isScannedOcrNeeded = false,
                                createdAt = System.currentTimeMillis()
                            )
                            conversionResult = ConversionResult(
                                paper = paperEntity,
                                questions = parsedQuestions,
                                extractedRawText = sampleExam,
                                isScannedOcrNeeded = false
                            )
                            Toast.makeText(context, "Loaded Sample NSC Exam Paper (Grade 12)", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Load Sample NSC Exam Paper for Testing")
                    }
                }
            }
        }

        // Scanned Document OCR Warning Card
        conversionResult?.let { result ->
            if (result.isScannedOcrNeeded) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = StatusAiGeneratedContainer),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusAiGenerated)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "OCR Alert",
                                    tint = StatusAiGenerated,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Scanned Document Detected (OCR Required)",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = result.ocrNoticeMessage
                                    ?: "This file appears to be a scanned image or photograph of an examination paper without selectable text. Scanned physical documents require optical character recognition (OCR) before automated extraction.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Action options: 1) Upload a digital PDF/Word document with selectable text, or 2) Paste exam question text directly below into the manual editor.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Manual Paste Section Toggle
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { manualInputExpanded = !manualInputExpanded }
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = "Paste",
                        tint = AlgebrainPurplePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Or Paste Exam Paper Questions Directly",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = if (manualInputExpanded) "Hide" else "Open",
                    color = AlgebrainPurplePrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            AnimatedVisibility(visible = manualInputExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    OutlinedTextField(
                        value = pastedExamText,
                        onValueChange = { pastedExamText = it },
                        label = { Text("Paste Question Paper Text (CAPS Format)") },
                        placeholder = { Text("QUESTION 1\n1.1 Solve for x: 2x² - 3x - 2 = 0 [3]\n...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (pastedExamText.isNotBlank()) {
                                val parsed = converter.parseQuestionsFromText(pastedExamText, Grade.GRADE_12)
                                val paperEntity = com.example.data.db.ExamPaperEntity(
                                    id = java.util.UUID.randomUUID().toString(),
                                    title = "Pasted Exam Paper",
                                    grade = "Grade 12",
                                    paperType = "Paper 1",
                                    sourceFileName = "manual_input.txt",
                                    sourceFileType = "TEXT",
                                    totalMarks = parsed.sumOf { it.totalMarks },
                                    questionCount = parsed.size,
                                    isScannedOcrNeeded = false,
                                    createdAt = System.currentTimeMillis()
                                )
                                conversionResult = ConversionResult(
                                    paper = paperEntity,
                                    questions = parsed,
                                    extractedRawText = pastedExamText,
                                    isScannedOcrNeeded = false
                                )
                                Toast.makeText(context, "Parsed ${parsed.size} questions from text", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AlgebrainPurplePrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Parse Pasted Questions")
                    }
                }
            }
        }

        // Extracted Questions Review
        conversionResult?.let { result ->
            if (result.questions.isNotEmpty()) {
                item {
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "EXTRACTED QUESTIONS (${result.questions.size})",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AlgebrainPurplePrimary,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            Text(
                                text = "${result.paper.title} • Total: ${result.paper.totalMarks} Marks",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = {
                                scope.launch {
                                    repository.saveConvertedPaper(result.paper, result.questions)
                                    Toast.makeText(
                                        context,
                                        "Saved all ${result.questions.size} questions to Question Bank!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusTeacherApproved)
                        ) {
                            Icon(Icons.Default.BookmarkAdded, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save All", fontSize = 13.sp)
                        }
                    }
                }

                items(result.questions) { q ->
                    QuestionCard(
                        question = q,
                        onEditClick = { editingQuestion = q },
                        onToggleApproval = {
                            val newStatus = if (q.approvalStatus == ApprovalStatus.TEACHER_APPROVED)
                                ApprovalStatus.AI_GENERATED else ApprovalStatus.TEACHER_APPROVED
                            scope.launch {
                                repository.updateApproval(q.id, newStatus, "Teacher reviewed extracted exam item")
                                conversionResult = conversionResult?.copy(
                                    questions = result.questions.map {
                                        if (it.id == q.id) it.copy(approvalStatus = newStatus) else it
                                    }
                                )
                            }
                        },
                        onDeleteClick = {
                            conversionResult = conversionResult?.copy(
                                questions = result.questions.filter { it.id != q.id }
                            )
                        },
                        onShareClick = {
                            val sendIntent = android.content.Intent().apply {
                                action = android.content.Intent.ACTION_SEND
                                putExtra(
                                    android.content.Intent.EXTRA_TEXT,
                                    "${q.questionNumber} [${q.totalMarks} Marks]\n${q.grade.displayName} - ${q.topicName}\n\n${q.questionStem}\n\n" +
                                    q.subQuestions.joinToString("\n") { "${it.subNumber} ${it.questionText} [${it.marks}]" } +
                                    "\n\nMEMORANDUM:\n${q.markingMemorandum}"
                                )
                                type = "text/plain"
                            }
                            context.startActivity(android.content.Intent.createChooser(sendIntent, "Share Question"))
                        }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Modal dialog for editing
    editingQuestion?.let { question ->
        EditQuestionDialog(
            question = question,
            onDismiss = { editingQuestion = null },
            onSave = { updated ->
                conversionResult = conversionResult?.let { res ->
                    res.copy(questions = res.questions.map { if (it.id == updated.id) updated else it })
                }
                scope.launch {
                    repository.saveQuestion(updated)
                }
                editingQuestion = null
                Toast.makeText(context, "Saved changes to ${updated.questionNumber}", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

private fun queryFileName(context: android.content.Context, uri: Uri): String? {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) {
                    result = it.getString(index)
                }
            }
        }
    }
    if (result == null) {
        result = uri.path
        val cut = result?.lastIndexOf('/')
        if (cut != null && cut != -1) {
            result = result?.substring(cut + 1)
        }
    }
    return result
}
