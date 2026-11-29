package org.erthi.guide

internal const val MAX_REVIEW_HISTORY = 8
private const val MAX_SESSION_QUESTIONS = 10

/** An approved catalog supplies the ordering and increments version when its questions change. */
internal class AssessmentSession(val id: String, val version: Int, questions: List<AssessmentQuestion>) {
    val questions = questions.toList()
    val questionIds = this.questions.map(AssessmentQuestion::id)

    init {
        require(id.isNotBlank() && id.length <= MAX_ANSWER_ID_LENGTH && version > 0)
        require(questions.size in 1..MAX_SESSION_QUESTIONS)
        require(questionIds.all { it.isNotBlank() && it.length <= MAX_ANSWER_ID_LENGTH })
        require(questionIds.distinct().size == questionIds.size)
    }

    fun initial() = AssessmentSessionState(0, questions.map(AssessmentQuestion::emptyAttempt))

    fun accepts(state: AssessmentSessionState): Boolean =
        state.position in questions.indices &&
            state.history.size <= MAX_REVIEW_HISTORY &&
            acceptsAnswers(state.draft, submitted = false) &&
            state.history.all { acceptsAnswers(it, submitted = true) } &&
            (!state.reviewing || (state.history.isNotEmpty() && state.draft == initial().draft))

    private fun acceptsAnswers(answers: List<AssessmentAttempt>, submitted: Boolean): Boolean =
        answers.size == questions.size && questions.indices.all {
            answers[it].submitted == submitted && questions[it].accepts(answers[it])
        }

    fun move(state: AssessmentSessionState, position: Int): AssessmentSessionState {
        require(accepts(state))
        return if (position in questions.indices) state.copy(position = position) else state
    }

    fun answer(state: AssessmentSessionState, answer: AssessmentAttempt): AssessmentSessionState {
        require(accepts(state))
        if (state.reviewing || answer.submitted || !questions[state.position].accepts(answer)) return state
        return state.copy(draft = state.draft.toMutableList().apply {
            set(state.position, answer.copy(answers = answer.answers.toList()))
        }.toList())
    }

    fun canSubmit(state: AssessmentSessionState): Boolean =
        !state.reviewing && accepts(state) && questions.indices.all { questions[it].canGrade(state.draft[it].answers) }

    fun submit(state: AssessmentSessionState): AssessmentSessionState {
        if (!canSubmit(state)) return state
        val round = state.draft.map { it.copy(submitted = true) }
        return initial().copy(history = (state.history + listOf(round)).takeLast(MAX_REVIEW_HISTORY), reviewing = true)
    }

    fun retry(state: AssessmentSessionState): AssessmentSessionState {
        require(accepts(state))
        return if (state.reviewing) initial().copy(history = state.history) else state
    }

    fun score(round: List<AssessmentAttempt>): Int {
        require(acceptsAnswers(round, submitted = true))
        return questions.indices.count { questions[it].isCorrect(round[it].answers) }
    }
}

internal data class AssessmentSessionState(
    val position: Int,
    val draft: List<AssessmentAttempt>,
    val history: List<List<AssessmentAttempt>> = emptyList(),
    val reviewing: Boolean = false
) {
    // Completion is one milestone per session, regardless of the number of attempts.
    val completed: Boolean get() = history.isNotEmpty()
    val current: AssessmentAttempt get() = (if (reviewing) history.last() else draft)[position]
}
