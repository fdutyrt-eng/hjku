package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: UserEntity,
    measurements: List<MeasurementEntity>,
    onUpdateProfile: (firstName: String, lastName: String, gender: String, age: String, bloodType: String, chronicDiseases: String) -> Unit,
    onChangeLanguage: (String) -> Unit,
    onChangeTheme: (String) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleBiometrics: (Boolean) -> Unit,
    onToggleUnits: (String) -> Unit,
    onClearAllData: () -> Unit
) {
    val lang = user.language
    val context = LocalContext.current

    // State controlling Profile Edit Dialog
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var editFirstName by remember { mutableStateOf(user.firstName) }
    var editLastName by remember { mutableStateOf(user.lastName) }
    var editGender by remember { mutableStateOf(user.gender) }
    var editAge by remember { mutableStateOf(user.birthDate) }
    var editBloodType by remember { mutableStateOf(user.bloodType) }
    var editChronicDiseases by remember { mutableStateOf(user.chronicDiseases) }

    // Synchronize editing variables upon opening dialog
    LaunchedEffect(showEditProfileDialog) {
        if (showEditProfileDialog) {
            editFirstName = user.firstName
            editLastName = user.lastName
            editGender = user.gender
            editAge = user.birthDate
            editBloodType = user.bloodType
            editChronicDiseases = user.chronicDiseases
        }
    }

    // Database reset warning dialog controls
    var showResetDialog by remember { mutableStateOf(false) }
    var showSupportSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .testTag("profile_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Large user badge card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar representation with pink circle glow background
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(SoftPinkLight.copy(alpha = 0.4f), CircleShape)
                        .padding(4.dp)
                        .background(SoftPinkPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val initials = if (user.firstName.isNotEmpty()) user.firstName.take(2).uppercase() else "MJ"
                    Text(
                        text = initials,
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "${user.firstName} ${user.lastName}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark
                )

                Text(
                    text = "${Loc.t("age", lang)}: ${user.birthDate} • ${Loc.t("bloodType", lang)}: ${user.bloodType.ifBlank { Loc.t("notSpecified", lang) }}",
                    fontSize = 13.sp,
                    color = TextSecondaryDark,
                    modifier = Modifier.padding(top = 2.dp)
                )

                if (user.chronicDiseases.isNotEmpty()) {
                    Text(
                        text = user.chronicDiseases,
                        fontSize = 12.sp,
                        color = HighlightRed,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp, start = 12.dp, end = 12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Interactive edit profile icon button
                OutlinedButton(
                    onClick = { showEditProfileDialog = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SoftPinkPrimary),
                    modifier = Modifier.testTag("edit_profile_btn")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = Loc.t("editProfile", lang), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Section: Settings Title
        Text(
            text = Loc.t("appSettings", lang).uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SoftPinkDark,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(top = 8.dp)
        )

        // Settings options container
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(24.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Option 1: Language Switcher Panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Language, contentDescription = "", tint = SoftPinkDark)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(Loc.t("language", lang), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryDark)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // English Pill button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (lang == "en") SoftPinkPrimary else BackgroundLight)
                            .clickable { onChangeLanguage("en") }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "EN",
                            color = if (lang == "en") Color.White else TextPrimaryDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Russian Pill button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (lang == "ru") SoftPinkPrimary else BackgroundLight)
                            .clickable { onChangeLanguage("ru") }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "RU",
                            color = if (lang == "ru") Color.White else TextPrimaryDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Divider(color = BackgroundLight)

            // Option 2: Visual Theme toggles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Palette, contentDescription = "", tint = SoftPinkDark)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(Loc.t("theme", lang), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryDark)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Light Theme Button
                    val isLight = user.theme == "light"
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isLight) SoftPinkPrimary else BackgroundLight)
                            .clickable { onChangeTheme("light") }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (lang == "ru") "СВЕТЛЫЙ" else "LIGHT",
                            color = if (isLight) Color.White else TextPrimaryDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Dark Theme Button
                    val isDark = user.theme == "dark"
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isDark) SoftPinkPrimary else BackgroundLight)
                            .clickable { onChangeTheme("dark") }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (lang == "ru") "ТЕМНЫЙ" else "DARK",
                            color = if (isDark) Color.White else TextPrimaryDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Divider(color = BackgroundLight)

            // Option 3: Notifications Enable/Disable Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = "", tint = SoftPinkDark)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(Loc.t("notifications", lang), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryDark)
                }

                Switch(
                    checked = user.notificationsEnabled,
                    onCheckedChange = onToggleNotifications,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = SoftPinkPrimary,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color.LightGray.copy(alpha = 0.5f)
                    )
                )
            }

            Divider(color = BackgroundLight)

            // Option 4: Biometrics Face ID Face Unlock Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Fingerprint, contentDescription = "", tint = SoftPinkDark)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(Loc.t("biometrics", lang), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryDark)
                }

                Switch(
                    checked = user.biometricsEnabled,
                    onCheckedChange = {
                        onToggleBiometrics(it)
                        val message = if (it) {
                            if (lang == "ru") "Вход по Face ID включен!" else "Biometric lock enabled!"
                        } else {
                            if (lang == "ru") "Вход по Face ID отключен!" else "Biometric lock disabled!"
                        }
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = SoftPinkPrimary,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color.LightGray.copy(alpha = 0.5f)
                    )
                )
            }
        }

        // Section: Medical PDF Report Data Generation
        Text(
            text = Loc.t("dataManagement", lang).uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SoftPinkDark,
            letterSpacing = 1.5.sp
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(24.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // PDF Export line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (measurements.isEmpty()) {
                            val msg = if (lang == "ru") "Нет данных для генерации!" else "No health logs found yet!"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        } else {
                            generateHealthReportPdf(context, user, measurements, lang)
                        }
                    }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "", tint = SoftPinkPrimary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(Loc.t("exportPdf", lang), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryDark)
                }
                Icon(Icons.Default.ChevronRight, contentDescription = "", tint = Color.LightGray)
            }
        }

        // Section: Danger Zone (Clear Data Reset)
        Text(
            text = Loc.t("dangerZone", lang).uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = HighlightRed,
            letterSpacing = 1.5.sp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .clickable { showResetDialog = true }
                .padding(16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DeleteForever, contentDescription = "", tint = HighlightRed)
                Spacer(modifier = Modifier.width(12.dp))
                Text(Loc.t("clearData", lang), color = HighlightRed, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Section: About details
        Text(
            text = Loc.t("about", lang).uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SoftPinkDark,
            letterSpacing = 1.5.sp
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = Loc.t("aboutDesc", lang),
                    fontSize = 13.sp,
                    color = TextSecondaryDark,
                    lineHeight = 18.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = BackgroundLight)
                Spacer(modifier = Modifier.height(14.dp))
                
                Text(
                    text = Loc.t("developerContact", lang).uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = SoftPinkDark,
                    letterSpacing = 1.sp
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .clickable { showSupportSheet = true }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email Support",
                        tint = SoftPinkPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (lang == "ru") "Показать контактную почту" else "Show Contact Email",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = Loc.t("privacyNotice", lang),
                    fontSize = 11.sp,
                    color = TextSecondaryDark,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(100.dp)) // Bottom Nav bar dynamic spacing
    }

    // Modal 1: Complete Offline Profile Editor Dialogue overlay
    if (showEditProfileDialog) {
        val genders = listOf("female", "male", "other")
        val bloodTypes = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text(Loc.t("editProfile", lang), fontWeight = FontWeight.Bold, color = TextPrimaryDark) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = editFirstName,
                        onValueChange = { editFirstName = it },
                        label = { Text(Loc.t("firstName", lang)) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SoftPinkPrimary)
                    )

                    OutlinedTextField(
                        value = editLastName,
                        onValueChange = { editLastName = it },
                        label = { Text(Loc.t("lastName", lang)) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SoftPinkPrimary)
                    )

                    OutlinedTextField(
                        value = editAge,
                        onValueChange = { editAge = it },
                        label = { Text(Loc.t("age", lang)) },
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SoftPinkPrimary)
                    )

                    // Gender toggle buttons in dialog modal
                    Text(Loc.t("gender", lang), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimaryDark)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        genders.forEach { currentGender ->
                            val isSelected = currentGender == editGender
                            val label = when (currentGender) {
                                "male" -> Loc.t("genderMale", lang)
                                "female" -> Loc.t("genderFemale", lang)
                                else -> Loc.t("genderOther", lang)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) SoftPinkPrimary else BackgroundLight)
                                    .clickable { editGender = currentGender }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.White else TextPrimaryDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Blood type dropdown/grid
                    var dBloodExpanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedTextField(
                            value = editBloodType.ifBlank { Loc.t("notSpecified", lang) },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(Loc.t("bloodType", lang)) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SoftPinkPrimary),
                            modifier = Modifier.clickable { dBloodExpanded = true }
                        )
                        DropdownMenu(
                            expanded = dBloodExpanded,
                            onDismissRequest = { dBloodExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(Loc.t("notSpecified", lang)) },
                                onClick = {
                                    editBloodType = ""
                                    dBloodExpanded = false
                                }
                            )
                            bloodTypes.forEach { bt ->
                                DropdownMenuItem(
                                    text = { Text(bt) },
                                    onClick = {
                                        editBloodType = bt
                                        dBloodExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editChronicDiseases,
                        onValueChange = { editChronicDiseases = it },
                        label = { Text(Loc.t("chronicDiseases", lang)) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = SoftPinkPrimary)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text(Loc.t("cancel", lang), color = TextSecondaryDark)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(
                            editFirstName,
                            editLastName,
                            editGender,
                            editAge,
                            editBloodType,
                            editChronicDiseases
                        )
                        showEditProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SoftPinkPrimary)
                ) {
                    Text(Loc.t("add", lang), color = Color.White)
                }
            }
        )
    }

    // Modal 2: Warning dialog when clearing database
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text(Loc.t("sureToLogout", lang), fontWeight = FontWeight.Bold, color = TextPrimaryDark) },
            text = { Text(if (lang == "ru") "Это приведет к очистке истории измерений и обнулению личного профиля." else "This will clear all physiological histories and reset the profile back to initialization panels.", color = TextSecondaryDark, fontSize = 14.sp) },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(Loc.t("cancel", lang), color = TextSecondaryDark)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllData()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = HighlightRed)
                ) {
                    Text(Loc.t("clearData", lang), color = Color.White)
                }
            }
        )
    }

    if (showSupportSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSupportSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = "",
                    tint = SoftPinkPrimary,
                    modifier = Modifier.size(48.dp)
                )

                Text(
                    text = if (lang == "ru") "Контактная поддержка" else "Developer Support",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = if (lang == "ru") 
                        "Здравствуйте. В случае возникновения технических проблем или сбоев в работе приложения, вы можете обратиться к администрации приложения." 
                        else "Hello. In case of technical issues or app failures, you can contact the app administration:",
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val devEmail = "kvladlena18@gmail.com"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            try {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                val clip = android.content.ClipData.newPlainText("developer_email", devEmail)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(
                                    context,
                                    if (lang == "ru") "Почта скопирована в буфер обмена!" else "Email copied to clipboard!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                    colors = CardDefaults.cardColors(containerColor = SoftPinkLight.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftPinkLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy",
                            tint = SoftPinkDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = devEmail,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = SoftPinkDark
                        )
                    }
                }

                Button(
                    onClick = {
                        try {
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = android.net.Uri.parse("mailto:$devEmail")
                                putExtra(Intent.EXTRA_SUBJECT, "HealthVault App Support")
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                if (lang == "ru") "Почтовое приложение не установлено" else "No email application installed",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SoftPinkPrimary)
                ) {
                    Text(
                        text = if (lang == "ru") "Написать письмо" else "Send Direct Email",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

// 100% Native, secure Offline PDF Document rendering engine!
private fun generateHealthReportPdf(
    context: Context,
    user: UserEntity,
    measurements: List<MeasurementEntity>,
    lang: String
) {
    try {
        val pdfDocument = PdfDocument()
        
        // Define standard standard page dimensions A4 size (595 x 842 points)
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        // Standard styling paints
        val titlePaint = Paint().apply {
            color = AndroidColor.parseColor("#3B2F38") // Deep cocoa
            textSize = 24f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val subTitlePaint = Paint().apply {
            color = AndroidColor.parseColor("#7D6C77") // Muted cocoa
            textSize = 10f
            letterSpacing = 0.15f
            isAntiAlias = true
        }

        val textPaint = Paint().apply {
            color = AndroidColor.parseColor("#3B2F38")
            textSize = 11f
            isAntiAlias = true
        }

        val greyLabelPaint = Paint().apply {
            color = AndroidColor.LTGRAY
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }

        val greenPaint = Paint().apply {
            color = AndroidColor.parseColor("#4ECA96")
            textSize = 11f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val redPaint = Paint().apply {
            color = AndroidColor.parseColor("#FF6B6B")
            textSize = 11f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val isRu = lang == "ru"
        // 1. Render Document Header Title Box on Canvas
        canvas.drawText(if (isRu) "МЕДИЦИНСКИЙ ОТЧЕТ HEALTHVAULT" else "HEALTHVAULT MEDICAL REPORT", 40f, 60f, titlePaint)
        canvas.drawText(
            if (isRu) "СФОРМИРОВАНО АВТОМАТИЧЕСКИ ЛОКАЛЬНЫМ КЛИЕНТОМ" else "COMPILED AUTOMATICALLY BY SECURE LOCAL ENGINE", 
            40f, 75f, subTitlePaint
        )
        
        canvas.drawLine(40f, 90f, 555f, 90f, greyLabelPaint)

        // 2. Render Patient Information Card Elements
        var currentY = 120f
        canvas.drawText(if (isRu) "ПРОФИЛЬ ПАЦИЕНТА:" else "PATIENT DOSSIER:", 40f, currentY, Paint(textPaint).apply { isFakeBoldText = true })
        currentY += 20f
        
        canvas.drawText(if (isRu) "ФИО: ${user.firstName} ${user.lastName}" else "Full Name: ${user.firstName} ${user.lastName}", 40f, currentY, textPaint)
        
        val genderLabel = when (user.gender.lowercase()) {
            "male" -> if (isRu) "МУЖСКОЙ" else "MALE"
            "female" -> if (isRu) "ЖЕНСКИЙ" else "FEMALE"
            else -> if (isRu) "ДРУГОЙ" else "OTHER"
        }
        canvas.drawText(if (isRu) "Пол: $genderLabel" else "Gender: $genderLabel", 320f, currentY, textPaint)
        currentY += 18f
        
        canvas.drawText(if (isRu) "Возраст / Дата: ${user.birthDate}" else "Age / Birth Date: ${user.birthDate}", 40f, currentY, textPaint)
        canvas.drawText(if (isRu) "Группа крови: ${user.bloodType.ifBlank { if (isRu) "Не указана" else "N/A" }}" else "Blood Classification: ${user.bloodType}", 320f, currentY, textPaint)
        currentY += 18f
        
        if (user.chronicDiseases.isNotEmpty()) {
            canvas.drawText(if (isRu) "Хронические заболевания: ${user.chronicDiseases}" else "Chronic Issues: ${user.chronicDiseases}", 40f, currentY, Paint(textPaint).apply { color = AndroidColor.parseColor("#FF6B6B") })
            currentY += 18f
        }

        canvas.drawLine(40f, currentY + 10f, 555f, currentY + 10f, greyLabelPaint)
        currentY += 35f

        // 3. Render Historical logs tables Header
        canvas.drawText(if (isRu) "ИСТОРИЯ ЗАФИКСИРОВАННЫХ ПОКАЗАТЕЛЕЙ:" else "RECORDED HEALTH BIOMARKERS HISTORY:", 40f, currentY, Paint(textPaint).apply { isFakeBoldText = true })
        currentY += 25f

        // Print table header row
        canvas.drawText(if (isRu) "ДАТА" else "DATE", 40f, currentY, Paint(textPaint).apply { isFakeBoldText = true; color = AndroidColor.GRAY })
        canvas.drawText(if (isRu) "НАИМЕНОВАНИЕ МАРКЕРА" else "BIOMARKER NAME", 160f, currentY, Paint(textPaint).apply { isFakeBoldText = true; color = AndroidColor.GRAY })
        canvas.drawText(if (isRu) "ЗНАЧЕНИЕ" else "MEASURED", 360f, currentY, Paint(textPaint).apply { isFakeBoldText = true; color = AndroidColor.GRAY })
        canvas.drawText(if (isRu) "СТАТУС" else "STATUS", 460f, currentY, Paint(textPaint).apply { isFakeBoldText = true; color = AndroidColor.GRAY })
        
        canvas.drawLine(40f, currentY + 6f, 555f, currentY + 6f, greyLabelPaint)
        currentY += 20f

        // Loop through logged measurements
        val listToPrint = measurements.take(24) // secure fitting on visual single-page report
        listToPrint.forEach { log ->
            if (currentY > 780f) return@forEach // break to prevent canvas overflow
            
            val catalogItem = IndicatorCatalog.getById(log.indicatorId)
            if (catalogItem != null) {
                val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(log.date))
                val stat = catalogItem.checkStatus(log.value, user.gender)
                val statusLabel = when (stat) {
                    IndicatorStatus.LOW -> if (lang == "ru") "НИЗКИЙ" else "BELOW RANGE"
                    IndicatorStatus.HIGH -> if (lang == "ru") "ВЫСОКИЙ" else "ABOVE RANGE"
                    IndicatorStatus.NORMAL -> if (lang == "ru") "НОРМА" else "HEALTHY"
                }
                val paintToUse = if (stat == IndicatorStatus.LOW || stat == IndicatorStatus.HIGH) redPaint else greenPaint

                canvas.drawText(dateStr, 40f, currentY, textPaint)
                canvas.drawText(catalogItem.getName(lang), 160f, currentY, textPaint)
                canvas.drawText("${log.value} ${catalogItem.unit}", 360f, currentY, Paint(textPaint).apply { isFakeBoldText = true })
                canvas.drawText(statusLabel, 460f, currentY, paintToUse)
                
                currentY += 16f
            }
        }

        // Draw Footer disclaimer lines
        val printedOnLabel = if (isRu) "Отчет распечатан:" else "Report printed on:"
        val footerDisclaimer = if (isRu) "Конфиденциальный медицинский документ. Хранить бережно." else "Confidential local medical dossier file. Keep safe."
        val printedTime = SimpleDateFormat("yyyy-MM-dd HH:mm", if (isRu) Locale("ru") else Locale.US).format(Date())
        canvas.drawText("$printedOnLabel $printedTime", 40f, 810f, subTitlePaint)
        canvas.drawText(footerDisclaimer, 330f, 810f, subTitlePaint)

        pdfDocument.finishPage(page)

        // Save PDF file in local cache directory
        val file = File(context.cacheDir, "health_vault_medical_dossier.pdf")
        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        
        pdfDocument.close()

        // Distribute PDF dossier file via standard Android share Intent
        val authority = "${context.packageName}.fileprovider"
        val contentUri = FileProvider.getUriForFile(context, authority, file)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_SUBJECT, "HealthVault Medical Dossier PDF")
            putExtra(Intent.EXTRA_STREAM, contentUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(shareIntent, "Share Medical Report"))
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Failed printing PDF dossier", Toast.LENGTH_SHORT).show()
    }
}
