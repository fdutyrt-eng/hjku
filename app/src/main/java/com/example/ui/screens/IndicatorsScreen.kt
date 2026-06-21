package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.MeasurementEntity
import com.example.data.db.UserEntity
import com.example.data.model.Indicator
import com.example.data.model.IndicatorCatalog
import com.example.data.model.IndicatorCategory
import com.example.data.model.IndicatorStatus
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AmberGold = Color(0xFFFFB300)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndicatorsScreen(
    user: UserEntity,
    measurements: List<MeasurementEntity>,
    favorites: Set<String>,
    selectedIndicatorId: String?,
    onIndicatorSelected: (String?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddEntryClick: (String) -> Unit // pass the selected indicator to manual entry
) {
    val lang = user.language

    // If an indicator is selected, show details view
    if (selectedIndicatorId != null) {
        val indicator = IndicatorCatalog.getById(selectedIndicatorId)
        if (indicator != null) {
            IndicatorDetailsView(
                user = user,
                indicator = indicator,
                measurements = measurements.filter { it.indicatorId == selectedIndicatorId }.sortedBy { it.date },
                favorites = favorites,
                onToggleFavorite = onToggleFavorite,
                onBack = { onIndicatorSelected(null) },
                onAddClick = { onAddEntryClick(selectedIndicatorId) }
            )
            return
        }
    }

    // Main Catalog view
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<IndicatorCategory?>(null) }

    val categories = IndicatorCategory.values()
    val filteredIndicators = IndicatorCatalog.indicators.filter { indicator ->
        val matchesSearch = indicator.getName(lang).lowercase().contains(searchQuery.lowercase()) ||
                indicator.id.lowercase().contains(searchQuery.lowercase())
        val matchesCategory = selectedCategory == null || indicator.category == selectedCategory
        matchesSearch && matchesCategory
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .testTag("indicators_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Upper Title Header
        item {
            Column(modifier = Modifier.padding(top = 16.dp)) {
                Text(
                    text = Loc.t("tabIndicators", lang).uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = SoftPinkDark
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (lang == "ru") "Медицинские маркеры" else "Health Indicators",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )
            }
        }

        // Search Bar matching iOS aesthetic
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(Loc.t("searchIndicators", lang), fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "", tint = SoftPinkDark) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SoftPinkPrimary,
                    unfocusedBorderColor = SoftPinkLight.copy(alpha = 0.5f),
                    focusedLabelColor = SoftPinkDark
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_indicators_input")
            )
        }

        // Category Pill Selectors row
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // "All" Category
                item {
                    val isSelected = selectedCategory == null
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) SoftPinkPrimary else Color.White
                            )
                            .border(
                                1.dp,
                                if (isSelected) SoftPinkPrimary else SoftPinkLight.copy(alpha = 0.5f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedCategory = null }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (lang == "ru") "Все" else "All",
                            color = if (isSelected) Color.White else TextPrimaryDark,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    val label = if (lang == "ru") cat.ru else cat.en
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) SoftPinkPrimary else Color.White
                            )
                            .border(
                                1.dp,
                                if (isSelected) SoftPinkPrimary else SoftPinkLight.copy(alpha = 0.5f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedCategory = cat }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else TextPrimaryDark,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Indicators List
        items(filteredIndicators) { indicator ->
            val latestVal = measurements.filter { it.indicatorId == indicator.id }.maxByOrNull { it.date }
            val (minRef, maxRef) = indicator.getRange(user.gender)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(1.dp, SoftPinkLight.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .clickable { onIndicatorSelected(indicator.id) }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isFav = favorites.contains(indicator.id)
                IconButton(
                    onClick = { onToggleFavorite(indicator.id) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Toggle Favorite",
                        tint = if (isFav) AmberGold else Color(0xFFCCCCCC),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = indicator.getName(lang),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (minRef != null && maxRef != null) {
                            "${Loc.t("normalInterval", lang)}: $minRef - $maxRef ${indicator.unit}"
                        } else if (maxRef != null) {
                            "${Loc.t("normalInterval", lang)}: < $maxRef ${indicator.unit}"
                        } else if (minRef != null) {
                            "${Loc.t("normalInterval", lang)}: > $minRef ${indicator.unit}"
                        } else {
                            indicator.category.name
                        },
                        fontSize = 11.sp,
                        color = TextSecondaryDark
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (latestVal != null) {
                        val status = indicator.checkStatus(latestVal.value, user.gender)
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = latestVal.value.toString(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = status.color
                            )
                            Text(
                                text = indicator.unit,
                                fontSize = 10.sp,
                                color = status.color,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(MaterialTheme.colorScheme.background, CircleShape)
                            .clickable { onAddEntryClick(indicator.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Log",
                            tint = SoftPinkPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IndicatorDetailsView(
    user: UserEntity,
    indicator: Indicator,
    measurements: List<MeasurementEntity>, // past logs sorted ascending
    favorites: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onBack: () -> Unit,
    onAddClick: () -> Unit
) {
    val lang = user.language
    val latestVal = measurements.lastOrNull()
    val status = latestVal?.let { indicator.checkStatus(it.value, user.gender) }
    val (minRef, maxRef) = indicator.getRange(user.gender)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Back toolbar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimaryDark)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = indicator.getName(lang),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                }

                val isFav = favorites.contains(indicator.id)
                IconButton(onClick = { onToggleFavorite(indicator.id) }) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Toggle Favorite",
                        tint = if (isFav) AmberGold else Color(0xFFCCCCCC),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Big numeric value summary card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (latestVal != null) {
                        val statusLabel = when (status) {
                            IndicatorStatus.LOW -> Loc.t("belowRange", lang)
                            IndicatorStatus.HIGH -> Loc.t("aboveRange", lang)
                            IndicatorStatus.NORMAL -> Loc.t("healthy", lang)
                            null -> ""
                        }

                        Text(
                            text = latestVal.value.toString(),
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Black,
                            color = status?.color ?: SoftPinkPrimary
                        )
                        Text(
                            text = indicator.unit,
                            fontSize = 14.sp,
                            color = TextSecondaryDark,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    status?.color?.copy(alpha = 0.15f) ?: Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = statusLabel,
                                color = status?.color ?: Color.Gray,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    } else {
                        Text(
                            text = "--",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.LightGray
                        )
                        Text(
                            text = Loc.t("noHistoryForIndicator", lang),
                            fontSize = 13.sp,
                            color = TextSecondaryDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }

        // Chart trend card
        if (measurements.isNotEmpty()) {
            item {
                Text(
                    text = if (lang == "ru") "График динамики" else "Progress History",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftPinkDark,
                    letterSpacing = 1.sp
                )
            }
            item {
                val chartPoints = measurements.map {
                    val pStatus = indicator.checkStatus(it.value, user.gender)
                    GraphPoint(
                        value = it.value,
                        timestamp = it.date,
                        isAbnormal = pStatus == IndicatorStatus.LOW || pStatus == IndicatorStatus.HIGH
                    )
                }
                LineGraph(
                    points = chartPoints,
                    minNormal = minRef,
                    maxNormal = maxRef,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, SoftPinkLight.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                )
            }
        }

        // Details Description
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = if (lang == "ru") "Описание маркера" else "Biomarker Reference",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = indicator.getDescription(lang),
                        fontSize = 13.sp,
                        color = TextSecondaryDark,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Divider(color = BackgroundLight)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = Loc.t("normalInterval", lang),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (minRef != null && maxRef != null) {
                            "$minRef - $maxRef ${indicator.unit}"
                        } else if (maxRef != null) {
                            "< $maxRef ${indicator.unit}"
                        } else if (minRef != null) {
                            "> $minRef ${indicator.unit}"
                        } else {
                            if (lang == "ru") "Показатели индивидуальны" else "Depends on physiological condition"
                        },
                        fontSize = 13.sp,
                        color = SafeGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Button to write custom log
        item {
            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftPinkPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = "")
                Spacer(modifier = Modifier.width(6.dp))
                Text(Loc.t("addEntry", lang), fontWeight = FontWeight.Bold)
            }
        }

        // Historic Logs table list
        if (measurements.isNotEmpty()) {
            item {
                Text(
                    text = if (lang == "ru") "История замеров" else "Historical Logs",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftPinkDark,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(measurements.reversed()) { log ->
                val dateLoc = if (lang == "ru") Locale("ru") else Locale.US
                val datePattern = if (lang == "ru") "dd MMMM yyyy" else "MMM dd, yyyy"
                val dateStr = SimpleDateFormat(datePattern, dateLoc).format(Date(log.date))
                val logStatus = indicator.checkStatus(log.value, user.gender)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = dateStr, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                            if (log.notes.isNotEmpty()) {
                                Text(text = log.notes, fontSize = 11.sp, color = TextSecondaryDark)
                            }
                        }
                        Text(
                            text = "${log.value} ${indicator.unit}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = logStatus.color
                        )
                    }
                }
            }
        }
    }
}
