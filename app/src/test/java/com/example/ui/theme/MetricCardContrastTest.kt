package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/** WCAG 2.1 relative luminance and contrast for sRGB colors. */
class MetricCardContrastTest {

    private fun luminance(color: Color): Double {
        fun channel(value: Float): Double {
            val c = value.toDouble().coerceIn(0.0, 1.0)
            return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)
    }

    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    private val backgrounds = listOf(
        "Mahlzeiten" to MetricMealsBg,
        "Symptome" to MetricSymptomsBg,
        "Ø Stärke" to MetricIntensityBg
    )

    @Test
    fun `metric values keep AA contrast on every tinted background`() {
        backgrounds.forEach { (name, background) ->
            val ratio = contrast(background, MetricCardContent)
            assertTrue(
                "$name value contrast $ratio must be >= 4.5:1",
                ratio >= 4.5
            )
        }
    }

    @Test
    fun `metric labels keep AA contrast on every tinted background`() {
        backgrounds.forEach { (name, background) ->
            val ratio = contrast(background, MetricCardLabel)
            assertTrue(
                "$name label contrast $ratio must be >= 4.5:1",
                ratio >= 4.5
            )
        }
    }

    @Test
    fun `fixed metric foregrounds do not follow the dark theme`() {
        // Regression: theme-dependent onSurface/onSurfaceVariant were nearly white
        // in dark mode while the metric backgrounds stay fixed light tints.
        val darkOnSurface = Color(0xFFE2E3DC)
        val darkOnSurfaceVariant = Color(0xFFC2C8BC)
        backgrounds.forEach { (name, background) ->
            assertTrue(
                "$name: theme onSurface used to be unreadable",
                contrast(background, darkOnSurface) < 4.5
            )
            assertTrue(
                "$name: theme onSurfaceVariant used to be unreadable",
                contrast(background, darkOnSurfaceVariant) < 4.5
            )
            assertTrue(
                "$name: fixed foreground must be readable",
                contrast(background, MetricCardContent) >= 4.5
            )
        }
    }
}
