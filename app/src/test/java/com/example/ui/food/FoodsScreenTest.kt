package com.example.ui.food

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.local.AppDatabase
import com.example.data.model.FoodCategories
import com.example.data.repository.RefluxRepository
import com.example.ui.RefluxViewModel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Custom categories must be selectable in the food editor and persist. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
class FoodsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: AppDatabase
    private lateinit var repository: RefluxRepository
    private lateinit var viewModel: RefluxViewModel

    @Before
    fun setUp() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        db = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RefluxRepository.create(db)
        viewModel = RefluxViewModel(app, repository)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `custom category chip assigns and saves to the selected food`() = runBlocking {
        val key = repository.addCustomCategory("Gluten")
        val breadId = repository.insertCustomFood("Brot")

        composeRule.setContent {
            FoodsScreen(viewModel = viewModel)
        }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("food_row_$breadId").fetchSemanticsNodes().isNotEmpty()
        }


        composeRule.onNodeWithTag("open_custom_categories_button").assertExists()
        composeRule.onNodeWithTag("food_row_$breadId").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithTag("food_category_$key").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("food_category_$key").performClick()
        composeRule.onNodeWithTag("food_category_save_button").performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("food_category_save_button")
                .fetchSemanticsNodes().isEmpty()
        }
        assertEquals(key, db.foodDao().getFoodById(breadId)!!.categories)
        assertEquals(
            listOf(key),
            FoodCategories.decode(
                db.foodDao().getFoodById(breadId)!!.categories,
                listOf(FoodCategories.Definition(key, "Gluten"))
            )
        )
    }
}
