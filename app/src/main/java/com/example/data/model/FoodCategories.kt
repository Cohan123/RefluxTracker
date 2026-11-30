package com.example.data.model

/**
 * Analyses categories that can be assigned to a food.
 *
 * The stable [key] values are persisted in the database; the German [label] is
 * only used for display. Categories are metadata for the analysis, **not**
 * independent triggers: a category is only evaluated when the user assigned it
 * to a food (or selected "large portion" at meal level).
 *
 * Assignment is deliberately manual. The default catalogue ships with sensible
 * initial values, but the analysis never derives a category from a food name.
 */
object FoodCategories {

    const val FAT = "fat"
    const val SPICY = "spicy"
    const val SOUR = "sour"
    const val TOMATO = "tomato"
    const val CITRUS = "citrus"
    const val CHOCOLATE = "chocolate"
    const val CAFFEINE = "caffeine"
    const val ALCOHOL = "alcohol"
    const val CARBONATED = "carbonated"
    const val ONION_GARLIC = "onion_garlic"
    const val SWEET = "sweet"
    const val SAVORY = "savory"
    const val FRIED = "fried"
    const val STRONG_SPICY = "strong_spicy"
    const val BLACK_GREEN_TEA = "black_green_tea"
    const val DAIRY = "dairy"
    const val VERY_HOT = "very_hot"
    const val LARGE_PORTION = "large_portion"

    data class Definition(val key: String, val label: String)

    val ALL: List<Definition> = listOf(
        Definition(FAT, "Fettig"),
        Definition(SPICY, "Scharf"),
        Definition(SOUR, "Sauer"),
        Definition(TOMATO, "Tomate"),
        Definition(CITRUS, "Zitrus"),
        Definition(CHOCOLATE, "Schokolade"),
        Definition(CAFFEINE, "Kaffee/Koffein"),
        Definition(ALCOHOL, "Alkohol"),
        Definition(CARBONATED, "Kohlensäure"),
        Definition(ONION_GARLIC, "Zwiebel/Knoblauch"),
        Definition(SWEET, "Süß"),
        Definition(SAVORY, "Deftig"),
        Definition(FRIED, "Frittiert"),
        Definition(STRONG_SPICY, "Stark würzig"),
        Definition(BLACK_GREEN_TEA, "Schwarz-/Grüntee"),
        Definition(DAIRY, "Milchprodukt"),
        Definition(VERY_HOT, "Sehr heiß"),
        Definition(LARGE_PORTION, "Große Portion")
    )

    private val byKey: Map<String, Definition> = ALL.associateBy { it.key }

    /**
     * Default catalogue plus user-defined categories. Custom keys never replace
     * a built-in key, so existing assignments and their meaning stay stable.
     */
    fun definitions(custom: List<Definition> = emptyList()): List<Definition> {
        if (custom.isEmpty()) return ALL
        val builtInKeys = ALL.map { it.key }.toSet()
        return ALL + custom
            .filter { it.key.isNotBlank() && it.key !in builtInKeys }
            .distinctBy { it.key }
    }

    fun label(key: String, custom: List<Definition> = emptyList()): String =
        definitions(custom).firstOrNull { it.key == key }?.label ?: byKey[key]?.label ?: key

    /**
     * Keeps only known keys (defaults + [custom]), removes duplicates and
     * preserves catalogue order with custom entries appended.
     */
    fun normalize(keys: Iterable<String>, custom: List<Definition> = emptyList()): List<String> {
        val selected = keys.map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        return definitions(custom).map { it.key }.filter { it in selected }
    }

    /** Decodes the comma-separated keys stored in `foods.categories`. */
    fun decode(stored: String, custom: List<Definition> = emptyList()): List<String> =
        normalize(stored.split(','), custom)

    /** Decodes stored keys without filtering - used to scrub a deleted category. */
    fun decodeRaw(stored: String): List<String> =
        stored.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()

    fun encode(keys: Iterable<String>, custom: List<Definition> = emptyList()): String =
        normalize(keys, custom).joinToString(",")

    fun labels(keys: Iterable<String>, custom: List<Definition> = emptyList()): List<String> =
        normalize(keys, custom).map { label(it, custom) }
}
