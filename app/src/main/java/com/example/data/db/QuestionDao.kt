package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT * FROM caps_questions ORDER BY createdAt DESC")
    fun getAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM caps_questions WHERE paperId = :paperId ORDER BY questionNumber ASC")
    fun getQuestionsByPaper(paperId: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM caps_questions WHERE grade = :grade ORDER BY createdAt DESC")
    fun getQuestionsByGrade(grade: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM caps_questions WHERE approvalStatus = :status ORDER BY createdAt DESC")
    fun getQuestionsByStatus(status: String): Flow<List<QuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Update
    suspend fun updateQuestion(question: QuestionEntity)

    @Query("UPDATE caps_questions SET approvalStatus = :status, teacherNotes = :notes WHERE id = :id")
    suspend fun updateApproval(id: String, status: String, notes: String)

    @Query("DELETE FROM caps_questions WHERE id = :id")
    suspend fun deleteQuestionById(id: String)

    @Query("SELECT COUNT(*) FROM caps_questions")
    suspend fun getQuestionCount(): Int

    // Exam Papers
    @Query("SELECT * FROM exam_papers ORDER BY createdAt DESC")
    fun getAllPapers(): Flow<List<ExamPaperEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaper(paper: ExamPaperEntity)

    @Query("DELETE FROM exam_papers WHERE id = :id")
    suspend fun deletePaperById(id: String)
}
