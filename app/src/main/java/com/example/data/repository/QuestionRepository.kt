package com.example.data.repository

import com.example.data.api.OllamaClient
import com.example.data.caps.ApprovalStatus
import com.example.data.caps.CapsCurriculumRepository
import com.example.data.caps.CapsPromptEngine
import com.example.data.caps.CapsQuestion
import com.example.data.caps.CapsSubtopic
import com.example.data.caps.CapsTopic
import com.example.data.caps.Difficulty
import com.example.data.caps.Grade
import com.example.data.db.ExamPaperEntity
import com.example.data.db.QuestionDao
import com.example.data.db.QuestionMappers
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class QuestionRepository(
    private val dao: QuestionDao,
    val ollamaClient: OllamaClient
) {
    val allQuestions: Flow<List<CapsQuestion>> = dao.getAllQuestions().map { entities ->
        entities.map { QuestionMappers.toDomain(it) }
    }

    val allPapers: Flow<List<ExamPaperEntity>> = dao.getAllPapers()

    suspend fun ensureInitialExemplars() = withContext(Dispatchers.IO) {
        if (dao.getQuestionCount() == 0) {
            val grade12CalcTopic = CapsCurriculumRepository.getTopicsForGrade(Grade.GRADE_12)
                .firstOrNull { it.id == "g12_calculus" }
                ?: CapsCurriculumRepository.topics.first()
            val exemplars = CapsPromptEngine.getVerifiedExemplarQuestions(Grade.GRADE_12, grade12CalcTopic)
            dao.insertQuestions(exemplars.map { QuestionMappers.toEntity(it) })
        }
    }

    suspend fun generateQuestions(
        grade: Grade,
        topic: CapsTopic,
        subtopic: CapsSubtopic,
        difficulty: Difficulty,
        numQuestions: Int,
        customTeacherNote: String = "",
        forceOfflineExemplar: Boolean = false
    ): Result<List<CapsQuestion>> = withContext(Dispatchers.IO) {
        // If teacher requested offline / exemplar or if Ollama API key is not configured and direct mode is on
        if (forceOfflineExemplar || !ollamaClient.isApiKeyConfigured()) {
            val exemplars = CapsPromptEngine.getVerifiedExemplarQuestions(grade, topic)
            if (exemplars.isNotEmpty()) {
                val questionsToSave = exemplars.take(numQuestions).map {
                    it.copy(
                        id = UUID.randomUUID().toString(),
                        subtopicName = subtopic.name,
                        difficulty = difficulty,
                        approvalStatus = ApprovalStatus.AI_GENERATED
                    )
                }
                dao.insertQuestions(questionsToSave.map { QuestionMappers.toEntity(it) })
                return@withContext Result.success(questionsToSave)
            }
        }

        // Call Ollama Cloud deepseek-v4.1-flash
        val systemPrompt = CapsPromptEngine.getSystemPrompt()
        val userPrompt = CapsPromptEngine.buildUserPrompt(
            grade = grade,
            topic = topic,
            subtopic = subtopic,
            difficulty = difficulty,
            numQuestions = numQuestions,
            customTeacherNote = customTeacherNote
        )

        val apiResult = ollamaClient.generateMathContent(systemPrompt, userPrompt)
        if (apiResult.isSuccess) {
            val raw = apiResult.getOrThrow()
            val parsedQuestions = CapsPromptEngine.parseResponse(
                rawContent = raw,
                fallbackGrade = grade,
                fallbackTopic = topic,
                fallbackSubtopic = subtopic,
                fallbackDifficulty = difficulty
            )
            dao.insertQuestions(parsedQuestions.map { QuestionMappers.toEntity(it) })
            Result.success(parsedQuestions)
        } else {
            // Provide informative fallback if Ollama call fails (e.g. invalid key or timeout),
            // while returning the failure error so the UI can notify the teacher.
            Result.failure(apiResult.exceptionOrNull() ?: Exception("Unknown generation error"))
        }
    }

    suspend fun saveConvertedPaper(
        paper: ExamPaperEntity,
        questions: List<CapsQuestion>
    ) = withContext(Dispatchers.IO) {
        dao.insertPaper(paper)
        val linkedQuestions = questions.map { it.copy(paperId = paper.id) }
        dao.insertQuestions(linkedQuestions.map { QuestionMappers.toEntity(it) })
    }

    suspend fun saveQuestion(question: CapsQuestion) = withContext(Dispatchers.IO) {
        dao.insertQuestion(QuestionMappers.toEntity(question))
    }

    suspend fun updateApproval(questionId: String, status: ApprovalStatus, notes: String) = withContext(Dispatchers.IO) {
        dao.updateApproval(questionId, status.name, notes)
    }

    suspend fun deleteQuestion(questionId: String) = withContext(Dispatchers.IO) {
        dao.deleteQuestionById(questionId)
    }

    suspend fun deletePaper(paperId: String) = withContext(Dispatchers.IO) {
        dao.deletePaperById(paperId)
    }
}
