package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.FoodCategories

/**
 * Reusable category picker for the food dialogs.
 *
 * User-defined categories are shown first: they used to be appended after the
 * 18 built-in chips in a dialog and were clipped below the visible area, so
 * users could not see them when creating a food.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryChipGrid(
    categories: List<FoodCategories.Definition>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val builtInKeys = FoodCategories.ALL.map { it.key }.toSet()
    val custom = categories.filterNot { it.key in builtInKeys }
    val builtIn = categories.filter { it.key in builtInKeys }

    Column(
        modifier = modifier
            .heightIn(max = 240.dp)
            .verticalScroll(rememberScrollState())
    ) {
        if (custom.isNotEmpty()) {
            Text(
                text = "Eigene Kategorien",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                custom.forEach { category ->
                    FilterChip(
                        selected = category.key in selected,
                        onClick = { onToggle(category.key) },
                        label = { Text(category.label) },
                        modifier = Modifier.testTag("food_category_${category.key}")
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Standardkategorien",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            builtIn.forEach { category ->
                FilterChip(
                    selected = category.key in selected,
                    onClick = { onToggle(category.key) },
                    label = { Text(category.label) },
                    modifier = Modifier.testTag("food_category_${category.key}")
                )
            }
        }
    }
}
