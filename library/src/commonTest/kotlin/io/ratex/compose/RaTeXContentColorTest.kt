package io.ratex.compose

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class RaTeXContentColorTest {
    @Test
    fun unspecified_color_defaults_to_black_when_local_is_not_provided() = runRaTeXUiTest {
        var resolved = Color.Unspecified

        setContent {
            resolved = resolveRaTeXColor(Color.Unspecified)
        }

        waitForIdle()

        assertEquals(Color.Black, resolved)
    }

    @Test
    fun unspecified_color_resolves_to_local_ratex_content_color() = runRaTeXUiTest {
        var localColor by mutableStateOf(Color.Red)
        var resolved = Color.Unspecified

        setContent {
            CompositionLocalProvider(LocalRaTeXContentColor provides localColor) {
                resolved = resolveRaTeXColor(Color.Unspecified)
            }
        }

        waitForIdle()
        assertEquals(Color.Red, resolved)

        localColor = Color.Blue
        waitForIdle()
        assertEquals(Color.Blue, resolved)
    }

    @Test
    fun unspecified_local_falls_back_to_black() = runRaTeXUiTest {
        var resolved = Color.Unspecified

        setContent {
            CompositionLocalProvider(LocalRaTeXContentColor provides Color.Unspecified) {
                resolved = resolveRaTeXColor(Color.Unspecified)
            }
        }

        waitForIdle()

        assertEquals(Color.Black, resolved)
    }

    @Test
    fun explicit_color_overrides_local_ratex_content_color() = runRaTeXUiTest {
        var resolved = Color.Unspecified

        setContent {
            CompositionLocalProvider(LocalRaTeXContentColor provides Color.Red) {
                resolved = resolveRaTeXColor(Color.Green)
            }
        }

        waitForIdle()

        assertEquals(Color.Green, resolved)
    }

    @Test
    fun explicit_transparent_color_is_preserved() = runRaTeXUiTest {
        var resolved = Color.Unspecified

        setContent {
            CompositionLocalProvider(LocalRaTeXContentColor provides Color.Red) {
                resolved = resolveRaTeXColor(Color.Transparent)
            }
        }

        waitForIdle()

        assertEquals(Color.Transparent, resolved)
    }
}
