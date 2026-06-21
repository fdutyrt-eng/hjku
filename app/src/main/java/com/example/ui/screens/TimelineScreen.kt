package com.example.ui.screens

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.db.MeasurementEntity
import com.example.data.db.OcrScanEntity
import com.example.data.db.UserEntity
import com.example.data.model.IndicatorCatalog
import com.example.data.model.IndicatorStatus
import com.example.ui.theme.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TimelineScreen(
    user: UserEntity,
    measurements: List<MeasurementEntity>,
    ocrHistory: List<OcrScanEntity>,
    onDeleteMeasurement: (Int) -> Unit,
    onDeleteScan: (Int) -> Unit
) {
    val lang = user.language
    val context = LocalContext.current

    // Navigation sub-tabs inside timeline
    var selectedSubTab by remember { mutableStateOf(0) } // 0 = Biomarkers, 1 = Photos/Docs
    var isDiaryMode by remember { mutableStateOf(true) } // Group repeat readings under a single entry (diary view)
    val expandedStates = remember { mutableStateMapOf<String, Boolean>() } // Expand state per biomarker id

    var selectedIndicatorFilter by remember { mutableStateOf<String?>(null) }
    var filterDropdownExpanded by remember { mutableStateOf(false) }

    // Aggregate unique active indicators present in the database to build filter menu
    val trackedIndicatorIds = measurements.map { it.indicatorId }.distinct()

    val filteredMeasurements = if (selectedIndicatorFilter == null) {
        measurements
    } else {
        measurements.filter { it.indicatorId == selectedIndicatorFilter }
    }

    // Modal controls for deleting items
    var itemToDelete by remember { mutableStateOf<MeasurementEntity?>(null) }
    var scanToDelete by remember { mutableStateOf<OcrScanEntity?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("timeline_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // Header Title block supporting light/dark themes natively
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
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sub Tab Bar: Biomarkers (ПОКАЗАТЕЛИ) vs Scans (ДОКУМЕНТЫ И ФОТО)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SoftPinkLight.copy(alpha = 0.2f))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    if (lang == "ru") "ПОКАЗАТЕЛИ" else "BIOMARKERS",
                    if (lang == "ru") "ДОКУМЕНТЫ И ФОТО" else "FILES & PHOTOS"
                ).forEachIndexed { index, text ->
                    val isSelected = selectedSubTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) SoftPinkPrimary else Color.Transparent)
                            .clickable { selectedSubTab = index }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = text,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tab 0: BIOMARKERS
            if (selectedSubTab == 0) {
                // Secondary Toolbar: Toggler (Classic Flat List vs Diary Grouping) and Filter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Segmented Button Toggler (Flat List vs Diary)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SoftPinkLight.copy(alpha = 0.15f))
                            .border(1.dp, SoftPinkLight.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf(
                            Pair(true, Loc.t("view_mode_diary", lang)),
                            Pair(false, if (lang == "ru") "СПИСОК" else "FLAT")
                        ).forEach { (isDiary, title) ->
                            val active = isDiaryMode == isDiary
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) SoftPinkPrimary else Color.Transparent)
                                    .clickable { isDiaryMode = isDiary }
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = title,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Filter dropdown + CSV Export Trigger
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Dropdown filter trigger
                        Box {
                            IconButton(
                                onClick = { filterDropdownExpanded = true },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                                    .border(1.dp, SoftPinkLight.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = "Filter",
                                    tint = SoftPinkDark,
                                    modifier = Modifier.size(18.dp)
                                )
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
                                    val catalogItem = IndicatorCatalog.getById(id)
                                    DropdownMenuItem(
                                        text = { Text(catalogItem?.getName(lang) ?: id) },
                                        onClick = {
                                            selectedIndicatorFilter = id
                                            filterDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // CSV Share button
                        IconButton(
                            onClick = { exportCsvReport(context, measurements, lang) },
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                                .border(1.dp, SoftPinkLight.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = Loc.t("exportCsv", lang),
                                tint = SoftPinkPrimary,
                                modifier = Modifier.size(18.dp)
                             )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(32.dp)
                        )
                    }
                } else {
                    if (isDiaryMode) {
                        // 1. DIARY GROUPED MODE
                        // Group measurements by indicatorId, sort list by latest date descending
                        val groupedItems = remember(filteredMeasurements) {
                            filteredMeasurements.groupBy { it.indicatorId }
                                .mapValues { (_, list) -> list.sortedByDescending { it.date } }
                                .entries.sortedByDescending { it.value.first().date }
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 90.dp)
                        ) {
                            items(groupedItems) { (indicatorId, list) ->
                                val latestItem = list.first()
                                val pastItems = list.drop(1)
                                val catalogItem = IndicatorCatalog.getById(indicatorId)

                                if (catalogItem != null) {
                                    val status = catalogItem.checkStatus(latestItem.value, user.gender)
                                    val isExpanded = expandedStates[indicatorId] ?: false
                                    val totalCount = list.size

                                    val dateLoc = if (lang == "ru") Locale("ru") else Locale.US
                                    val datePattern = if (lang == "ru") "dd MMMM yyyy, HH:mm" else "MMM dd, yyyy - hh:mm a"
                                    val dateStr = SimpleDateFormat(datePattern, dateLoc).format(Date(latestItem.date))

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(MaterialTheme.colorScheme.surface)
                                            .border(
                                                1.dp,
                                                if (isExpanded) SoftPinkPrimary.copy(alpha = 0.5f) else SoftPinkLight.copy(alpha = 0.3f),
                                                RoundedCornerShape(20.dp)
                                            )
                                    ) {
                                        // Main Latest Header Row
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    if (totalCount > 1) {
                                                        expandedStates[indicatorId] = !isExpanded
                                                    }
                                                }
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Dynamic healthy status color dot
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .background(status.color, CircleShape)
                                                )

                                                Spacer(modifier = Modifier.width(12.dp))

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = catalogItem.getName(lang),
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        if (totalCount > 1) {
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(CircleShape)
                                                                    .background(SoftPinkLight)
                                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(
                                                                    text = "x$totalCount",
                                                                    fontSize = 9.sp,
                                                                    fontWeight = FontWeight.ExtraBold,
                                                                    color = SoftPinkDark
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Text(
                                                        text = "$dateStr",
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    if (latestItem.notes.isNotEmpty()) {
                                                        Spacer(modifier = Modifier.height(3.dp))
                                                        Text(
                                                            text = latestItem.notes,
                                                            fontSize = 11.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(
                                                        text = latestItem.value.toString(),
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = status.color
                                                    )
                                                    Text(
                                                        text = catalogItem.unit,
                                                        fontSize = 10.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }

                                                if (totalCount > 1) {
                                                    Icon(
                                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                        contentDescription = "Expand",
                                                        tint = SoftPinkDark,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                } else {
                                                    // Single entry, show simple delete icon directly
                                                    IconButton(
                                                        onClick = { itemToDelete = latestItem },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Default.Delete,
                                                            contentDescription = "Delete",
                                                            tint = HighlightRed.copy(alpha = 0.7f),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Collapsible Previous Entries List (Timeline Diary theme)
                                        if (isExpanded && totalCount > 1) {
                                            Divider(color = SoftPinkLight.copy(alpha = 0.3f), thickness = 1.dp)
                                            
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                                            ) {
                                                // Latest entry in collapsed part can also be managed or deleted
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        // Connecting path node
                                                        Box(
                                                            modifier = Modifier
                                                                .padding(horizontal = 6.dp)
                                                                .size(6.dp)
                                                                .background(status.color, CircleShape)
                                                        )
                                                        Spacer(modifier = Modifier.width(10.dp))
                                                        Text(
                                                            text = "$dateStr (последний)",
                                                            fontSize = 11.sp,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            text = "${latestItem.value} ${catalogItem.unit}",
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = status.color
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        IconButton(
                                                            onClick = { itemToDelete = latestItem },
                                                            modifier = Modifier.size(28.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Default.Delete,
                                                                contentDescription = "Delete",
                                                                tint = HighlightRed.copy(alpha = 0.5f),
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                // List historical items descending
                                                pastItems.forEach { pastItem ->
                                                    val pastStatus = catalogItem.checkStatus(pastItem.value, user.gender)
                                                    val pastDateStr = SimpleDateFormat(datePattern, dateLoc).format(Date(pastItem.date))

                                                    Divider(
                                                        color = SoftPinkLight.copy(alpha = 0.2f),
                                                        modifier = Modifier.padding(start = 14.dp),
                                                        thickness = 0.5.dp
                                                    )

                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .padding(horizontal = 6.dp)
                                                                    .size(6.dp)
                                                                    .background(pastStatus.color, CircleShape)
                                                            )
                                                            Spacer(modifier = Modifier.width(10.dp))
                                                            Column {
                                                                Text(
                                                                    text = pastDateStr,
                                                                    fontSize = 11.sp,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                                if (pastItem.notes.isNotEmpty()) {
                                                                    Text(
                                                                        text = pastItem.notes,
                                                                        fontSize = 10.sp,
                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                                        lineHeight = 12.sp
                                                                    )
                                                                }
                                                            }
                                                        }

                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(
                                                                text = "${pastItem.value} ${catalogItem.unit}",
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = pastStatus.color
                                                            )
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            IconButton(
                                                                onClick = { itemToDelete = pastItem },
                                                                modifier = Modifier.size(28.dp)
                                                            ) {
                                                                Icon(
                                                                    Icons.Default.Delete,
                                                                    contentDescription = "Delete",
                                                                    tint = HighlightRed.copy(alpha = 0.5f),
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // 2. CLASSIC FLAT LIST MODE (Chronological flat entries)
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 90.dp)
                        ) {
                            items(filteredMeasurements.sortedByDescending { it.date }) { item ->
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
                                            .background(MaterialTheme.colorScheme.surface)
                                            .border(1.dp, SoftPinkLight.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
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
                                                    color = MaterialTheme.colorScheme.onSurface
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
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
            } else {
                // Tab 1: PHOTOS & MEDICAL DOCUMENTS SUB-SECTION (HEALTHVAULT FILES EXCLUSIVE)
                if (ocrHistory.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "",
                                tint = SoftPinkLight,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (lang == "ru") "Нет сохранённых фото и сканов документов" else "No saved clinical photos or scanned documents",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 90.dp)
                    ) {
                        items(ocrHistory.sortedByDescending { it.createdAt }) { scan ->
                            val scanDateStr = SimpleDateFormat(
                                if (lang == "ru") "dd MMMM yyyy, HH:mm" else "MMM dd, yyyy - hh:mm a",
                                if (lang == "ru") Locale("ru") else Locale.US
                            ).format(Date(scan.createdAt))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SoftPinkLight.copy(alpha = 0.3f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    // Row 1: Image Thumbnail + Analysis details + Delete button
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Render scanned photo using Coil or a styled placeholder for presets/PDF mockups
                                            if (scan.imageUri != null && scan.imageUri != "preset" && scan.imageUri.isNotBlank()) {
                                                AsyncImage(
                                                    model = scan.imageUri,
                                                    contentDescription = "Medical document preview",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(54.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .border(1.dp, SoftPinkLight, RoundedCornerShape(12.dp))
                                                )
                                            } else {
                                                // Styled lab report card icon placeholder
                                                Box(
                                                    modifier = Modifier
                                                        .size(54.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(SoftPinkLight.copy(alpha = 0.5f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Article,
                                                        contentDescription = "Document Scan placeholder",
                                                        tint = SoftPinkDark,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.width(12.dp))

                                            Column {
                                                Text(
                                                    text = if (scan.imageUri == "preset") {
                                                        if (lang == "ru") "Скан-образец лаборатории" else "Laboratory Demo Scan"
                                                    } else {
                                                        if (lang == "ru") "Фото анализа" else "Biomarker Document photo"
                                                    },
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = scanDateStr,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        IconButton(
                                            onClick = { scanToDelete = scan },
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

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Row 2: Extracted variables / results from that specific Scan file
                                    Text(
                                        text = if (lang == "ru") "РАСПОЗНАННЫЕ ПОКАЗАТЕЛИ:" else "EXTRACTED BIOMARKERS:",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SoftPinkDark,
                                        letterSpacing = 0.5.sp
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    val extracted = parseExtractedIndicators(scan.extractedJson)
                                    if (extracted.isEmpty()) {
                                        Text(
                                            text = if (lang == "ru") "Показатели не распознаны" else "No matching biomarkers identified",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        // Display beautifully parsed chips
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            extracted.forEach { (id, value) ->
                                                val c = IndicatorCatalog.getById(id)
                                                val displayName = c?.getName(lang) ?: id
                                                val statusColor = c?.checkStatus(value, user.gender)?.color ?: SoftPinkPrimary

                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(SoftPinkLight.copy(alpha = 0.2f))
                                                        .border(0.5.dp, SoftPinkLight, RoundedCornerShape(8.dp))
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "$displayName: $value ${c?.unit ?: ""}",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = statusColor
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1. Delete Measurement Dialog prompt
        itemToDelete?.let { item ->
            val catalogItem = IndicatorCatalog.getById(item.indicatorId)
            AlertDialog(
                onDismissRequest = { itemToDelete = null },
                shape = RoundedCornerShape(24.dp),
                title = { Text(Loc.t("confirmDeleteTitle", lang), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
                text = { Text(Loc.t("confirmDeleteDesc", lang), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp) },
                dismissButton = {
                    TextButton(onClick = { itemToDelete = null }) {
                        Text(Loc.t("cancel", lang), color = MaterialTheme.colorScheme.onSurfaceVariant)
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

        // 2. Delete Scan Document Dialog prompt
        scanToDelete?.let { scan ->
            AlertDialog(
                onDismissRequest = { scanToDelete = null },
                shape = RoundedCornerShape(24.dp),
                title = {
                    Text(
                        text = if (lang == "ru") "Удалить документ?" else "Delete Document?",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                text = {
                    Text(
                        text = if (lang == "ru") "Вы действительно хотите удалить этот фото-скан медицинского документа? Изменения необратимы." else "Are you sure you want to permanently delete this scanned medical record? This cannot be undone.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                },
                dismissButton = {
                    TextButton(onClick = { scanToDelete = null }) {
                        Text(Loc.t("cancel", lang), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteScan(scan.id)
                            scanToDelete = null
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

// Generate CSV data and launch direct share Intent
private fun exportCsvReport(context: Context, measurements: List<MeasurementEntity>, lang: String) {
    if (measurements.isEmpty()) return
    try {
        val stringBuilder = java.lang.StringBuilder()
        stringBuilder.append("Date,Indicator,Value,Unit,Notes\n")
        
        measurements.sortedByDescending { m -> m.date }.forEach { m ->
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

// Utility function to manually extract parsed indicators from saved JSON database
private fun parseExtractedIndicators(json: String): List<Pair<String, Double>> {
    val result = mutableListOf<Pair<String, Double>>()
    try {
        val regex = "\"indicatorId\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"value\"\\s*:\\s*([0-9.]+)"
            .toRegex(RegexOption.IGNORE_CASE)
        regex.findAll(json).forEach { match ->
            val id = match.groups[1]?.value ?: ""
            val value = match.groups[2]?.value?.toDoubleOrNull() ?: 0.0
            if (id.isNotEmpty()) {
                result.add(Pair(id, value))
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return result
}
