package com.example.ui.food

import android.app.Application
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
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
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Custom analysis categories must be creatable, editable and deletable. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
class CustomCategoriesScreenTest {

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
    fun `a new category is persisted and can be renamed without changing its key`() {
        composeRule.setContent {
            CustomCategoriesScreen(viewModel = viewModel, onNavigateBack = {})
        }

        composeRule.onNodeWithTag("add_custom_category_button").performClick()
        composeRule.onNodeWithTag("custom_category_name_field")
            .performTextReplacement("Gluten")
        composeRule.onNodeWithTag("custom_category_save_button").performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("custom_category_row_custom_gluten")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("custom_category_edit_custom_gluten").performClick()
        composeRule.onNodeWithTag("custom_category_name_field")
            .performTextReplacement("Glutenfrei")
        composeRule.onNodeWithTag("custom_category_save_button").performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("custom_category_name_field")
                .fetchSemanticsNodes().isEmpty()
        }
        runBlocking {
            kotlinx.coroutines.withTimeout(5_000) {
                while (db.foodCategoryDao().getCategories().single().label != "Glutenfrei") {
                    kotlinx.coroutines.delay(10)
                }
            }
            val created = db.foodCategoryDao().getCategories().single()
            assertEquals("custom_gluten", created.key)
            assertEquals("Glutenfrei", created.label)
        }
    }

    @Test
    fun `deleting a category removes its key from foods but keeps meals`() {
        runBlocking {
            val key = repository.addCustomCategory("Gluten")
            val breadId = repository.insertCustomFood("Brot")
            repository.updateFoodCategories(
                breadId,
                listOf(FoodCategories.FAT, key),
                listOf(FoodCategories.Definition(key, "Gluten"))
            )
            repository.addMeal(1_000L, "Mittagessen", "Normal", "", listOf(breadId))
        }
        val key = "custom_gluten"
        val breadId = runBlocking { db.foodDao().getFoodByName("Brot")!!.id }

        composeRule.setContent {
            CustomCategoriesScreen(viewModel = viewModel, onNavigateBack = {})
        }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("custom_category_row_$key")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("custom_category_delete_$key").performClick()
        composeRule.onNodeWithTag("custom_category_delete_confirm").performClick()

        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTag("custom_category_row_$key")
                .fetchSemanticsNodes().isEmpty()
        }
        runBlocking {
            assertEquals(emptyList<String>(), db.foodCategoryDao().getCategories().map { it.key })
            assertEquals(FoodCategories.FAT, db.foodDao().getFoodById(breadId)!!.categories)
            assertFalse(
                FoodCategories.decodeRaw(db.foodDao().getFoodById(breadId)!!.categories)
                    .contains(key)
            )
            assertEquals(1, db.mealDao().getMealWithFoodsById(1)!!.foods.size)
        }
    }

    @Test
    fun `empty state is shown when no custom category exists`() {
        composeRule.setContent {
            CustomCategoriesScreen(viewModel = viewModel, onNavigateBack = {})
        }
        composeRule.onNodeWithTag("custom_categories_screen").assertExists()
        composeRule.onAllNodesWithTag("custom_category_row_custom_gluten").assertCountEquals(0)
    }
}
