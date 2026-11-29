package org.erthi.guide

/** Stable identifiers survive locale changes; no reviewed religious lessons are fabricated. */
data class LearningModule(val id: String, val title: Int)
val modules=listOf(
    LearningModule("child",R.string.child),LearningModule("prayer",R.string.learn_prayer),
    LearningModule("hisn",R.string.hisn),LearningModule("prophets",R.string.prophets),
    LearningModule("manners",R.string.manners),LearningModule("creed",R.string.creed),
    LearningModule("seerah",R.string.seerah),LearningModule("supplications",R.string.supplications),
    LearningModule("zakat",R.string.zakat),LearningModule("fasting",R.string.fasting),LearningModule("hajj",R.string.hajj))

