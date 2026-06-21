package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.api.ExtractedIndicator
import com.example.data.model.IndicatorCatalog
import com.example.ui.theme.*

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OcrScreen(
    language: String,
    ocrScanning: Boolean,
    revisedIndicators: List<ExtractedIndicator>,
    showScanReviewPanel: Boolean,
    onRunScan: (Bitmap?) -> Unit,
    onSimulatePreset: () -> Unit,
    onCancelReview: () -> Unit,
    onCommitResults: (Set<String>) -> Unit
) {
    val context = LocalContext.current
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri).use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    onRunScan(bitmap)
                }
            } catch (e: Exception) {
                // fallback to mock if failed reading stream
                onRunScan(null)
            }
        }
    }

    // Capture checkboxes logic in review sheet
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    LaunchedEffect(revisedIndicators) {
        selectedIds = revisedIndicators.map { it.indicatorId }.toSet()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .testTag("ocr_screen")
    ) {
        // If reviewing recognized data
        if (showScanReviewPanel) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Heading titles
                Text(
                    text = Loc.t("ocrIntroTitle", language),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimaryDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = Loc.t("ocrIntroDesc", language),
                    fontSize = 13.sp,
                    color = TextSecondaryDark,
                    lineHeight = 18.sp
                )

                // Selection toggle triggers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = Loc.t("uncheckAll", language),
                        color = SoftPinkDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { selectedIds = emptySet() }
                            .padding(8.dp)
                    )
                }

                // Extracted listings table
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(revisedIndicators) { item ->
                        val catalogItem = IndicatorCatalog.getById(item.indicatorId)
                        val isChecked = selectedIds.contains(item.indicatorId)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .border(
                                    1.dp,
                                    if (isChecked) SoftPinkPrimary else SoftPinkLight.copy(alpha = 0.2f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    selectedIds = if (isChecked) {
                                        selectedIds - item.indicatorId
                                    } else {
                                        selectedIds + item.indicatorId
                                    }
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Checkbox circle
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        if (isChecked) SoftPinkPrimary else Color.Transparent,
                                        CircleShape
                                    )
                                    .border(2.dp, SoftPinkPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isChecked) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = catalogItem?.getName(language) ?: item.indicatorId,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                                Text(
                                    text = item.indicatorId,
                                    fontSize = 11.sp,
                                    color = TextSecondaryDark
                                )
                            }

                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = item.value.toString(),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SoftPinkDark
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = catalogItem?.unit ?: item.unit,
                                    fontSize = 11.sp,
                                    color = TextSecondaryDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Action controls buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancelReview,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(Loc.t("cancel", language), fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onCommitResults(selectedIds) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftPinkPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("commit_ocr_button")
                    ) {
                        Text(Loc.t("extractedSuccess", language), fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(80.dp)) // Nav spacers
            }
        } else {
            // Camera design viewer
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header details
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = Loc.t("tabScanner", language).uppercase(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SoftPinkDark,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (language == "ru") "ИИ Анализ Картинок" else "AI Document Scan",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryDark
                    )
                }

                // Virtual Camera screen layout frame matching Apple style
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 20.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color.White)
                        .border(1.dp, SoftPinkLight.copy(alpha = 0.5f), RoundedCornerShape(32.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "📸",
                            fontSize = 64.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = Loc.t("scanPromptTip", language),
                            fontSize = 13.sp,
                            color = TextSecondaryDark,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                            modifier = Modifier.widthIn(max = 240.dp)
                        )
                    }
                }

                // Interaction controls block (Gallery, Snap physical, and Simulator helper)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Select gallery image Button
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White)
                                .border(1.dp, SoftPinkLight, RoundedCornerShape(18.dp))
                                .clickable { imagePickerLauncher.launch("image/*") }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.PhotoLibrary,
                                    contentDescription = "",
                                    tint = SoftPinkPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = Loc.t("selectImage", language),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                            }
                        }

                        // Take photo button trigger (since emulator lacks physical bounds, we mock take/run photo scan)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White)
                                .border(1.dp, SoftPinkLight, RoundedCornerShape(18.dp))
                                .clickable { onRunScan(null) }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Camera,
                                    contentDescription = "",
                                    tint = SoftPinkPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    Loc.t("takePhoto", language),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryDark
                                )
                            }
                        }
                    }

                    // Direct Demo simulation scan
                    Button(
                        onClick = onSimulatePreset,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SoftPinkPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("simulate_preset_scan_btn")
                    ) {
                        Text(Loc.t("sampleScan", language), fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(70.dp)) // Bottom tabs offset
            }
        }

        // Overlay glassmorphism Spinner loader while parser executes
        AnimatedVisibility(
            visible = ocrScanning,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .clickable(enabled = false) {}, // absorb touch events
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(32.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = SoftPinkPrimary,
                            strokeWidth = 4.dp,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = Loc.t("analyzing", language),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryDark,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (language == "ru") "Gemini извлекает биомаркеры..." else "Gemini sorting parameters...",
                            fontSize = 11.sp,
                            color = TextSecondaryDark,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
