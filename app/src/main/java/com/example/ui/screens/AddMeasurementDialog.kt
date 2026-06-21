package com.example.ui.screens

import androidx.compose.foundation.border
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.IndicatorCatalog
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMeasurementDialog(
    language: String,
    initialIndicatorId: String?,
    onDismiss: () -> Unit,
    onSave: (indicatorId: String, value: Double, timestamp: Long, notes: String) -> Unit
) {
    val context = LocalContext.current

    var selectedId by remember { mutableStateOf(initialIndicatorId ?: "HGB") }
    var rawValue by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Dropdown selection triggers
    var indicatorListExpanded by remember { mutableStateOf(false) }
    var searchFilter by remember { mutableStateOf("") }

    val activeIndicator = IndicatorCatalog.getById(selectedId) ?: IndicatorCatalog.indicators.first()

    val filteredCatalog = IndicatorCatalog.indicators.filter {
        it.getName(language).lowercase().contains(searchFilter.lowercase()) ||
                it.id.lowercase().contains(searchFilter.lowercase())
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp)
                .testTag("add_measurement_dialog"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Loc.t("newMeasurement", language),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondaryDark)
                    }
                }

                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))

                // Input item 1: Select Indicator Selector Dropdown
                Text(
                    text = Loc.t("selectIndicator", language),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .border(1.dp, SoftPinkLight.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .clickable { indicatorListExpanded = true }
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${activeIndicator.getName(language)} (${activeIndicator.id})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimaryDark
                            )
                            Text(
                                text = "▾",
                                color = SoftPinkPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Indicator search selection list panel
                    DropdownMenu(
                        expanded = indicatorListExpanded,
                        onDismissRequest = { indicatorListExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .heightIn(max = 280.dp)
                    ) {
                        // Dropdown Search filter field
                        OutlinedTextField(
                            value = searchFilter,
                            onValueChange = { searchFilter = it },
                            placeholder = { Text(Loc.t("searchIndicators", language), fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "", tint = SoftPinkDark, modifier = Modifier.size(16.dp)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SoftPinkPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        )

                        filteredCatalog.forEach { item ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${item.getName(language)} (${item.id})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = TextPrimaryDark
                                    )
                                },
                                onClick = {
                                    selectedId = item.id
                                    indicatorListExpanded = false
                                    searchFilter = ""
                                }
                            )
                        }
                    }
                }

                // Input item 2: Numeric Value with locked Unit indicator prefix
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = rawValue,
                        onValueChange = { rawValue = it },
                        label = { Text(Loc.t("value", language)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SoftPinkPrimary,
                            unfocusedBorderColor = SoftPinkLight.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("measurement_value_input")
                    )

                    // Locked unit tag box
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SoftPinkLight.copy(alpha = 0.3f))
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = activeIndicator.unit,
                            color = SoftPinkDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }

                // Input item 3: Optional notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(Loc.t("notes", language)) },
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoftPinkPrimary,
                        unfocusedBorderColor = SoftPinkLight.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("measurement_notes_input")
                )

                // Trigger Action confirmation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = Loc.t("cancel", language), fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val parsedValue = rawValue.toDoubleOrNull()
                            if (parsedValue == null) {
                                Toast.makeText(context, Loc.t("fieldsError", language), Toast.LENGTH_SHORT).show()
                            } else {
                                onSave(selectedId, parsedValue, System.currentTimeMillis(), notes)
                                Toast.makeText(context, Loc.t("successSaved", language), Toast.LENGTH_SHORT).show()
                                onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftPinkPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("save_measurement_button")
                    ) {
                        Text(text = Loc.t("add", language), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
