package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.example.data.model.IndicatorCatalog
import com.example.data.model.IndicatorStatus
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    user: UserEntity,
    measurements: List<MeasurementEntity>,
    favorites: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onAddEntryClick: (String?) -> Unit,
    onAiScannerClick: () -> Unit,
    onIndicatorClick: (String) -> Unit
) {
    val lang = user.language

    // Fetch latest values for our main vitals showcase
    val latestHr = measurements.firstOrNull { it.indicatorId == "HR" }
    val latestGlucose = measurements.firstOrNull { it.indicatorId == "GLUCOSE" }
    val latestSpo2 = measurements.firstOrNull { it.indicatorId == "SPO2" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
            .testTag("dashboard_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Welcome Header matching the requested design
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = Loc.t("dailySummary", lang),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = SoftPinkDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${Loc.t("hello", lang)} ${user.firstName}!",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                }
                // Avatar representation with initials
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(SoftPinkPrimary, CircleShape)
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val initials = if (user.firstName.isNotEmpty()) user.firstName.take(2).uppercase() else "MJ"
                    Text(
                        text = initials,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Hero Glassmorphism dynamic card widget
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(SoftPinkLight, SoftPinkPrimary, SoftPinkDark)
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Badge(
                        containerColor = Color.White.copy(alpha = 0.25f),
                        contentColor = Color.White,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Text(
                            text = Loc.t("todayVitals", lang),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = Loc.t("lastSync", lang).uppercase(),
                            fontSize = 9.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            letterSpacing = 1.sp
                        )
                        val lastSyncTime = measurements.firstOrNull()?.date?.let {
                            val pattern = if (lang == "ru") "HH:mm" else "hh:mm a"
                            val loc = if (lang == "ru") Locale("ru") else Locale.US
                            SimpleDateFormat(pattern, loc).format(Date(it))
                        } ?: (if (lang == "ru") "12:00" else "12:00 PM")
                        Text(
                            text = lastSyncTime,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Primary Vital Number
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val hrVal = latestHr?.value?.toInt()?.toString() ?: "72"
                    Text(
                        text = hrVal,
                        fontSize = 52.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        lineHeight = 52.sp
                    )
                    Text(
                        text = "bpm",
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Text(
                    text = if (latestHr == null) Loc.t("sampleRestingRate", lang) else Loc.t("perfectRange", lang),
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Vitals subgrid card (Glucose & Oxygen Saturation)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Glucose
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = Loc.t("glucoseTitle", lang),
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val glucoseVal = latestGlucose?.value?.toString() ?: "5.4"
                            Text(
                                text = "$glucoseVal mmol/L",
                                fontSize = 16.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Oxygen
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(18.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = Loc.t("oxygenTitle", lang),
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.7f),
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val spo2Val = latestSpo2?.value?.toInt()?.toString() ?: "99"
                            Text(
                                text = "$spo2Val %",
                                fontSize = 16.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Add Entry action card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .border(1.dp, SoftPinkLight.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                        .clickable { onAddEntryClick(null) }
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(BackgroundLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "", tint = SoftPinkPrimary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = Loc.t("addEntry", lang),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    }
                }

                // AI Scanner action card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White)
                        .border(1.dp, SoftPinkLight.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                        .clickable { onAiScannerClick() }
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(BackgroundLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "", tint = SoftPinkPrimary)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = Loc.t("aiScanner", lang),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark
                        )
                    }
                }
            }
        }

        // Favorite Indicators Title Bar and Quick Add Block
        item {
            Text(
                text = Loc.t("favorites_title", lang).uppercase(),
                fontSize = 11.sp,
                color = SoftPinkDark,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        val AmberGold = Color(0xFFFFB300)
        val favoriteItems = IndicatorCatalog.indicators.filter { favorites.contains(it.id) }
        if (favoriteItems.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.StarBorder,
                            contentDescription = "",
                            tint = SoftPinkLight,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = Loc.t("no_favorites_yet", lang),
                            fontSize = 12.sp,
                            color = TextSecondaryDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            }
        } else {
            items(favoriteItems) { indicator ->
                val latest = measurements.filter { it.indicatorId == indicator.id }.maxByOrNull { it.date }
                val status = latest?.let { indicator.checkStatus(it.value, user.gender) }
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(1.dp, SoftPinkLight.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .clickable { onIndicatorClick(indicator.id) }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Unstar button
                        IconButton(
                            onClick = { onToggleFavorite(indicator.id) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Unfavorite",
                                tint = AmberGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(4.dp))
                        
                        Column {
                            Text(
                                text = indicator.getName(lang),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryDark
                            )
                            if (latest != null && status != null) {
                                val dateLoc = if (lang == "ru") Locale("ru") else Locale.US
                                val datePattern = if (lang == "ru") "dd MMMM yyyy" else "MMM dd, yyyy"
                                val dateStr = SimpleDateFormat(datePattern, dateLoc).format(Date(latest.date))
                                Text(
                                    text = "${Loc.t("last_sync", lang)}: $dateStr",
                                    fontSize = 11.sp,
                                    color = TextSecondaryDark
                                )
                            } else {
                                Text(
                                    text = if (lang == "ru") "Нет записей" else "No entries recorded",
                                    fontSize = 11.sp,
                                    color = TextSecondaryDark
                                )
                            }
                        }
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (latest != null && status != null) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = latest.value.toString(),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = status.color
                                )
                                Text(
                                    text = indicator.unit,
                                    fontSize = 10.sp,
                                    color = TextSecondaryDark
                                )
                            }
                        } else {
                            Text(
                                text = "--",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.LightGray
                            )
                        }
                        
                        // Rapid direct add button!
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(SoftPinkLight.copy(alpha = 0.15f), CircleShape)
                                .clickable { onAddEntryClick(indicator.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = Loc.t("quick_add", lang),
                                tint = SoftPinkPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Recent Analysis Title Bar
        item {
            Text(
                text = Loc.t("recentAnalysis", lang).uppercase(),
                fontSize = 11.sp,
                color = SoftPinkDark,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Empty logs fallback display
        if (measurements.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "✨",
                            fontSize = 32.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = Loc.t("noMeasurementsText", lang),
                            fontSize = 14.sp,
                            color = TextSecondaryDark,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        } else {
            // Display latest 3 measurements with status highlight alerts
            val recentLogs = measurements.take(3)
            items(recentLogs) { log ->
                val catalogItem = IndicatorCatalog.getById(log.indicatorId)
                if (catalogItem != null) {
                    val status = catalogItem.checkStatus(log.value, user.gender)
                    val statusLabel = when (status) {
                        IndicatorStatus.LOW -> Loc.t("belowRange", lang)
                        IndicatorStatus.HIGH -> Loc.t("aboveRange", lang)
                        IndicatorStatus.NORMAL -> Loc.t("healthy", lang)
                    }

                    val dateLoc = if (lang == "ru") Locale("ru") else Locale.US
                    val datePattern = if (lang == "ru") "dd MMMM yyyy" else "MMM dd, yyyy"
                    val dateStr = SimpleDateFormat(datePattern, dateLoc).format(Date(log.date))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .border(1.dp, SoftPinkLight.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                            .clickable { onIndicatorClick(log.indicatorId) }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            // Mini category avatar badge
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(status.color.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = log.indicatorId.take(2),
                                    color = status.color,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = catalogItem.getName(lang),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                                Text(
                                    text = "$statusLabel • $dateStr",
                                    fontSize = 11.sp,
                                    color = if (status == IndicatorStatus.LOW || status == IndicatorStatus.HIGH) HighlightRed else SafeGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = log.value.toString(),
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
                    }
                }
            }
        }
    }
}
