package com.example.ui

import android.app.Application
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.local.AppDatabase
import com.example.data.repository.RefluxRepository
import com.example.ui.meal.AddMealScreen
import com.example.ui.symptom.AddSymptomScreen
import com.example.util.DateTimeUtils
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** A retroactive entry must show the selected day, not today. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
class RetroactiveEntryDateTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: AppDatabase
    private lateinit var viewModel: RefluxViewModel

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        db = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        viewModel = RefluxViewModel(app, RefluxRepository.create(db))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `meal form starts on the selected past day`() {
        val expected = DateTimeUtils.formatDateWithYear(DateTimeUtils.timestampForDayOffset(-1))

        composeRule.setContent {
            AddMealScreen(
                viewModel = viewModel,
                onNavigateBack = {},
                initialDayOffset = -1
            )
        }

        assertDisplayedDate(expected)
    }

    @Test
    fun `symptom form starts on the selected past day`() {
        val expected = DateTimeUtils.formatDateWithYear(DateTimeUtils.timestampForDayOffset(-1))

        composeRule.setContent {
            AddSymptomScreen(
                viewModel = viewModel,
                onNavigateBack = {},
                initialDayOffset = -1
            )
        }

        assertDisplayedDate(expected)
    }

    private fun assertDisplayedDate(expected: String) {
        val node = composeRule.onNodeWithTag("timestamp_display").fetchSemanticsNode()
        val displayed = node.config[SemanticsProperties.Text]
            .orEmpty()
            .joinToString { it.text }
        assertTrue("expected '$expected' in '$displayed'", displayed.contains(expected))
    }
}
