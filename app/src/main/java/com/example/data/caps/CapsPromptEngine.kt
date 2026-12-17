package com.example.data.caps

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object CapsPromptEngine {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    fun getSystemPrompt(): String {
        return """
        You are the Chief Assessment Specialist for the South African Department of Basic Education (DBE) Curriculum and Assessment Policy Statement (CAPS) Mathematics (Grades 10–12).
        
        CRITICAL ASSESSMENT RULES:
        1. All questions MUST strictly align with the South African CAPS curriculum specifications and standard National Senior Certificate (NSC) examination papers (Paper 1 and Paper 2).
        2. Use correct South African mathematical terminology:
           - Use "turning point" (not vertex)
           - Use "number patterns" and "general term T_n" (not a_n)
           - Use "surds" (not radicals)
           - Use "reduction formulae" (180° ± θ, 360° - θ, 90° ± θ)
           - Use "first principles" limit definition: f'(x) = lim(h→0) [f(x+h) - f(x)] / h
           - For rounding, use the CAPS standard: "correct to TWO decimal places, where necessary"
        3. Calculations and answers MUST be verified and mathematically exact.
        4. Every sub-question MUST include:
           - Clear question text
           - Exact mark allocation [e.g. 3 marks]
           - Final expected answer
           - Full step-by-step worked solution
           - Detailed marking memorandum with tick criteria (e.g., "✓ factorisation", "✓ critical values", "✓ correct notation", "✓ answer")
        5. Return ONLY a valid JSON array of Question objects with the following schema:
        [
          {
            "question_number": "QUESTION 1",
            "grade": "Grade 12",
            "topic": "Differential Calculus",
            "subtopic": "First Principles Differentiation",
            "difficulty": "Medium",
            "question_stem": "Answer the following calculus questions:",
            "total_marks": 8,
            "sub_questions": [
              {
                "sub_number": "1.1",
                "question_text": "Determine f'(x) from first principles if f(x) = 2x² - 3x.",
                "marks": 5,
                "expected_answer": "f'(x) = 4x - 3",
                "worked_solution": "f(x+h) = 2(x+h)² - 3(x+h) = 2(x² + 2xh + h²) - 3x - 3h = 2x² + 4xh + 2h² - 3x - 3h\nf(x+h) - f(x) = 4xh + 2h² - 3h\nf'(x) = lim(h→0) [h(4x + 2h - 3)] / h = lim(h→0) (4x + 2h - 3) = 4x - 3",
                "marking_memo": [
                  "✓ substitution of f(x+h)",
                  "✓ simplifying numerator: 4xh + 2h² - 3h",
                  "✓ factorising h out of numerator",
                  "✓ applying limit as h → 0",
                  "✓ final answer 4x - 3"
                ]
              }
            ],
            "full_worked_solution": "...",
            "full_marking_memorandum": "..."
          }
        ]
        Do NOT output conversational text before or after the JSON.
        """.trimIndent()
    }

    fun buildUserPrompt(
        grade: Grade,
        topic: CapsTopic,
        subtopic: CapsSubtopic,
        difficulty: Difficulty,
        numQuestions: Int,
        customTeacherNote: String = ""
    ): String {
        return """
        Generate $numQuestions original South African CAPS Mathematics question(s) for:
        - Grade: ${grade.displayName}
        - Paper: ${topic.paper.label}
        - Topic: ${topic.name}
        - Subtopic: ${subtopic.name} (${subtopic.description})
        - Difficulty: ${difficulty.displayName} (${difficulty.targetCognitiveLevel})
        - Target marks per question: ${subtopic.commonMarksRange.first} to ${subtopic.commonMarksRange.last} marks
        ${if (customTeacherNote.isNotBlank()) "- Teacher instructions: $customTeacherNote" else ""}
        
        Ensure each question has full marking memorandum with tick marks (✓) allocated to specific procedural steps. Return valid JSON only.
        """.trimIndent()
    }

    fun parseResponse(
        rawContent: String,
        fallbackGrade: Grade,
        fallbackTopic: CapsTopic,
        fallbackSubtopic: CapsSubtopic,
        fallbackDifficulty: Difficulty
    ): List<CapsQuestion> {
        // Strip markdown backticks if present
        val cleanJson = cleanJsonString(rawContent)
        val listType = Types.newParameterizedType(List::class.java, QuestionGenerationDto::class.java)
        val adapter = moshi.adapter<List<QuestionGenerationDto>>(listType)

        val dtoList = try {
            adapter.fromJson(cleanJson)
        } catch (e: Exception) {
            // Try single object parsing if returned as single object instead of array
            val singleAdapter = moshi.adapter(QuestionGenerationDto::class.java)
            val single = try {
                singleAdapter.fromJson(cleanJson)
            } catch (e2: Exception) {
                null
            }
            if (single != null) listOf(single) else emptyList()
        }

        if (!dtoList.isNullOrEmpty()) {
            return dtoList.mapIndexed { index, dto ->
                val calcTotalMarks = if (dto.totalMarks > 0) dto.totalMarks else dto.subQuestions.sumOf { it.marks }
                CapsQuestion(
                    questionNumber = if (dto.questionNumber.isNotBlank()) dto.questionNumber else "QUESTION ${index + 1}",
                    grade = fallbackGrade,
                    topicId = fallbackTopic.id,
                    topicName = if (dto.topic.isNotBlank()) dto.topic else fallbackTopic.name,
                    subtopicName = if (dto.subtopic.isNotBlank()) dto.subtopic else fallbackSubtopic.name,
                    difficulty = fallbackDifficulty,
                    questionStem = dto.questionStem,
                    totalMarks = if (calcTotalMarks > 0) calcTotalMarks else 6,
                    subQuestions = dto.subQuestions,
                    workedSolution = if (dto.fullWorkedSolution.isNotBlank()) dto.fullWorkedSolution else dto.subQuestions.joinToString("\n\n") {
                        "${it.subNumber}: ${it.workedSolution}\n[Answer: ${it.expectedAnswer}]"
                    },
                    markingMemorandum = if (dto.fullMarkingMemorandum.isNotBlank()) dto.fullMarkingMemorandum else dto.subQuestions.joinToString("\n\n") { sub ->
                        "${sub.subNumber} [${sub.marks} marks]:\n" + sub.markingMemo.joinToString("\n") { "  $it" }
                    },
                    approvalStatus = ApprovalStatus.AI_GENERATED
                )
            }
        }

        // If JSON parsing failed, create question from raw response text
        return listOf(
            createFallbackParsedQuestion(
                rawText = rawContent,
                grade = fallbackGrade,
                topic = fallbackTopic,
                subtopic = fallbackSubtopic,
                difficulty = fallbackDifficulty
            )
        )
    }

    private fun cleanJsonString(raw: String): String {
        var text = raw.trim()
        if (text.startsWith("```json")) {
            text = text.removePrefix("```json")
        } else if (text.startsWith("```")) {
            text = text.removePrefix("```")
        }
        if (text.endsWith("```")) {
            text = text.removeSuffix("```")
        }
        text = text.trim()
        val firstBracket = text.indexOfAny(charArrayOf('[', '{'))
        val lastBracket = maxOf(text.lastIndexOf(']'), text.lastIndexOf('}'))
        if (firstBracket >= 0 && lastBracket > firstBracket) {
            text = text.substring(firstBracket, lastBracket + 1)
        }
        return text
    }

    private fun createFallbackParsedQuestion(
        rawText: String,
        grade: Grade,
        topic: CapsTopic,
        subtopic: CapsSubtopic,
        difficulty: Difficulty
    ): CapsQuestion {
        return CapsQuestion(
            questionNumber = "QUESTION 1",
            grade = grade,
            topicId = topic.id,
            topicName = topic.name,
            subtopicName = subtopic.name,
            difficulty = difficulty,
            questionStem = "South African CAPS Curriculum Assessment Question ($grade):",
            totalMarks = 6,
            subQuestions = listOf(
                SubQuestionDto(
                    subNumber = "1.1",
                    questionText = rawText.take(300),
                    marks = 6,
                    expectedAnswer = "See complete worked solution below.",
                    workedSolution = rawText,
                    markingMemo = listOf("✓ Routine and complex CAPS procedures", "✓ Correct algebraic notation", "✓ Final answer")
                )
            ),
            workedSolution = rawText,
            markingMemorandum = "Marking Guidelines:\n✓ Method\n✓ Accuracy\n✓ Final simplification",
            approvalStatus = ApprovalStatus.AI_GENERATED
        )
    }

    /**
     * Verified pre-built South African CAPS exemplar questions for immediate offline use
     * or when educators test without an active Ollama connection.
     */
    fun getVerifiedExemplarQuestions(grade: Grade, topic: CapsTopic): List<CapsQuestion> {
        return when (grade) {
            Grade.GRADE_12 -> listOf(
                CapsQuestion(
                    questionNumber = "QUESTION 1",
                    grade = Grade.GRADE_12,
                    topicId = topic.id,
                    topicName = "Differential Calculus",
                    subtopicName = "First Principles & Rules of Differentiation",
                    difficulty = Difficulty.MEDIUM,
                    questionStem = "Answer the following calculus questions:",
                    totalMarks = 10,
                    subQuestions = listOf(
                        SubQuestionDto(
                            subNumber = "1.1",
                            questionText = "Determine f'(x) from FIRST PRINCIPLES if f(x) = 3x² - 5x.",
                            marks = 5,
                            expectedAnswer = "f'(x) = 6x - 5",
                            workedSolution = "f(x + h) = 3(x + h)² - 5(x + h) = 3(x² + 2xh + h²) - 5x - 5h = 3x² + 6xh + 3h² - 5x - 5h\n\nf(x + h) - f(x) = 3x² + 6xh + 3h² - 5x - 5h - (3x² - 5x) = 6xh + 3h² - 5h\n\nf'(x) = lim[h→0] (6xh + 3h² - 5h)/h\n= lim[h→0] [h(6x + 3h - 5)]/h\n= lim[h→0] (6x + 3h - 5)\n= 6x - 5",
                            markingMemo = listOf(
                                "✓ substitution of (x+h) into expression",
                                "✓ expansion: 3x² + 6xh + 3h² - 5x - 5h",
                                "✓ factorising common factor h",
                                "✓ taking limit as h → 0",
                                "✓ final answer: 6x - 5"
                            )
                        ),
                        SubQuestionDto(
                            subNumber = "1.2",
                            questionText = "Determine dy/dx if y = 4√x - 3/x².",
                            marks = 3,
                            expectedAnswer = "dy/dx = 2x^(-1/2) + 6x^(-3) = 2/√x + 6/x³",
                            workedSolution = "Rewrite in standard index form: y = 4x^(1/2) - 3x^(-2)\ndy/dx = 4 · (1/2)x^(-1/2) - 3 · (-2)x^(-3)\n= 2x^(-1/2) + 6x^(-3) = 2/√x + 6/x³",
                            markingMemo = listOf(
                                "✓ rewrite with rational/negative exponents: 4x^(1/2) - 3x^(-2)",
                                "✓ derivative of first term: 2x^(-1/2)",
                                "✓ derivative of second term: +6x^(-3)"
                            )
                        ),
                        SubQuestionDto(
                            subNumber = "1.3",
                            questionText = "Find the coordinates of the point on the graph of g(x) = x³ - 3x where the gradient of the tangent is 9.",
                            marks = 2,
                            expectedAnswer = "(2, 2) or (-2, -2)",
                            workedSolution = "g'(x) = 3x² - 3\nSet g'(x) = 9:\n3x² - 3 = 9\n3x² = 12 => x² = 4 => x = ±2\nWhen x = 2: g(2) = (2)³ - 3(2) = 8 - 6 = 2 => (2, 2)\nWhen x = -2: g(-2) = (-2)³ - 3(-2) = -8 + 6 = -2 => (-2, -2)",
                            markingMemo = listOf(
                                "✓ equating derivative to 9: 3x² - 3 = 9",
                                "✓ both points: (2, 2) and (-2, -2)"
                            )
                        )
                    ),
                    workedSolution = "Full solutions for 1.1, 1.2 and 1.3 as detailed above.",
                    markingMemorandum = "QUESTION 1 [10 MARKS]\n1.1 [5 marks]: First principles formula, expansion, factorising h, limit, answer.\n1.2 [3 marks]: Converting to exponential form, power rule, correct terms.\n1.3 [2 marks]: Equating g'(x)=9, solving for (x, y) coordinates.",
                    approvalStatus = ApprovalStatus.TEACHER_APPROVED,
                    teacherNotes = "NSC Paper 1 Exemplar standard question on differential calculus."
                ),
                CapsQuestion(
                    questionNumber = "QUESTION 2",
                    grade = Grade.GRADE_12,
                    topicId = topic.id,
                    topicName = "Sequences & Series",
                    subtopicName = "Arithmetic and Geometric Series",
                    difficulty = Difficulty.MEDIUM,
                    questionStem = "Given the geometric sequence: 27 ; 9 ; 3 ; ...",
                    totalMarks = 8,
                    subQuestions = listOf(
                        SubQuestionDto(
                            subNumber = "2.1",
                            questionText = "Write down the common ratio (r) and the nth term (T_n).",
                            marks = 2,
                            expectedAnswer = "r = 1/3, T_n = 27·(1/3)^(n-1)",
                            workedSolution = "a = 27, r = 9/27 = 1/3\nT_n = a·r^(n-1) = 27·(1/3)^(n-1) = 3³·(3^(-1))^(n-1) = 3^(4-n)",
                            markingMemo = listOf(
                                "✓ r = 1/3",
                                "✓ T_n = 27(1/3)^(n-1)"
                            )
                        ),
                        SubQuestionDto(
                            subNumber = "2.2",
                            questionText = "Explain why this series converges, and hence calculate the sum to infinity (S_∞).",
                            marks = 3,
                            expectedAnswer = "Converges because -1 < r < 1 (-1 < 1/3 < 1); S_∞ = 40.5 or 81/2",
                            workedSolution = "Condition for convergence: -1 < r < 1. Since r = 1/3, -1 < 1/3 < 1, so the series converges.\nS_∞ = a / (1 - r) = 27 / (1 - 1/3) = 27 / (2/3) = 27 · (3/2) = 81/2 = 40.5",
                            markingMemo = listOf(
                                "✓ valid convergence condition: -1 < r < 1",
                                "✓ substitution into S_∞ formula",
                                "✓ answer: 81/2 or 40.5"
                            )
                        ),
                        SubQuestionDto(
                            subNumber = "2.3",
                            questionText = "Evaluate: ∑[k=1 to 10] (3k - 2).",
                            marks = 3,
                            expectedAnswer = "145",
                            workedSolution = "First term (k=1): T_1 = 3(1) - 2 = 1\nLast term (k=10): T_10 = 3(10) - 2 = 28\nNumber of terms n = 10 - 1 + 1 = 10\nSince it has a constant difference d = 3, this is an arithmetic series.\nS_n = n/2 · (a + l) = 10/2 · (1 + 28) = 5 · 29 = 145",
                            markingMemo = listOf(
                                "✓ identifying arithmetic series: a=1, d=3, n=10",
                                "✓ substitution into S_n formula",
                                "✓ answer: 145"
                            )
                        )
                    ),
                    workedSolution = "Solutions for 2.1, 2.2, 2.3 as shown.",
                    markingMemorandum = "QUESTION 2 [8 MARKS]\n2.1 [2 marks]: r value and T_n formula.\n2.2 [3 marks]: Convergence condition statement, formula substitution, final sum.\n2.3 [3 marks]: First term, last term/formula, sum evaluation.",
                    approvalStatus = ApprovalStatus.TEACHER_APPROVED,
                    teacherNotes = "CAPS Paper 1 sequences and sigma notation exemplar."
                )
            )

            Grade.GRADE_11 -> listOf(
                CapsQuestion(
                    questionNumber = "QUESTION 1",
                    grade = Grade.GRADE_11,
                    topicId = topic.id,
                    topicName = "Equations & Inequalities",
                    subtopicName = "Quadratic Equations & Inequalities",
                    difficulty = Difficulty.MEDIUM,
                    questionStem = "Solve for x in each of the following:",
                    totalMarks = 9,
                    subQuestions = listOf(
                        SubQuestionDto(
                            subNumber = "1.1",
                            questionText = "2x² - 5x - 3 = 0",
                            marks = 3,
                            expectedAnswer = "x = 3 or x = -1/2",
                            workedSolution = "(2x + 1)(x - 3) = 0\n2x + 1 = 0 or x - 3 = 0\nx = -1/2 or x = 3",
                            markingMemo = listOf(
                                "✓ standard form",
                                "✓ correct factors: (2x + 1)(x - 3)",
                                "✓ both x-values: x = -1/2, x = 3"
                            )
                        ),
                        SubQuestionDto(
                            subNumber = "1.2",
                            questionText = "x(x - 4) < 12",
                            marks = 4,
                            expectedAnswer = "-2 < x < 6",
                            workedSolution = "x² - 4x - 12 < 0\n(x - 6)(x + 2) < 0\nCritical values: x = 6 and x = -2\nTesting intervals / Parabola opens upward: negative between roots.\nTherefore: -2 < x < 6 (or x ∈ (-2; 6))",
                            markingMemo = listOf(
                                "✓ standard form: x² - 4x - 12 < 0",
                                "✓ factorisation: (x - 6)(x + 2)",
                                "✓ critical values: -2 and 6",
                                "✓ inequality notation: -2 < x < 6"
                            )
                        ),
                        SubQuestionDto(
                            subNumber = "1.3",
                            questionText = "√(2x + 5) - x = 1",
                            marks = 2,
                            expectedAnswer = "x = 2 (x = -2 is invalid / extraneous)",
                            workedSolution = "√(2x + 5) = x + 1\nSquare both sides:\n2x + 5 = (x + 1)² = x² + 2x + 1\nx² + 1 - 5 = 0 => x² - 4 = 0\n(x - 2)(x + 2) = 0 => x = 2 or x = -2\nCheck: x = 2: √(2(2)+5) - 2 = √9 - 2 = 3 - 2 = 1 (VALID)\nx = -2: √(2(-2)+5) - (-2) = √1 + 2 = 3 ≠ 1 (INVALID/EXTRANEOUS)\nTherefore x = 2 only.",
                            markingMemo = listOf(
                                "✓ isolating surd and squaring both sides",
                                "✓ checking roots and selecting x = 2 only"
                            )
                        )
                    ),
                    workedSolution = "Detailed solutions for 1.1, 1.2, 1.3.",
                    markingMemorandum = "QUESTION 1 [9 MARKS]\n1.1 [3 marks]: standard form, factors, answers.\n1.2 [4 marks]: standard form, critical values, correct interval.\n1.3 [2 marks]: squaring, testing extraneous roots.",
                    approvalStatus = ApprovalStatus.TEACHER_APPROVED,
                    teacherNotes = "High-frequency DBE Paper 1 question testing quadratic inequalities and surd equations."
                )
            )

            Grade.GRADE_10 -> listOf(
                CapsQuestion(
                    questionNumber = "QUESTION 1",
                    grade = Grade.GRADE_10,
                    topicId = topic.id,
                    topicName = "Algebraic Expressions & Factorisation",
                    subtopicName = "Factorisation and Simplification",
                    difficulty = Difficulty.EASY,
                    questionStem = "Factorise the following expressions fully:",
                    totalMarks = 8,
                    subQuestions = listOf(
                        SubQuestionDto(
                            subNumber = "1.1",
                            questionText = "4x² - 25y²",
                            marks = 2,
                            expectedAnswer = "(2x - 5y)(2x + 5y)",
                            workedSolution = "Difference of two squares:\n(2x)² - (5y)² = (2x - 5y)(2x + 5y)",
                            markingMemo = listOf(
                                "✓ (2x - 5y)",
                                "✓ (2x + 5y)"
                            )
                        ),
                        SubQuestionDto(
                            subNumber = "1.2",
                            questionText = "3x² - 11x - 4",
                            marks = 3,
                            expectedAnswer = "(3x + 1)(x - 4)",
                            workedSolution = "Factors of 3: 3 and 1; Factors of -4: 1 and -4\n3x(-4) + 1x(1) = -12x + x = -11x\nTherefore: (3x + 1)(x - 4)",
                            markingMemo = listOf(
                                "✓ 3x and x in brackets",
                                "✓ +1 and -4 signs correct",
                                "✓ final factorisation: (3x + 1)(x - 4)"
                            )
                        ),
                        SubQuestionDto(
                            subNumber = "1.3",
                            questionText = "ax - bx + 2a - 2b",
                            marks = 3,
                            expectedAnswer = "(a - b)(x + 2)",
                            workedSolution = "Group in pairs: (ax - bx) + (2a - 2b)\n= x(a - b) + 2(a - b)\n= (a - b)(x + 2)",
                            markingMemo = listOf(
                                "✓ grouping: x(a - b)",
                                "✓ common factor: 2(a - b)",
                                "✓ final expression: (a - b)(x + 2)"
                            )
                        )
                    ),
                    workedSolution = "Factorisation steps as shown above.",
                    markingMemorandum = "QUESTION 1 [8 MARKS]\n1.1 [2 marks]: Difference of squares.\n1.2 [3 marks]: Trinomial factorisation.\n1.3 [3 marks]: Grouping in pairs.",
                    approvalStatus = ApprovalStatus.TEACHER_APPROVED,
                    teacherNotes = "Core CAPS Grade 10 algebra foundational assessment."
                )
            )
        }
    }
}
