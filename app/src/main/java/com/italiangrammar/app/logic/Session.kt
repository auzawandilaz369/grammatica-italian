package com.italiangrammar.app.logic

/**
 * Generic question queue: wrong answers are re-queued (a few positions later)
 * until answered correctly. Score = first-try correct / total unique items.
 */
class Session<T>(items: List<T>, private val key: (T) -> String, private val baseXp: Int = 10) {
    private val queue = ArrayDeque(items)
    val total = items.size
    private val firstTry = mutableMapOf<String, Boolean>()
    private val solved = mutableSetOf<String>()
    private val attempts = mutableMapOf<String, Int>()

    var combo = 0; private set
    var bestCombo = 0; private set
    var xp = 0; private set

    val current: T? get() = queue.firstOrNull()
    val isFinished: Boolean get() = queue.isEmpty()
    val solvedCount: Int get() = solved.size
    val progress: Float get() = if (total == 0) 1f else solved.size / total.toFloat()
    val firstTryCorrect: Int get() = firstTry.values.count { it }
    val ratio: Double get() = if (total == 0) 1.0 else firstTryCorrect / total.toDouble()
    val wrongKeys: Set<String> get() = firstTry.filterValues { !it }.keys
    fun isRetry(item: T) = (attempts[key(item)] ?: 0) > 0

    /** Records the answer for the current item. Returns XP gained. Call [next] afterwards. */
    fun answer(correct: Boolean): Int {
        val item = current ?: return 0
        val k = key(item)
        attempts[k] = (attempts[k] ?: 0) + 1
        if (k !in firstTry) firstTry[k] = correct
        return if (correct) {
            solved += k
            combo++
            bestCombo = maxOf(bestCombo, combo)
            val gained = if (firstTry[k] == true) Scoring.answerXp(baseXp, combo) else baseXp / 2
            xp += gained
            gained
        } else {
            combo = 0
            0
        }
    }

    /** Moves on; a wrong item goes back into the queue (max 3 tries per item). */
    fun next() {
        val item = queue.removeFirstOrNull() ?: return
        val k = key(item)
        if (k !in solved && (attempts[k] ?: 0) < 3) {
            val pos = minOf(queue.size, 3)
            queue.add(pos, item)
        }
    }

    val passed: Boolean get() = ratio >= Scoring.PASS_THRESHOLD
    val stars: Int get() = Scoring.stars(ratio)
}
