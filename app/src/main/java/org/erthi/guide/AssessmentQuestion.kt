package org.erthi.guide

internal enum class AssessmentType { Choice, TrueFalse, Matching, Ordering }

internal data class AnswerOption(val id: String, val text: String)

internal data class AssessmentFeedback(val correct: String, val incorrect: String) {
    init {
        require(correct.isNotBlank() && incorrect.isNotBlank())
    }
}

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
        require(options.size in 2..10 && optionIds.size == options.size)
        require(options.all { it.id.isNotBlank() && it.text.isNotBlank() })
        require(type != AssessmentType.TrueFalse || optionIds == setOf("true", "false"))
        require(type != AssessmentType.Matching || matchingPrompts.size in 2..options.size)
        require(type == AssessmentType.Matching || matchingPrompts.isEmpty())
        require(matchingPrompts.all { it.isNotBlank() })
        require(canGrade(correctAnswers))
    }

    fun canGrade(answers: List<String>): Boolean =
        answers.size == answerCount && answers.toSet().size == answerCount && answers.all { it in optionIds }

    fun isCorrect(answers: List<String>): Boolean = canGrade(answers) && answers == correctAnswers
}
