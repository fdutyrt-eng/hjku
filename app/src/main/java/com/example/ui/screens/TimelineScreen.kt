package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.db.MeasurementEntity
import com.example.data.db.UserEntity
import com.example.data.model.IndicatorCatalog
import com.example.data.model.IndicatorStatus
import com.example.ui.theme.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScreen(
    user: UserEntity,
    measurements: List<MeasurementEntity>,
    onDeleteMeasurement: (Int) -> Unit
) {
    val lang = user.language
    val context = LocalContext.current

    var selectedIndicatorFilter by remember { mutableStateOf<String?>(null) }
    var filterDropdownExpanded by remember { mutableStateOf(false) }

    // Aggregate unique active indicators present in the database to build a beautiful filter menu
    val trackedIndicatorIds = measurements.map { it.indicatorId }.distinct()

    val filteredMeasurements = if (selectedIndicatorFilter == null) {
        measurements
    } else {
        measurements.filter { it.indicatorId == selectedIndicatorFilter }
    }

    // Modal controls for deleting values
    var itemToDelete by remember { mutableStateOf<MeasurementEntity?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
            .testTag("timeline_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = Loc.t("tabHistory", lang).uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = SoftPinkDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (lang == "ru") "Хроника здоровья" else "Physiological Timeline",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                }

                // Filter button
                Box {
                    IconButton(
                        onClick = { filterDropdownExpanded = true },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White, RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter", tint = SoftPinkDark)
                    }

                    DropdownMenu(
                        expanded = filterDropdownExpanded,
                        onDismissRequest = { filterDropdownExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (lang == "ru") "Все показатели" else "All indicators") },
                            onClick = {
                                selectedIndicatorFilter = null
                                filterDropdownExpanded = false
                            }
                        )
                        trackedIndicatorIds.forEach { id ->
                            val item = IndicatorCatalog.getById(id)
                            DropdownMenuItem(
                                text = { Text(item?.getName(lang) ?: id) },
                                onClick = {
                                    selectedIndicatorFilter = id
                                    filterDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Export Actions row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Export CSV Card button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .clickable { exportCsvReport(context, measurements, lang) }
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Share, contentDescription = "", tint = SoftPinkPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = Loc.t("exportCsv", lang),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main history list
            if (filteredMeasurements.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = Loc.t("noHistYet", lang),
                        fontSize = 14.sp,
                        color = TextSecondaryDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(32.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(filteredMeasurements) { item ->
                        val catalogItem = IndicatorCatalog.getById(item.indicatorId)
                        if (catalogItem != null) {
                            val status = catalogItem.checkStatus(item.value, user.gender)
                            val statusLabel = when (status) {
                                IndicatorStatus.LOW -> Loc.t("belowRange", lang)
                                IndicatorStatus.HIGH -> Loc.t("aboveRange", lang)
                                IndicatorStatus.NORMAL -> Loc.t("healthy", lang)
                            }
                            val dateLoc = if (lang == "ru") Locale("ru") else Locale.US
                            val datePattern = if (lang == "ru") "dd MMMM yyyy, HH:mm" else "MMM dd, yyyy - hh:mm a"
                            val dateStr = SimpleDateFormat(datePattern, dateLoc).format(Date(item.date))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White)
                                    .border(1.dp, SoftPinkLight.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Status tag avatar dot
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(status.color, CircleShape)
                                    )

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = catalogItem.getName(lang),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimaryDark
                                        )
                                        Text(
                                            text = "$dateStr • $statusLabel",
                                            fontSize = 11.sp,
                                            color = if (status == IndicatorStatus.LOW || status == IndicatorStatus.HIGH) HighlightRed else SafeGreen,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (item.notes.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = item.notes,
                                                fontSize = 11.sp,
                                                color = TextSecondaryDark,
                                                lineHeight = 14.sp
                                            )
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = item.value.toString(),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = status.color
                                        )
                                        Text(
                                            text = catalogItem.unit,
                                            fontSize = 10.sp,
                                            color = TextSecondaryDark
                                        )
                                    }

                                    IconButton(
                                        onClick = { itemToDelete = item },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = HighlightRed.copy(alpha = 0.7f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Delete Dialog prompt
        itemToDelete?.let { item ->
            val catalogItem = IndicatorCatalog.getById(item.indicatorId)
            AlertDialog(
                onDismissRequest = { itemToDelete = null },
                shape = RoundedCornerShape(24.dp),
                title = { Text(Loc.t("confirmDeleteTitle", lang), fontWeight = FontWeight.Bold, color = TextPrimaryDark) },
                text = { Text(Loc.t("confirmDeleteDesc", lang), color = TextSecondaryDark, fontSize = 14.sp) },
                dismissButton = {
                    TextButton(onClick = { itemToDelete = null }) {
                        Text(Loc.t("cancel", lang), color = TextSecondaryDark)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteMeasurement(item.id)
                            itemToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HighlightRed)
                    ) {
                        Text(Loc.t("delete", lang), color = Color.White)
                    }
                }
            )
        }
    }
}

// Generate CSV data and launch direct Android Share Intent
private fun exportCsvReport(context: Context, measurements: List<MeasurementEntity>, lang: String) {
    if (measurements.isEmpty()) return
    try {
        val stringBuilder = java.lang.StringBuilder()
        stringBuilder.append("Date,Indicator,Value,Unit,Notes\n")
        
        measurements.forEach { m ->
            val catalog = IndicatorCatalog.getById(m.indicatorId)
            val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(m.date))
            val name = catalog?.getName(lang) ?: m.indicatorId
            stringBuilder.append("$dateStr,\"$name\",${m.value},\"${catalog?.unit ?: ""}\",\"${m.notes}\"\n")
        }

        val file = File(context.cacheDir, "health_vault_report.csv")
        file.writeText(stringBuilder.toString())

        val authority = "${context.packageName}.fileprovider"
        val contentUri = FileProvider.getUriForFile(context, authority, file)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_SUBJECT, "HealthVault Biomarkers Report")
            putExtra(Intent.EXTRA_STREAM, contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        
        context.startActivity(Intent.createChooser(intent, "Share CSV Report"))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
