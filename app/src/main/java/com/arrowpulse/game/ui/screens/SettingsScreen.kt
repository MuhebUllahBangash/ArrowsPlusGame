package com.arrowpulse.game.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.arrowpulse.game.model.AppLanguage
import com.arrowpulse.game.model.PRIVACY_POLICY_URL
import com.arrowpulse.game.model.SUPPORT_EMAIL
import com.arrowpulse.game.model.TERMS_CONDITIONS_URL
import com.arrowpulse.game.model.UiStrings
import com.arrowpulse.game.ui.components.*
import com.arrowpulse.game.ui.theme.AppColors

@Composable
fun SettingsScreen(
    strings: UiStrings,
    currentLanguage: AppLanguage,
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onClickSound: () -> Unit
) {
    val context = LocalContext.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgLight)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(strings.settingsTitle, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
            Text("Audio, language & app support", fontSize = 13.sp, color = AppColors.TextSecondary)
        }

        // Audio & Vibration Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
            border = BorderStroke(1.dp, AppColors.BorderSoft),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0xFFEEF2FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            IconSoundSpeaker(enabled = soundEnabled, color = AppColors.IndigoAccent, size = 19.dp)
                        }
                        Text(strings.soundLabel, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                    }
                    Switch(checked = soundEnabled, onCheckedChange = onToggleSound)
                }
                HorizontalDivider(color = AppColors.BgCardSoft, modifier = Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0xFFECFDF5)),
                            contentAlignment = Alignment.Center
                        ) {
                            IconHeartCustom(filled = true, activeColor = AppColors.EmeraldSuccess, emptyColor = AppColors.EmeraldSuccess, size = 18.dp)
                        }
                        Text(strings.vibrationLabel, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                    }
                    Switch(checked = vibrationEnabled, onCheckedChange = onToggleVibration)
                }
            }
        }

        // Core Settings List (Clean Handcrafted Light Rows)
        SettingsRowCard(
            title = strings.languageLabel,
            subtitle = currentLanguage.displayName,
            badgeBg = Color(0xFFE0F2FE),
            onClick = { onClickSound(); showLanguageDialog = true }
        ) {
            IconGlobeCustom(color = AppColors.SkyAccent, size = 21.dp)
        }

        SettingsRowCard(
            title = strings.rateUsLabel,
            subtitle = "Love ArrowPulse? Leave 5 stars!",
            badgeBg = Color(0xFFFEF3C7),
            onClick = { onClickSound(); showRateDialog = true }
        ) {
            IconStarCustom(filled = true, color = AppColors.AmberHint, size = 21.dp)
        }

        SettingsRowCard(
            title = strings.privacyLabel,
            subtitle = "Offline safe • No data collected",
            badgeBg = Color(0xFFECFDF5),
            onClick = {
                onClickSound()
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL))) }
                    .onFailure { showPrivacyDialog = true }
            }
        ) {
            IconShieldCustom(color = AppColors.EmeraldSuccess, size = 21.dp)
        }

        SettingsRowCard(
            title = strings.termsLabel,
            subtitle = "Usage & license agreement",
            badgeBg = Color(0xFFEEF2FF),
            onClick = {
                onClickSound()
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(TERMS_CONDITIONS_URL))) }
                    .onFailure { showTermsDialog = true }
            }
        ) {
            IconDocTermsCustom(color = AppColors.IndigoAccent, size = 21.dp)
        }

        SettingsRowCard(
            title = strings.shareLabel,
            subtitle = "Invite friends to play",
            badgeBg = Color(0xFFF3E8FF),
            onClick = {
                onClickSound()
                val pkg = context.packageName
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Play ArrowPulse Puzzle!")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "I'm loving ArrowPulse! Untangle 400 snake-arrow puzzles from Bronze to Apex Legend:\nhttps://play.google.com/store/apps/details?id=$pkg"
                    )
                }
                context.startActivity(Intent.createChooser(shareIntent, "Invite Friends via"))
            }
        ) {
            IconShareCustom(color = AppColors.VioletAccent, size = 20.dp)
        }

        SettingsRowCard(
            title = strings.feedbackLabel,
            subtitle = "Report bugs or share ideas",
            badgeBg = Color(0xFFFFE4E6),
            onClick = { onClickSound(); showFeedbackDialog = true }
        ) {
            IconFeedbackCustom(color = AppColors.CoralError, size = 20.dp)
        }

        Spacer(Modifier.height(10.dp))
    }

    // ==================== 1. LANGUAGE PICKER DIALOG (7 LANGUAGES) ====================
    if (showLanguageDialog) {
        Dialog(onDismissRequest = { showLanguageDialog = false }) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
                border = BorderStroke(1.dp, AppColors.BorderSoft)
            ) {
                Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.languageLabel, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                    AppLanguage.entries.forEach { lang ->
                        val selected = lang == currentLanguage
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) AppColors.IndigoAccent.copy(alpha = 0.10f) else AppColors.BgCardSoft,
                            border = BorderStroke(1.2.dp, if (selected) AppColors.IndigoAccent else Color.Transparent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onClickSound()
                                    onSelectLanguage(lang)
                                    showLanguageDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = if (selected) AppColors.IndigoAccent else Color.White) {
                                        Text(
                                            lang.tag,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) Color.White else AppColors.TextSecondary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(lang.displayName, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextPrimary)
                                }
                                if (selected) {
                                    IconCheckCircle(Color(0xFFECFDF5), AppColors.EmeraldSuccess, Color(0xFF059669), 22.dp)
                                }
                            }
                        }
                    }
                    TextButton(onClick = { showLanguageDialog = false }, modifier = Modifier.align(Alignment.End)) {
                        Text("Close", color = AppColors.TextSecondary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // ==================== 2. RATE US INTERACTIVE STARS DIALOG ====================
    if (showRateDialog) {
        var selectedStars by remember { mutableIntStateOf(5) }
        val reactionText = when (selectedStars) {
            1 -> "We'll work harder!"
            2 -> "Thanks for the feedback"
            3 -> "Good! Tell us how to improve"
            4 -> "Awesome! Glad you enjoy it"
            else -> "Love it! Thank you so much!"
        }
        Dialog(onDismissRequest = { showRateDialog = false }) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
                border = BorderStroke(1.dp, AppColors.BorderSoft)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Rate ArrowPulse", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                    Text("Tap the stars to share how much you enjoy the puzzles!", fontSize = 13.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                        for (s in 1..5) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        onClickSound()
                                        selectedStars = s
                                    }
                                    .padding(4.dp)
                            ) {
                                IconStarCustom(
                                    filled = s <= selectedStars,
                                    color = if (s <= selectedStars) AppColors.AmberHint else Color(0xFFCBD5E1),
                                    size = 36.dp
                                )
                            }
                        }
                    }

                    Text(reactionText, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.IndigoAccent)

                    Button(
                        onClick = {
                            onClickSound()
                            showRateDialog = false
                            if (selectedStars >= 4) {
                                // Automatically uses your live Play Store package URL once published!
                                val pkg = context.packageName
                                val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
                                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg"))
                                runCatching { context.startActivity(marketIntent) }
                                    .onFailure {
                                        runCatching { context.startActivity(webIntent) }
                                            .onFailure { Toast.makeText(context, "Thank you for rating $selectedStars stars!", Toast.LENGTH_SHORT).show() }
                                    }
                            } else {
                                showFeedbackDialog = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.IndigoAccent)
                    ) {
                        Text(if (selectedStars >= 4) "Rate on Play Store" else "Send Feedback", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    TextButton(onClick = { showRateDialog = false }) {
                        Text("Later", color = AppColors.TextSecondary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    // ==================== 3. PRIVACY POLICY IN-APP DIALOG ====================
    if (showPrivacyDialog) {
        Dialog(onDismissRequest = { showPrivacyDialog = false }) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
                border = BorderStroke(1.dp, AppColors.BorderSoft),
                modifier = Modifier.fillMaxHeight(0.78f)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text("Privacy Policy", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                    Text("Effective Date: December 8, 2026", fontSize = 12.sp, color = AppColors.TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "ArrowPulse is a 100% offline puzzle game developed by ArrowPulse Studio. We do NOT collect, store, sell, or share any personal or sensitive user data.",
                            fontSize = 13.sp, color = AppColors.TextPrimary, fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "1. Information We Collect:\nNo account registration, name, email, phone number, camera, or location access is required. All game progress (unlocked levels, coins, hints, resets, sound & language settings) stays strictly locally on your device.",
                            fontSize = 13.sp, color = AppColors.TextSecondary
                        )
                        Text(
                            "2. Third-Party Services & Ads:\nArrowPulse operates offline and does not integrate third-party tracking SDKs or behavioral advertising networks.",
                            fontSize = 13.sp, color = AppColors.TextSecondary
                        )
                        Text(
                            "3. Children's Privacy & Data Deletion:\nSafe for all ages. You can delete all local data anytime by clearing app storage or uninstalling ArrowPulse.",
                            fontSize = 13.sp, color = AppColors.TextSecondary
                        )
                        Text(
                            "4. Contact:\nEmail: $SUPPORT_EMAIL",
                            fontSize = 13.sp, color = AppColors.IndigoAccent, fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { showPrivacyDialog = false },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.IndigoAccent)
                    ) {
                        Text("Got It", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }

    // ==================== 4. TERMS & CONDITIONS IN-APP DIALOG ====================
    if (showTermsDialog) {
        Dialog(onDismissRequest = { showTermsDialog = false }) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
                border = BorderStroke(1.dp, AppColors.BorderSoft),
                modifier = Modifier.fillMaxHeight(0.74f)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text("Terms & Conditions", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                    Text("Effective Date: December 8, 2026", fontSize = 12.sp, color = AppColors.TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "By downloading or playing ArrowPulse, you agree to these Terms & Conditions.",
                            fontSize = 13.sp, color = AppColors.TextPrimary, fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "1. License:\nArrowPulse Studio grants you a personal, non-exclusive, non-transferable license to enjoy ArrowPulse on your Android device for personal entertainment.",
                            fontSize = 13.sp, color = AppColors.TextSecondary
                        )
                        Text(
                            "2. Virtual Gameplay Items:\nCoins, hints, resets, and rank tiers are virtual gameplay elements stored locally on your device and hold no real-world monetary value.",
                            fontSize = 13.sp, color = AppColors.TextSecondary
                        )
                        Text(
                            "3. Intellectual Property:\nAll game mechanics, custom art, mascots, icons, and audio belong to ArrowPulse Studio.",
                            fontSize = 13.sp, color = AppColors.TextSecondary
                        )
                        Text(
                            "4. Contact:\nEmail: $SUPPORT_EMAIL",
                            fontSize = 13.sp, color = AppColors.IndigoAccent, fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { showTermsDialog = false },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.IndigoAccent)
                    ) {
                        Text("Close", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }

    // ==================== 5. FEEDBACK DIALOG (EMAIL COMPOSER) ====================
    if (showFeedbackDialog) {
        var selectedTopic by remember { mutableStateOf("Suggestion") }
        var messageText by remember { mutableStateOf("") }
        val topics = listOf("Suggestion", "Bug Report", "Levels", "Other")

        Dialog(onDismissRequest = { showFeedbackDialog = false }) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
                border = BorderStroke(1.dp, AppColors.BorderSoft)
            ) {
                Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Send Feedback", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                    Text("Your feedback helps make ArrowPulse even better!", fontSize = 13.sp, color = AppColors.TextSecondary)

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        topics.forEach { topic ->
                            val active = topic == selectedTopic
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = if (active) AppColors.IndigoAccent else AppColors.BgCardSoft,
                                modifier = Modifier.clickable {
                                    onClickSound()
                                    selectedTopic = topic
                                }
                            ) {
                                Text(
                                    topic,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else AppColors.TextSecondary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        label = { Text("Write your message...") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onClickSound()
                            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:")
                                putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                                putExtra(Intent.EXTRA_SUBJECT, "ArrowPulse Feedback - $selectedTopic")
                                putExtra(Intent.EXTRA_TEXT, messageText.ifBlank { "Hi ArrowPulse team," })
                            }
                            runCatching { context.startActivity(emailIntent) }
                                .onFailure { Toast.makeText(context, "Email: $SUPPORT_EMAIL", Toast.LENGTH_LONG).show() }
                            showFeedbackDialog = false
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.IndigoAccent)
                    ) {
                        Text("Send Feedback", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    TextButton(onClick = { showFeedbackDialog = false }, modifier = Modifier.align(Alignment.End)) {
                        Text("Cancel", color = AppColors.TextSecondary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRowCard(
    title: String,
    subtitle: String,
    badgeBg: Color,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
        border = BorderStroke(1.dp, AppColors.BorderSoft),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    icon()
                }
                Column {
                    Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                    Text(subtitle, fontSize = 12.sp, color = AppColors.TextSecondary)
                }
            }
            IconChevronRight(color = AppColors.TextSecondary, size = 18.dp)
        }
    }
}