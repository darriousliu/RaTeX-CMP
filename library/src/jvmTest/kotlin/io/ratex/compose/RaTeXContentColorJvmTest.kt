package io.ratex.compose

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import io.ratex.DisplayItem
import io.ratex.DisplayList
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RaTeXContentColorJvmTest {
    @Test
    fun rememberBlockingRaTeXDisplayList_uses_default_local_and_explicit_colors() = runRaTeXUiTest {
        var defaultResult: Result<DisplayList?>? = null
        var localResult: Result<DisplayList?>? = null
        var explicitResult: Result<DisplayList?>? = null

        setContent {
            defaultResult = rememberBlockingRaTeXDisplayList(latex = "x")
            CompositionLocalProvider(LocalRaTeXContentColor provides Color(0xFF1565C0)) {
                localResult = rememberBlockingRaTeXDisplayList(latex = "x")
                explicitResult = rememberBlockingRaTeXDisplayList(
                    latex = "x",
                    color = Color(0xFFC62828),
                )
            }
        }

        waitForIdle()

        assertFirstItemColorEquals(Color.Black, defaultResult?.getOrNull())
        assertFirstItemColorEquals(Color(0xFF1565C0), localResult?.getOrNull())
        assertFirstItemColorEquals(Color(0xFFC62828), explicitResult?.getOrNull())
    }

    @Test
    fun rememberRaTeXDisplayList_uses_local_ratex_content_color() = runRaTeXUiTest {
        var asyncResult: Result<DisplayList>? = null

        setContent {
            CompositionLocalProvider(LocalRaTeXContentColor provides Color(0xFF2E7D32)) {
                val state by rememberRaTeXDisplayList(latex = "x")
                asyncResult = state
            }
        }

        waitUntil(timeoutMillis = 5_000) { asyncResult != null }

        assertFirstItemColorEquals(Color(0xFF2E7D32), asyncResult?.getOrNull())
    }

    private fun assertFirstItemColorEquals(expected: Color, displayList: DisplayList?) {
        val list = assertNotNull(displayList, "Expected non-null DisplayList")
        assertTrue(list.items.isNotEmpty(), "Expected parsed items")
        val actual = when (val item = list.items.first()) {
            is DisplayItem.GlyphPath -> item.color.composeColor
            is DisplayItem.Line -> item.color.composeColor
            is DisplayItem.Rect -> item.color.composeColor
            is DisplayItem.Path -> item.color.composeColor
        }
        assertTrue(abs(expected.red - actual.red) < 0.01f, "red mismatch: expected=$expected actual=$actual")
        assertTrue(abs(expected.green - actual.green) < 0.01f, "green mismatch: expected=$expected actual=$actual")
        assertTrue(abs(expected.blue - actual.blue) < 0.01f, "blue mismatch: expected=$expected actual=$actual")
        assertTrue(abs(expected.alpha - actual.alpha) < 0.01f, "alpha mismatch: expected=$expected actual=$actual")
    }
}
