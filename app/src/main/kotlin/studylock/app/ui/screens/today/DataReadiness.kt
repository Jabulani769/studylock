package studylock.app.ui.screens.today

/**
 * Honest, purely derived summary of the academic information the user has
 * actually entered. Nothing here is inferred or invented: each flag comes
 * from stored data.
 */
data class DataReadiness(
    val readyCount: Int,
    val totalCount: Int,
    val missing: List<String>
) {
    val label: String get() = "$readyCount of $totalCount"
}

fun academicReadiness(
    hasSemester: Boolean,
    hasModules: Boolean,
    hasTopics: Boolean,
    hasExams: Boolean,
    hasExamDates: Boolean
): DataReadiness {
    val checks = listOf(
        "semester details" to hasSemester,
        "registered modules" to hasModules,
        "topics" to hasTopics,
        "exam information" to hasExams,
        "exam dates" to hasExamDates
    )
    return DataReadiness(
        readyCount = checks.count { it.second },
        totalCount = checks.size,
        missing = checks.filterNot { it.second }.map { it.first }
    )
}
