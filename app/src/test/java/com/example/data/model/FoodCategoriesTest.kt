package com.example.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FoodCategoriesTest {

    @Test
    fun `encode keeps catalogue order, removes duplicates and unknown keys`() {
        val encoded = FoodCategories.encode(
            listOf(
                FoodCategories.TOMATO,
                "unknown_key",
                FoodCategories.FAT,
                FoodCategories.TOMATO,
                "  "
            )
        )
        assertEquals("fat,tomato", encoded)
    }

    @Test
    fun `decode tolerates blanks and legacy empty values`() {
        assertEquals(emptyList<String>(), FoodCategories.decode(""))
        assertEquals(
            listOf(FoodCategories.CAFFEINE, FoodCategories.CARBONATED),
            FoodCategories.decode("carbonated,caffeine")
        )
    }

    @Test
    fun `labels are display-only and fall back to the key`() {
        assertEquals(
            listOf("Fettig", "Große Portion"),
            FoodCategories.labels(listOf(FoodCategories.LARGE_PORTION, FoodCategories.FAT))
        )
        assertEquals("legacy", FoodCategories.label("legacy"))
    }

    @Test
    fun `large portion category is part of the catalogue`() {
        assertTrue(FoodCategories.ALL.any { it.key == FoodCategories.LARGE_PORTION })
        assertEquals(18, FoodCategories.ALL.size)
        assertFalse(FoodCategories.ALL.map { it.key }.contains("stress"))
    }

    @Test
    fun `new categories are selectable, encodable and labelled`() {
        val expected = mapOf(
            FoodCategories.SWEET to "Süß",
            FoodCategories.SAVORY to "Deftig",
            FoodCategories.FRIED to "Frittiert",
            FoodCategories.STRONG_SPICY to "Stark würzig",
            FoodCategories.BLACK_GREEN_TEA to "Schwarz-/Grüntee",
            FoodCategories.DAIRY to "Milchprodukt",
            FoodCategories.VERY_HOT to "Sehr heiß"
        )
        for ((key, label) in expected) {
            assertTrue("missing category $key", FoodCategories.ALL.any { it.key == key })
            assertEquals(label, FoodCategories.label(key))
        }

        val encoded = FoodCategories.encode(
            listOf(FoodCategories.VERY_HOT, FoodCategories.SWEET, FoodCategories.DAIRY)
        )
        assertEquals("sweet,dairy,very_hot", encoded)
        assertEquals(
            listOf("Süß", "Milchprodukt", "Sehr heiß"),
            FoodCategories.labels(FoodCategories.decode(encoded))
        )
    }

    @Test
    fun `existing category keys stay stable`() {
        assertEquals("fat", FoodCategories.FAT)
        assertEquals("large_portion", FoodCategories.LARGE_PORTION)
        assertEquals(
            listOf(FoodCategories.FAT, FoodCategories.LARGE_PORTION),
            FoodCategories.decode("large_portion,fat")
        )
    }

    @Test
    fun `custom categories are appended without replacing built-in keys`() {
        val gluten = FoodCategories.Definition("custom_gluten", "Gluten")
        val all = FoodCategories.definitions(listOf(gluten))

        assertEquals(19, all.size)
        assertEquals(FoodCategories.ALL, all.take(18))
        assertEquals(gluten, all.last())

        // A custom entry cannot shadow a built-in key.
        val shadow = FoodCategories.definitions(
            listOf(FoodCategories.Definition(FoodCategories.FAT, "Falsch"))
        )
        assertEquals("Fettig", FoodCategories.label(FoodCategories.FAT, shadow))
        assertEquals(18, shadow.size)
    }

    @Test
    fun `custom keys survive encode decode and labels`() {
        val custom = listOf(FoodCategories.Definition("custom_gluten", "Gluten"))

        assertEquals(
            "fat,custom_gluten",
            FoodCategories.encode(listOf("custom_gluten", "fat", "unknown"), custom)
        )
        assertEquals(
            listOf("fat", "custom_gluten"),
            FoodCategories.decode("custom_gluten,fat", custom)
        )
        assertEquals(
            listOf("Fettig", "Gluten"),
            FoodCategories.labels(listOf(FoodCategories.FAT, "custom_gluten"), custom)
        )
        assertEquals("Gluten", FoodCategories.label("custom_gluten", custom))
    }

    @Test
    fun `decodeRaw keeps unknown keys so a deleted category can be scrubbed`() {
        assertEquals(
            listOf("fat", "custom_gluten"),
            FoodCategories.decodeRaw(" fat , custom_gluten ,fat, ")
        )
    }
}
