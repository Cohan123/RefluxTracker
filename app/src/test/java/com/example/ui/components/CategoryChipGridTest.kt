package com.example.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.model.FoodCategories
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
class CategoryChipGridTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `custom categories are visible immediately and all chips stay reachable`() {
        val gluten = FoodCategories.Definition("custom_gluten", "Gluten")
        val categories = FoodCategories.definitions(listOf(gluten))

        composeRule.setContent {
            CategoryChipGrid(
                categories = categories,
                selected = emptySet(),
                onToggle = {}
            )
        }

        // Regression: custom categories used to be appended after all built-ins
        // in a non-scrollable dialog and were clipped out of view.
        composeRule.onNodeWithTag("food_category_custom_gluten").assertIsDisplayed()
        composeRule.onNodeWithTag("food_category_fat").performScrollTo()
        composeRule.onNodeWithTag("food_category_fat").assertIsDisplayed()
        composeRule.onNodeWithTag("food_category_large_portion").performScrollTo()
        composeRule.onNodeWithTag("food_category_large_portion").assertIsDisplayed()
    }
}
