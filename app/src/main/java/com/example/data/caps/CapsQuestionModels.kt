package com.example.data.caps

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.util.UUID

enum class ApprovalStatus {
    AI_GENERATED,
    TEACHER_APPROVED
}

@JsonClass(generateAdapter = true)
data class MemoMarkCriterion(
    @Json(name = "criterion") val criterion: String,
    @Json(name = "mark") val mark: Int = 1
)

@JsonClass(generateAdapter = true)
data class SubQuestionDto(
    @Json(name = "sub_number") val subNumber: String,
    @Json(name = "question_text") val questionText: String,
    @Json(name = "marks") val marks: Int,
    @Json(name = "expected_answer") val expectedAnswer: String,
    @Json(name = "worked_solution") val workedSolution: String,
    @Json(name = "marking_memo") val markingMemo: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class QuestionGenerationDto(
    @Json(name = "question_number") val questionNumber: String = "Question 1",
    @Json(name = "grade") val grade: String,
    @Json(name = "topic") val topic: String,
    @Json(name = "subtopic") val subtopic: String,
    @Json(name = "difficulty") val difficulty: String,
    @Json(name = "question_stem") val questionStem: String,
    @Json(name = "total_marks") val totalMarks: Int,
    @Json(name = "sub_questions") val subQuestions: List<SubQuestionDto>,
    @Json(name = "full_worked_solution") val fullWorkedSolution: String,
    @Json(name = "full_marking_memorandum") val fullMarkingMemorandum: String
)

data class CapsQuestion(
    val id: String = UUID.randomUUID().toString(),
    val questionNumber: String,
    val grade: Grade,
    val topicId: String,
    val topicName: String,
    val subtopicName: String,
    val difficulty: Difficulty,
    val questionStem: String,
    val totalMarks: Int,
    val subQuestions: List<SubQuestionDto>,
    val workedSolution: String,
    val markingMemorandum: String,
    val approvalStatus: ApprovalStatus = ApprovalStatus.AI_GENERATED,
    val teacherNotes: String = "",
    val paperId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
