package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.caps.ApprovalStatus
import com.example.data.caps.CapsQuestion
import com.example.data.caps.Difficulty
import com.example.data.caps.Grade
import com.example.data.caps.SubQuestionDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@Entity(tableName = "caps_questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val questionNumber: String,
    val grade: String,
    val topicId: String,
    val topicName: String,
    val subtopicName: String,
    val difficulty: String,
    val questionStem: String,
    val totalMarks: Int,
    val subQuestionsJson: String,
    val workedSolution: String,
    val markingMemorandum: String,
    val approvalStatus: String,
    val teacherNotes: String,
    val paperId: String?,
    val createdAt: Long
)

@Entity(tableName = "exam_papers")
data class ExamPaperEntity(
    @PrimaryKey val id: String,
    val title: String,
    val grade: String,
    val paperType: String,
    val sourceFileName: String?,
    val sourceFileType: String?,
    val totalMarks: Int,
    val questionCount: Int,
    val isScannedOcrNeeded: Boolean = false,
    val createdAt: Long
)

object QuestionMappers {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val subQuestionListType = Types.newParameterizedType(List::class.java, SubQuestionDto::class.java)
    private val adapter = moshi.adapter<List<SubQuestionDto>>(subQuestionListType)

    fun toEntity(domain: CapsQuestion): QuestionEntity {
        val json = adapter.toJson(domain.subQuestions)
        return QuestionEntity(
            id = domain.id,
            questionNumber = domain.questionNumber,
            grade = domain.grade.name,
            topicId = domain.topicId,
            topicName = domain.topicName,
            subtopicName = domain.subtopicName,
            difficulty = domain.difficulty.name,
            questionStem = domain.questionStem,
            totalMarks = domain.totalMarks,
            subQuestionsJson = json,
            workedSolution = domain.workedSolution,
            markingMemorandum = domain.markingMemorandum,
            approvalStatus = domain.approvalStatus.name,
            teacherNotes = domain.teacherNotes,
            paperId = domain.paperId,
            createdAt = domain.createdAt
        )
    }

    fun toDomain(entity: QuestionEntity): CapsQuestion {
        val subQuestions = try {
            adapter.fromJson(entity.subQuestionsJson) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        val grade = runCatching { Grade.valueOf(entity.grade) }.getOrDefault(Grade.GRADE_12)
        val difficulty = runCatching { Difficulty.valueOf(entity.difficulty) }.getOrDefault(Difficulty.MEDIUM)
        val approvalStatus = runCatching { ApprovalStatus.valueOf(entity.approvalStatus) }.getOrDefault(ApprovalStatus.AI_GENERATED)

        return CapsQuestion(
            id = entity.id,
            questionNumber = entity.questionNumber,
            grade = grade,
            topicId = entity.topicId,
            topicName = entity.topicName,
            subtopicName = entity.subtopicName,
            difficulty = difficulty,
            questionStem = entity.questionStem,
            totalMarks = entity.totalMarks,
            subQuestions = subQuestions,
            workedSolution = entity.workedSolution,
            markingMemorandum = entity.markingMemorandum,
            approvalStatus = approvalStatus,
            teacherNotes = entity.teacherNotes,
            paperId = entity.paperId,
            createdAt = entity.createdAt
        )
    }
}
