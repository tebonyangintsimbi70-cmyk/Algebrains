package com.example

import com.example.data.caps.CapsCurriculumRepository
import com.example.data.caps.CapsPromptEngine
import com.example.data.caps.Difficulty
import com.example.data.caps.Grade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testCapsCurriculumLoaded() {
        val grade10Topics = CapsCurriculumRepository.getTopicsForGrade(Grade.GRADE_10)
        val grade11Topics = CapsCurriculumRepository.getTopicsForGrade(Grade.GRADE_11)
        val grade12Topics = CapsCurriculumRepository.getTopicsForGrade(Grade.GRADE_12)

        assertTrue("Grade 10 topics should be present", grade10Topics.isNotEmpty())
        assertTrue("Grade 11 topics should be present", grade11Topics.isNotEmpty())
        assertTrue("Grade 12 topics should be present", grade12Topics.isNotEmpty())

        val calculusTopic = CapsCurriculumRepository.findTopic("g12_calculus")
        assertNotNull("Calculus topic must exist for Grade 12", calculusTopic)
        assertTrue("Calculus should have subtopics", calculusTopic!!.subtopics.isNotEmpty())
    }

    @Test
    fun testExemplarQuestionsProvided() {
        val grade12Calc = CapsCurriculumRepository.findTopic("g12_calculus")!!
        val exemplars = CapsPromptEngine.getVerifiedExemplarQuestions(Grade.GRADE_12, grade12Calc)

        assertTrue("Exemplar questions should be loaded", exemplars.isNotEmpty())
        val firstQ = exemplars.first()
        assertTrue("Question should have marks", firstQ.totalMarks > 0)
        assertTrue("Sub-questions should have marking memo", firstQ.subQuestions.first().markingMemo.isNotEmpty())
    }
}
