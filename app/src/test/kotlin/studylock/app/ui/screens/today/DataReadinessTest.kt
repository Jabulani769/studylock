package studylock.app.ui.screens.today

import kotlin.test.Test
import kotlin.test.assertEquals

class DataReadinessTest {

    @Test
    fun `readiness counts only information that is present`() {
        val result = academicReadiness(
            hasSemester = true,
            hasModules = true,
            hasTopics = true,
            hasExams = false,
            hasExamDates = false
        )
        assertEquals(3, result.readyCount)
        assertEquals(5, result.totalCount)
        assertEquals("3 of 5", result.label)
        assertEquals(listOf("exam information", "exam dates"), result.missing)
    }

    @Test
    fun `readiness never claims completeness from a timer`() {
        val result = academicReadiness(
            hasSemester = false,
            hasModules = false,
            hasTopics = false,
            hasExams = false,
            hasExamDates = false
        )
        assertEquals(0, result.readyCount)
        assertEquals("0 of 5", result.label)
        assertEquals(5, result.missing.size)
    }

    @Test
    fun `full information reports nothing missing`() {
        val result = academicReadiness(true, true, true, true, true)
        assertEquals(5, result.readyCount)
        assertEquals(emptyList(), result.missing)
    }
}
