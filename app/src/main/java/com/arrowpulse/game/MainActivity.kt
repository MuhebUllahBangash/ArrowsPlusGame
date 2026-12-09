package com.arrowpulse.game

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpulse.game.audio.SoundEngine
import com.arrowpulse.game.data.PrefsManager
import com.arrowpulse.game.model.*
import com.arrowpulse.game.ui.components.IconMapGrid
import com.arrowpulse.game.ui.components.IconRankCrown
import com.arrowpulse.game.ui.components.IconSettingsGear
import com.arrowpulse.game.ui.screens.GameplayScreen
import com.arrowpulse.game.ui.screens.LevelMapScreen
import com.arrowpulse.game.ui.screens.RanksScreen
import com.arrowpulse.game.ui.screens.SettingsScreen
import com.arrowpulse.game.ui.screens.WelcomeScreen
import com.arrowpulse.game.ui.theme.AppColors
import com.arrowpulse.game.ui.theme.ArrowPulseTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var soundEngine: SoundEngine

    private fun vibrate(ms: Long) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                @Suppress("DEPRECATION")
                val v = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                v?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                v?.vibrate(ms)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        val prefs = PrefsManager(this)
        soundEngine = SoundEngine(applicationContext)

        setContent {
            ArrowPulseTheme {
                var showSplash by remember { mutableStateOf(true) }
                var acceptedTerms by remember { mutableStateOf(prefs.acceptedTerms) }
                var selectedTab by remember { mutableStateOf(AppTab.MAP) }
                var maxUnlockedLevel by remember { mutableIntStateOf(prefs.maxUnlockedLevel) }
                var coins by remember { mutableIntStateOf(prefs.coins) }
                var hintsRemaining by remember { mutableIntStateOf(prefs.hintsRemaining) }
                var resetsRemaining by remember { mutableIntStateOf(prefs.resetsRemaining) }
                var soundEnabled by remember { mutableStateOf(prefs.soundEnabled) }
                var vibrationEnabled by remember { mutableStateOf(prefs.vibrationEnabled) }
                var currentLang by remember { mutableStateOf(AppLanguage.fromCode(prefs.appLanguageCode)) }

                val strings = stringsFor(currentLang)
                var activeGameLevel by remember { mutableStateOf<Int?>(null) }
                var showExitAppDialog by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    delay(1100)
                    showSplash = false
                }

                if (showSplash) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.logo),
                                contentDescription = "ArrowPulse",
                                modifier = Modifier.size(150.dp).clip(RoundedCornerShape(32.dp))
                            )
                            Text("ArrowPulse", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                        }
                    }
                } else if (!acceptedTerms) {
                    WelcomeScreen(
                        onAccept = {
                            if (soundEnabled) soundEngine.playClick()
                            prefs.acceptedTerms = true
                            acceptedTerms = true
                        }
                    )
                } else if (activeGameLevel != null) {
                    GameplayScreen(
                        levelNumber = activeGameLevel!!,
                        coins = coins,
                        hintsRemaining = hintsRemaining,
                        resetsRemaining = resetsRemaining,
                        soundEnabled = soundEnabled,
                        onToggleSound = {
                            soundEnabled = !soundEnabled
                            prefs.soundEnabled = soundEnabled
                            if (soundEnabled) soundEngine.playClick()
                        },
                        onConsumeHint = {
                            if (hintsRemaining > 0) {
                                hintsRemaining--
                                prefs.hintsRemaining = hintsRemaining
                                true
                            } else false
                        },
                        onBuyHintWithCoins = {
                            if (coins >= HINT_COIN_COST) {
                                coins -= HINT_COIN_COST
                                prefs.coins = coins
                                true
                            } else false
                        },
                        onConsumeReset = {
                            if (resetsRemaining > 0) {
                                resetsRemaining--
                                prefs.resetsRemaining = resetsRemaining
                                if (soundEnabled) soundEngine.playClick()
                                true
                            } else false
                        },
                        onBuyResetWithCoins = {
                            if (coins >= RESET_COIN_COST) {
                                coins -= RESET_COIN_COST
                                prefs.coins = coins
                                if (soundEnabled) soundEngine.playClick()
                                true
                            } else false
                        },
                        onPlayExitSound = { combo ->
                            if (soundEnabled) soundEngine.playArrowExit(combo)
                            if (vibrationEnabled) vibrate(15)
                        },
                        onPlayBlockedSound = {
                            if (soundEnabled) soundEngine.playBlocked()
                            if (vibrationEnabled) vibrate(65)
                        },
                        onPlayHintSound = {
                            if (soundEnabled) soundEngine.playHint()
                        },
                        onPlayWinSound = {
                            if (soundEnabled) soundEngine.playWin()
                            if (vibrationEnabled) vibrate(45)
                        },
                        onPlayRankUpSound = {
                            if (soundEnabled) soundEngine.playRankUp()
                            if (vibrationEnabled) vibrate(90)
                        },
                        onPlayGameOverSound = {
                            if (soundEnabled) soundEngine.playGameOver()
                            if (vibrationEnabled) vibrate(160)
                        },
                        onLoadProgress = { lv -> prefs.getSavedLevelProgress(lv) },
                        onSaveProgress = { lv, ids, m, mv, sec -> prefs.saveInProgressLevel(lv, ids, m, mv, sec) },
                        onClearProgress = { lv -> prefs.clearSavedLevelProgress(lv) },
                        onLevelCompleted = { summary ->
                            prefs.saveBestTimeForLevel(summary.levelNumber, summary.timeTakenSec)

                            val isNewClear = summary.levelNumber >= maxUnlockedLevel
                            val nextLv = (summary.levelNumber + 1).coerceAtMost(TOTAL_GAME_LEVELS)
                            if (nextLv > maxUnlockedLevel) {
                                maxUnlockedLevel = nextLv
                                prefs.maxUnlockedLevel = nextLv
                                prefs.currentLevel = nextLv
                            }

                            val totalCoinsEarned = if (isNewClear) 10 else 0

                            val clearedRank = RankTier.forLevel(summary.levelNumber)
                            val nextRank = RankTier.nextTier(clearedRank)
                            val promotedRank = if (
                                summary.levelNumber == clearedRank.maxLevel &&
                                nextRank != null &&
                                nextRank.ordinal > prefs.lastCelebratedRankOrdinal
                            ) {
                                prefs.lastCelebratedRankOrdinal = nextRank.ordinal
                                nextRank
                            } else null

                            // Grant ONLY +1 Hint and +1 Reset every 10 levels (10, 20, 30...) on first clear
                            val hitTenMilestone = (summary.levelNumber % 10 == 0) && (summary.levelNumber > prefs.lastBonusMilestone)
                            val bonusHintsEarned = if (hitTenMilestone) 1 else 0
                            val bonusResetsEarned = if (hitTenMilestone) 1 else 0
                            if (hitTenMilestone) {
                                prefs.lastBonusMilestone = summary.levelNumber
                            }

                            if (totalCoinsEarned > 0) {
                                coins += totalCoinsEarned
                                prefs.coins = coins
                            }
                            if (bonusHintsEarned > 0) {
                                hintsRemaining += bonusHintsEarned
                                prefs.hintsRemaining = hintsRemaining
                            }
                            if (bonusResetsEarned > 0) {
                                resetsRemaining += bonusResetsEarned
                                prefs.resetsRemaining = resetsRemaining
                            }

                            summary.copy(
                                bonusCoinsEarned = totalCoinsEarned,
                                bonusHintsEarned = bonusHintsEarned,
                                bonusResetsEarned = bonusResetsEarned,
                                promotedToRank = promotedRank,
                                completedFinal400 = (summary.levelNumber == TOTAL_GAME_LEVELS)
                            )
                        },
                        onBack = {
                            if (soundEnabled) soundEngine.playClick()
                            activeGameLevel = null
                        }
                    )
                } else {
                    BackHandler(enabled = true) {
                        if (showExitAppDialog) showExitAppDialog = false
                        else showExitAppDialog = true
                    }

                    if (showExitAppDialog) {
                        Dialog(onDismissRequest = { showExitAppDialog = false }) {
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
                                    Text("Exit ArrowPulse?", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                                    Text(
                                        "Are you sure you want to close the game?",
                                        fontSize = 14.sp,
                                        color = AppColors.TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { finish() },
                                            modifier = Modifier.weight(1f).height(48.dp),
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.5.dp, AppColors.BorderSoft)
                                        ) {
                                            Text("Exit", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.CoralError, maxLines = 1, softWrap = false)
                                        }
                                        Button(
                                            onClick = { showExitAppDialog = false },
                                            modifier = Modifier.weight(1f).height(48.dp),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.IndigoAccent)
                                        ) {
                                            Text("Stay", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Scaffold(
                        containerColor = AppColors.BgLight,
                        bottomBar = {
                            NavigationBar(containerColor = AppColors.BgCard) {
                                // Left: Road Map
                                NavigationBarItem(
                                    selected = selectedTab == AppTab.MAP,
                                    onClick = {
                                        if (soundEnabled) soundEngine.playClick()
                                        selectedTab = AppTab.MAP
                                    },
                                    icon = {
                                        IconMapGrid(
                                            color = if (selectedTab == AppTab.MAP) AppColors.IndigoAccent else AppColors.TextSecondary
                                        )
                                    },
                                    label = { Text(strings.tabMap, fontWeight = FontWeight.SemiBold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedTextColor = AppColors.IndigoAccent,
                                        unselectedTextColor = AppColors.TextSecondary,
                                        indicatorColor = AppColors.IndigoAccent.copy(alpha = 0.12f)
                                    )
                                )
                                // Center: Ranks
                                NavigationBarItem(
                                    selected = selectedTab == AppTab.RANKS,
                                    onClick = {
                                        if (soundEnabled) soundEngine.playClick()
                                        selectedTab = AppTab.RANKS
                                    },
                                    icon = {
                                        IconRankCrown(
                                            color = if (selectedTab == AppTab.RANKS) AppColors.IndigoAccent else AppColors.TextSecondary
                                        )
                                    },
                                    label = { Text(strings.tabRanks, fontWeight = FontWeight.SemiBold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedTextColor = AppColors.IndigoAccent,
                                        unselectedTextColor = AppColors.TextSecondary,
                                        indicatorColor = AppColors.IndigoAccent.copy(alpha = 0.12f)
                                    )
                                )
                                // Right: Settings
                                NavigationBarItem(
                                    selected = selectedTab == AppTab.SETTINGS,
                                    onClick = {
                                        if (soundEnabled) soundEngine.playClick()
                                        selectedTab = AppTab.SETTINGS
                                    },
                                    icon = {
                                        IconSettingsGear(
                                            color = if (selectedTab == AppTab.SETTINGS) AppColors.IndigoAccent else AppColors.TextSecondary
                                        )
                                    },
                                    label = { Text(strings.tabSettings, fontWeight = FontWeight.SemiBold) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedTextColor = AppColors.IndigoAccent,
                                        unselectedTextColor = AppColors.TextSecondary,
                                        indicatorColor = AppColors.IndigoAccent.copy(alpha = 0.12f)
                                    )
                                )
                            }
                        }
                    ) { innerPadding ->
                        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                            when (selectedTab) {
                                AppTab.MAP -> LevelMapScreen(
                                    playLabel = strings.playLevel,
                                    maxUnlockedLevel = maxUnlockedLevel,
                                    coins = coins,
                                    hintsRemaining = hintsRemaining,
                                    resetsRemaining = resetsRemaining,
                                    soundEnabled = soundEnabled,
                                    onToggleSound = {
                                        soundEnabled = !soundEnabled
                                        prefs.soundEnabled = soundEnabled
                                        if (soundEnabled) soundEngine.playClick()
                                    },
                                    onSelectSound = {
                                        if (soundEnabled) soundEngine.playClick()
                                    },
                                    onRequestExit = {
                                        if (soundEnabled) soundEngine.playClick()
                                        showExitAppDialog = true
                                    },
                                    onPlayLevel = { lv ->
                                        if (soundEnabled) soundEngine.playClick()
                                        activeGameLevel = lv
                                    }
                                )
                                AppTab.RANKS -> RanksScreen(
                                    title = strings.ranksTitle,
                                    maxUnlockedLevel = maxUnlockedLevel,
                                    coins = coins,
                                    hintsRemaining = hintsRemaining,
                                    resetsRemaining = resetsRemaining
                                )
                                AppTab.SETTINGS -> SettingsScreen(
                                    strings = strings,
                                    currentLanguage = currentLang,
                                    soundEnabled = soundEnabled,
                                    vibrationEnabled = vibrationEnabled,
                                    onToggleSound = {
                                        soundEnabled = it
                                        prefs.soundEnabled = it
                                        if (it) soundEngine.playClick()
                                    },
                                    onToggleVibration = {
                                        vibrationEnabled = it
                                        prefs.vibrationEnabled = it
                                    },
                                    onSelectLanguage = { lang ->
                                        currentLang = lang
                                        prefs.appLanguageCode = lang.code
                                    },
                                    onClickSound = {
                                        if (soundEnabled) soundEngine.playClick()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        soundEngine.release()
        super.onDestroy()
    }
}