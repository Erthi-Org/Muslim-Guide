package org.erthi.guide

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.ComposeTestRule

@OptIn(ExperimentalTestApi::class)
internal class GuideTestKeyboard(private val rule: ComposeTestRule) {
    fun activate(target: SemanticsMatcher) {
        focus(target)
        press(Key.Enter)
    }

    fun focus(target: SemanticsMatcher) {
        val activatable = target and hasClickAction() and isEnabled()
        val visited = linkedSetOf<String>()
        repeat(70) {
            val focused = rule.onAllNodes(isFocused()).fetchSemanticsNodes()
            if (focused.any(activatable::matches)) return
            visited += focused.mapNotNull { node ->
                node.config.getOrNull(SemanticsProperties.Text)?.joinToString()
                    ?: node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()
            }
            press(Key.Tab)
        }
        error("Tab traversal could not reach ${target.description}. Focused nodes: $visited")
    }

    fun press(key: Key) {
        rule.onRoot().performKeyInput { pressKey(key) }
        rule.waitForIdle()
    }
}
