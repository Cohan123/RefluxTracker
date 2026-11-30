package com.example.ui.food

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FoodCategoryEntity
import com.example.ui.RefluxViewModel

/**
 * Management screen for user-defined food analysis categories (e.g. "Gluten").
 * Categories are stored locally, can be renamed/deleted and are included in
 * every future analysis. Deleting removes the key from foods, never meals.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomCategoriesScreen(
    viewModel: RefluxViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customCategories by viewModel.customCategories.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<FoodCategoryEntity?>(null) }
    var deleteCandidate by remember { mutableStateOf<FoodCategoryEntity?>(null) }
    var name by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Eigene Kategorien", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("custom_categories_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("custom_categories_screen")
        ) {
            Text(
                text = "Eigene Analysemerkmale für Lebensmittel, z. B. „Gluten“. " +
                    "Weise sie einem Lebensmittel zu; die Auswertung berücksichtigt " +
                    "sie automatisch. Bestehende Einträge bleiben unverändert.",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (showAddDialog || editing != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("custom_category_form"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (editing != null) {
                                "Kategorie bearbeiten"
                            } else {
                                "Neue Kategorie"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Der Name wird in Auswertung und Auswahl angezeigt.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Name der Kategorie") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_category_name_field")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = {
                                    if (name.isNotBlank()) {
                                        val trimmed = name.trim()
                                        if (editing != null) {
                                            viewModel.updateCustomCategory(editing!!.key, trimmed)
                                            editing = null
                                        } else {
                                            viewModel.addCustomCategory(trimmed) {
                                                showAddDialog = false
                                            }
                                        }
                                        name = ""
                                    }
                                },
                                enabled = name.isNotBlank(),
                                modifier = Modifier.testTag("custom_category_save_button")
                            ) {
                                Text(if (editing != null) "Speichern" else "Hinzufügen")
                            }
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            TextButton(onClick = {
                                showAddDialog = false
                                editing = null
                                name = ""
                            }) {
                                Text("Abbrechen")
                            }
                        }
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        name = ""
                        showAddDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("add_custom_category_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text("Neue Kategorie anlegen")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (customCategories.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Noch keine eigenen Kategorien",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Lege oben eine Kategorie an und weise sie anschließend " +
                            "im Lebensmittel-Editor mehreren Lebensmitteln zu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(customCategories, key = { it.key }) { category ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_category_row_${category.key}"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = category.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = category.key,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        name = category.label
                                        editing = category
                                    },
                                    modifier = Modifier.testTag("custom_category_edit_${category.key}")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Kategorie bearbeiten")
                                }
                                IconButton(
                                    onClick = { deleteCandidate = category },
                                    modifier = Modifier.testTag("custom_category_delete_${category.key}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Kategorie löschen")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    deleteCandidate?.let { category ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Kategorie löschen?") },
            text = {
                Text(
                    "„${category.label}“ wird aus allen Lebensmitteln entfernt. " +
                        "Deine erfassten Mahlzeiten und Symptome bleiben unverändert."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCustomCategory(category.key)
                        deleteCandidate = null
                    },
                    modifier = Modifier.testTag("custom_category_delete_confirm")
                ) {
                    Text("Löschen")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("Abbrechen")
                }
            }
        )
    }
}
