package org.erthi.guide

internal enum class AssessmentType { Choice, TrueFalse, Matching, Ordering }

internal data class AnswerOption(val id: String, val text: String)

internal data class AssessmentFeedback(val correct: String, val incorrect: String) {
    init {
        require(correct.isNotBlank() && incorrect.isNotBlank())
    }
}

internal data class AssessmentAttempt(val answers: List<String>, val submitted: Boolean = false)

internal const val MAX_ASSESSMENT_OPTIONS = 10
internal const val MAX_ANSWER_ID_LENGTH = 128

internal data class AssessmentQuestion(
    val id: String,
    val type: AssessmentType,
    val prompt: String,
    val options: List<AnswerOption>,
    val matchingPrompts: List<String>,
    val correctAnswers: List<String>,
    val source: String,
    val feedback: AssessmentFeedback? = null
) {
    private val optionIds = options.map { it.id }.toSet()
    val answerCount = when (type) {
        AssessmentType.Choice, AssessmentType.TrueFalse -> 1
        AssessmentType.Matching -> matchingPrompts.size
        AssessmentType.Ordering -> options.size
    }

    init {
        require(prompt.isNotBlank() && source.isNotBlank())
        require(options.size in 2..MAX_ASSESSMENT_OPTIONS && optionIds.size == options.size)
        require(options.all { it.id.isNotBlank() && it.id.length <= MAX_ANSWER_ID_LENGTH && it.text.isNotBlank() })
        require(type != AssessmentType.TrueFalse || optionIds == setOf("true", "false"))
        require(type != AssessmentType.Matching || matchingPrompts.size in 2..options.size)
        require(type == AssessmentType.Matching || matchingPrompts.isEmpty())
        require(matchingPrompts.all { it.isNotBlank() })
        require(canGrade(correctAnswers))
    }

    fun emptyAttempt() = AssessmentAttempt(
        if (type == AssessmentType.Ordering) emptyList() else List(answerCount) { "" }
    )

    fun accepts(attempt: AssessmentAttempt): Boolean {
        val answers = attempt.answers
        if (attempt.submitted) return canGrade(answers)
        val selected = answers.filter(String::isNotEmpty)
        return selected.distinct().size == selected.size && optionIds.containsAll(selected) &&
            if (type == AssessmentType.Ordering) {
                answers.size <= answerCount && selected.size == answers.size
            } else {
                answers.size == answerCount
            }
    }

    fun canGrade(answers: List<String>): Boolean =
        answers.size == answerCount && answers.toSet().size == answerCount && answers.all { it in optionIds }

    fun isCorrect(answers: List<String>): Boolean = canGrade(answers) && answers == correctAnswers
}
