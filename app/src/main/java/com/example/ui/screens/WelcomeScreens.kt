package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    language: String,
    onFinish: () -> Unit
) {
    var activeSlide by remember { mutableStateOf(0) }
    val slideCount = 4

    val titles = listOf(
        Loc.t("slide1_title", language),
        Loc.t("slide2_title", language),
        Loc.t("slide3_title", language),
        Loc.t("slide4_title", language)
    )

    val descs = listOf(
        Loc.t("slide1_desc", language),
        Loc.t("slide2_desc", language),
        Loc.t("slide3_desc", language),
        Loc.t("slide4_desc", language)
    )

    // Korean cute emojis matching each onboarding slide
    val emojis = listOf("🏥", "📸", "📈", "🔒")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BackgroundLight, SoftPinkLight.copy(alpha = 0.5f))
                )
            )
            .testTag("onboarding_screen")
    ) {
        // Upper Skip button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = Loc.t("skip", language),
                color = SoftPinkDark,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onFinish() }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("onboarding_skip")
            )
        }

        // Active central card slide
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Cute animated emoji sphere
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .background(Color.White, CircleShape)
                    .padding(4.dp)
                    .background(SoftPinkLight.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = emojis[activeSlide],
                    fontSize = 62.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Text titles & descriptors
            Text(
                text = titles[activeSlide],
                color = TextPrimaryDark,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = descs[activeSlide],
                color = TextSecondaryDark,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Dot index trackers
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until slideCount) {
                    val isSelected = i == activeSlide
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (isSelected) 10.dp else 7.dp)
                            .background(
                                color = if (isSelected) SoftPinkPrimary else SoftPinkLight,
                                shape = CircleShape
                            )
                    )
                }
            }
        }

        // Bottom Navigation keys
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 40.dp, start = 32.dp, end = 32.dp)
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back button
            if (activeSlide > 0) {
                IconButton(
                    onClick = { activeSlide-- },
                    modifier = Modifier
                        .size(50.dp)
                        .background(Color.White, RoundedCornerShape(16.dp))
                ) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Back", tint = SoftPinkDark)
                }
            } else {
                Spacer(modifier = Modifier.width(50.dp))
            }

            // Next / Save button
            Button(
                onClick = {
                    if (activeSlide < slideCount - 1) {
                        activeSlide++
                    } else {
                        onFinish()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftPinkPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                modifier = Modifier
                    .testTag("onboarding_next")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (activeSlide == slideCount - 1) Loc.t("getStarted", language) else Loc.t("next", language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (activeSlide == slideCount - 1) Icons.Default.Done else Icons.Default.ChevronRight,
                        contentDescription = "Forward"
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    language: String,
    onLanguageChanged: (String) -> Unit,
    onSave: (firstName: String, lastName: String, gender: String, age: String, bloodType: String, chronicDiseases: String) -> Unit
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("female") }
    var age by remember { mutableStateOf("") }
    var bloodType by remember { mutableStateOf("") }
    var chronicDiseases by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val genders = listOf("female", "male", "other")
    val bloodTypes = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("registration_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Instagram-style clean/laconic language buttons on the side (top right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val langs = listOf(
                        "en" to "EN",
                        "ru" to "RU"
                    )
                    langs.forEach { (code, label) ->
                        val isSelected = code == language
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            width = 1.5.dp,
                                            brush = Brush.linearGradient(
                                                colors = listOf(SoftPinkPrimary, SoftPinkDark)
                                            ),
                                            shape = CircleShape
                                        )
                                    } else {
                                        Modifier.border(
                                            width = 1.dp,
                                            color = Color.LightGray.copy(alpha = 0.4f),
                                            shape = CircleShape
                                        )
                                    }
                                )
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) SoftPinkLight.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { onLanguageChanged(code) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) SoftPinkPrimary else TextSecondaryDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Welcome details heading
            Text(
                text = Loc.t("regTitle", language),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimaryDark,
                lineHeight = 34.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = Loc.t("regDesc", language),
                fontSize = 14.sp,
                color = TextSecondaryDark,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Form container built inside Apple card layout styling
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // First name
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it; validationError = null },
                    label = { Text(Loc.t("firstName", language)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoftPinkPrimary,
                        unfocusedBorderColor = SoftPinkLight,
                        focusedLabelColor = SoftPinkDark
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("reg_first_name")
                )

                // Last Name
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it; validationError = null },
                    label = { Text(Loc.t("lastName", language)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoftPinkPrimary,
                        unfocusedBorderColor = SoftPinkLight,
                        focusedLabelColor = SoftPinkDark
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("reg_last_name")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Age
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it; validationError = null },
                        label = { Text(Loc.t("age", language)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SoftPinkPrimary,
                            unfocusedBorderColor = SoftPinkLight,
                            focusedLabelColor = SoftPinkDark
                        ),
                        modifier = Modifier.weight(1f).testTag("reg_age")
                    )

                    // Blood Type custom spinner
                    var bloodExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = bloodType.ifBlank { Loc.t("notSpecified", language) },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(Loc.t("bloodType", language)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SoftPinkPrimary,
                                unfocusedBorderColor = SoftPinkLight
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { bloodExpanded = true }
                                .testTag("reg_blood_type")
                        )
                        DropdownMenu(
                            expanded = bloodExpanded,
                            onDismissRequest = { bloodExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(Loc.t("notSpecified", language)) },
                                onClick = {
                                    bloodType = ""
                                    bloodExpanded = false
                                }
                            )
                            bloodTypes.forEach { bt ->
                                DropdownMenuItem(
                                    text = { Text(bt) },
                                    onClick = {
                                        bloodType = bt
                                        bloodExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Gender selector
                Text(
                    text = Loc.t("gender", language),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryDark,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    genders.forEach { currentGender ->
                        val isSelected = currentGender == gender
                        val genderLabel = when (currentGender) {
                            "male" -> Loc.t("genderMale", language)
                            "female" -> Loc.t("genderFemale", language)
                            else -> Loc.t("genderOther", language)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) SoftPinkPrimary else SoftPinkLight.copy(alpha = 0.2f)
                                )
                                .clickable { gender = currentGender }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = genderLabel,
                                color = if (isSelected) Color.White else TextPrimaryDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Chronic diseases list
                OutlinedTextField(
                    value = chronicDiseases,
                    onValueChange = { chronicDiseases = it },
                    label = { Text(Loc.t("chronicDiseases", language)) },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SoftPinkPrimary,
                        unfocusedBorderColor = SoftPinkLight,
                        focusedLabelColor = SoftPinkDark
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("reg_chronic_diseases")
                )
            }

            // Validation warning line
            validationError?.let { err ->
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = err,
                    color = HighlightRed,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Profile registration submission
            Button(
                onClick = {
                    if (firstName.isBlank() || lastName.isBlank() || age.isBlank()) {
                        validationError = Loc.t("allFieldsRequired", language)
                    } else {
                        onSave(firstName, lastName, gender, age, bloodType, chronicDiseases)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftPinkPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("submit_registration_button")
            ) {
                Text(
                    text = Loc.t("save", language),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
