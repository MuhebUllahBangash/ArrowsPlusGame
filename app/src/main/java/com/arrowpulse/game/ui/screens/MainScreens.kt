package com.arrowpulse.game.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.activity.compose.BackHandler
import com.arrowpulse.game.R
import com.arrowpulse.game.data.SavedLevelProgress
import com.arrowpulse.game.engine.LevelGenerator
import com.arrowpulse.game.model.*
import com.arrowpulse.game.ui.components.*
import com.arrowpulse.game.ui.theme.AppColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.sin

@Composable
fun WelcomeScreen(onAccept: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgLight)
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "ArrowPulse Logo",
                modifier = Modifier.size(96.dp).clip(RoundedCornerShape(26.dp))
            )
            Text("ArrowPulse", style = MaterialTheme.typography.headlineLarge, color = AppColors.TextPrimary)
            Text(
                "Untangle Heart, Home, Crown & Star snake puzzles.\nClimb the 400-stage Road Map from Bronze to Apex Legend!",
                color = AppColors.TextSecondary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onAccept,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.IndigoAccent)
            ) {
                Text("Start Playing", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

private fun roadXRatio(level: Int): Float = 0.5f + 0.27f * sin(level * 0.70f)

@Composable
fun LevelMapScreen(
    playLabel: String = "Play Level",
    maxUnlockedLevel: Int,
    coins: Int,
    hintsRemaining: Int,
    resetsRemaining: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onSelectSound: () -> Unit,
    onPlayLevel: (Int) -> Unit,
    onRequestExit: () -> Unit
) {
    var selectedLevel by remember(maxUnlockedLevel) { mutableIntStateOf(maxUnlockedLevel) }
    val levels = remember { (1..TOTAL_GAME_LEVELS).toList() }
    val listState = rememberLazyListState()

    LaunchedEffect(maxUnlockedLevel) {
        val targetIdx = (maxUnlockedLevel - 2).coerceAtLeast(0)
        listState.scrollToItem(targetIdx)
    }

    val visibleRank by remember {
        derivedStateOf {
            val midLevel = (listState.firstVisibleItemIndex + 3).coerceIn(1, TOTAL_GAME_LEVELS)
            RankTier.forLevel(midLevel)
        }
    }

    val pulseInf = rememberInfiniteTransition(label = "nodePulse")
    val selectedScale by pulseInf.animateFloat(
        initialValue = 1f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(850, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale"
    )

    val clearedCount = (maxUnlockedLevel - 1).coerceAtLeast(0)

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = visibleRank,
            animationSpec = tween(durationMillis = 650),
            label = "stageBgFade"
        ) { rankStage ->
            Image(
                painter = painterResource(id = rankStage.bgRes),
                contentDescription = "${rankStage.title} Background",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x44FFFFFF), Color(0x18FFFFFF), Color(0x55FFFFFF))))
        )

        LazyColumn(
            state = listState,
            reverseLayout = true,
            contentPadding = PaddingValues(top = 110.dp, bottom = 110.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(levels, key = { it }) { lv ->
                RoadMapNodeRow(
                    level = lv,
                    maxUnlockedLevel = maxUnlockedLevel,
                    selectedLevel = selectedLevel,
                    pulseScale = if (lv == selectedLevel) selectedScale else 1f,
                    onClick = {
                        if (selectedLevel == lv) {
                            onPlayLevel(lv)
                        } else {
                            onSelectSound()
                            selectedLevel = lv
                        }
                    }
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xF2FFFFFF),
            border = BorderStroke(1.dp, visibleRank.accentColor.copy(alpha = 0.4f)),
            shadowElevation = 6.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Image(
                        painter = painterResource(visibleRank.badgeRes),
                        contentDescription = visibleRank.shortTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, visibleRank.accentColor, CircleShape)
                            .graphicsLayer(scaleX = 1.14f, scaleY = 1.14f)
                    )
                    Column {
                        Text(visibleRank.title, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                        Text("Stage $clearedCount / $TOTAL_GAME_LEVELS", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = AppColors.TextSecondary)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(99.dp), color = Color(0xFFFEF3C7)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            IconCoinCustom(size = 14.dp)
                            Text("$coins", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF92400E))
                        }
                    }
                    Surface(shape = RoundedCornerShape(99.dp), color = Color(0xFFFFEDD5)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            IconHintBulb(color = AppColors.AmberHint, size = 13.dp)
                            Text("$hintsRemaining", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF9A3412))
                        }
                    }
                    Surface(shape = RoundedCornerShape(99.dp), color = Color(0xFFE0E7FF)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            IconResetLoop(color = AppColors.IndigoAccent, size = 13.dp)
                            Text("$resetsRemaining", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.IndigoAccent)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AppColors.BgCardSoft,
                        modifier = Modifier.size(34.dp).clickable { onToggleSound() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            IconSoundSpeaker(enabled = soundEnabled, color = AppColors.TextPrimary, size = 17.dp)
                        }
                    }
                }
            }
        }

        AnimatedStageMascot(
            rank = visibleRank,
            label = "Lvl $selectedLevel!",
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 10.dp, bottom = 76.dp)
        )

        // Clean Exit Game Button on Road Map
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xF5FFFFFF),
            border = BorderStroke(1.2.dp, AppColors.CoralError.copy(alpha = 0.45f)),
            shadowElevation = 5.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 82.dp)
                .clickable { onRequestExit() }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                IconExitDoor(color = AppColors.CoralError, size = 18.dp)
                Text("Exit", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.CoralError)
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCCF6F7FB), Color(0xFFF6F7FB))))
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Button(
                onClick = { onPlayLevel(selectedLevel) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(10.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.IndigoAccent)
            ) {
                Text("$playLabel $selectedLevel", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                Spacer(Modifier.width(8.dp))
                IconNextArrow(color = Color.White, size = 20.dp)
            }
        }
    }
}

@Composable
private fun RoadMapNodeRow(
    level: Int,
    maxUnlockedLevel: Int,
    selectedLevel: Int,
    pulseScale: Float,
    onClick: () -> Unit
) {
    val isCleared = level < maxUnlockedLevel
    val isCurrent = level == maxUnlockedLevel
    val isSelected = level == selectedLevel
    val isUnlocked = level <= maxUnlockedLevel
    val xRatio = roadXRatio(level)
    val milestoneRank = RankTier.entries.firstOrNull { it.minLevel == level }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(98.dp)
    ) {
        val totalW = maxWidth
        val rowH = maxHeight

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val x0 = w * xRatio
            val outerStroke = 26f
            val innerStroke = 15f

            if (level > 1) {
                val xPrev = w * roadXRatio(level - 1)
                val lowerPath = Path().apply {
                    moveTo((xPrev + x0) * 0.5f, h)
                    cubicTo((xPrev + 3f * x0) * 0.25f, h * 0.875f, x0, h * 0.75f, x0, h * 0.5f)
                }
                val unlockedSeg = level <= maxUnlockedLevel
                drawPath(lowerPath, Color(0xFFFFFFFF).copy(alpha = 0.90f), style = Stroke(outerStroke, cap = StrokeCap.Round))
                drawPath(lowerPath, if (unlockedSeg) AppColors.EmeraldSuccess else Color(0xFFCBD5E1), style = Stroke(innerStroke, cap = StrokeCap.Round))
            }

            if (level < TOTAL_GAME_LEVELS) {
                val xNext = w * roadXRatio(level + 1)
                val upperPath = Path().apply {
                    moveTo(x0, h * 0.5f)
                    cubicTo(x0, h * 0.25f, (3f * x0 + xNext) * 0.25f, h * 0.125f, (x0 + xNext) * 0.5f, 0f)
                }
                val unlockedNext = level < maxUnlockedLevel
                drawPath(upperPath, Color(0xFFFFFFFF).copy(alpha = 0.90f), style = Stroke(outerStroke, cap = StrokeCap.Round))
                drawPath(upperPath, if (unlockedNext) AppColors.EmeraldSuccess else Color(0xFFCBD5E1), style = Stroke(innerStroke, cap = StrokeCap.Round))
            }

            val leafSideX = if (xRatio < 0.5f) x0 + 62f else x0 - 62f
            drawCircle(
                color = if (isUnlocked) Color(0xFF34D399).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.55f),
                radius = 7f,
                center = Offset(leafSideX, h * 0.5f)
            )
        }

        if (milestoneRank != null) {
            val alignRight = xRatio < 0.5f
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xF5FFFFFF),
                border = BorderStroke(1.5.dp, milestoneRank.accentColor.copy(alpha = 0.7f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(if (alignRight) Alignment.CenterEnd else Alignment.CenterStart)
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Image(
                        painterResource(milestoneRank.badgeRes),
                        milestoneRank.shortTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(28.dp).clip(CircleShape).graphicsLayer(scaleX = 1.14f, scaleY = 1.14f)
                    )
                    Column {
                        Text(milestoneRank.shortTitle, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                        Text("${milestoneRank.minLevel}–${milestoneRank.maxLevel}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = milestoneRank.accentColor)
                    }
                }
            }
        }

        val nodeSize = if (isSelected) 62.dp else 54.dp
        val xOffset = totalW * xRatio - (nodeSize * pulseScale / 2f)
        val yOffset = (rowH - (nodeSize * pulseScale)) / 2f

        val circleGrad = when {
            isSelected -> Brush.verticalGradient(listOf(Color(0xFF6366F1), Color(0xFF4338CA)))
            isCurrent  -> Brush.verticalGradient(listOf(Color(0xFF818CF8), Color(0xFF4F46E5)))
            isCleared  -> Brush.verticalGradient(listOf(Color(0xFF34D399), Color(0xFF059669)))
            else       -> Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0)))
        }

        Box(
            modifier = Modifier
                .offset(x = xOffset, y = yOffset)
                .size(nodeSize * pulseScale)
                .shadow(if (isUnlocked) 8.dp else 3.dp, CircleShape)
                .clip(CircleShape)
                .background(circleGrad)
                .border(
                    width = if (isSelected) 3.5.dp else 3.dp,
                    color = if (isSelected) Color(0xFFFDE68A) else Color.White,
                    shape = CircleShape
                )
                .clickable(enabled = isUnlocked) { onClick() },
            contentAlignment = Alignment.Center
        ) {
            if (isUnlocked) {
                Text(
                    text = "$level",
                    color = Color.White,
                    fontSize = if (level >= 100) 15.sp else 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconLockMini(color = AppColors.TextSecondary.copy(alpha = 0.65f), size = 13.dp)
                    Text("$level", color = AppColors.TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GameplayScreen(
    levelNumber: Int,
    coins: Int,
    hintsRemaining: Int,
    resetsRemaining: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onConsumeHint: () -> Boolean,
    onBuyHintWithCoins: () -> Boolean,
    onConsumeReset: () -> Boolean,
    onBuyResetWithCoins: () -> Boolean,
    onPlayExitSound: (Int) -> Unit,
    onPlayBlockedSound: () -> Unit,
    onPlayHintSound: () -> Unit,
    onPlayWinSound: () -> Unit,
    onPlayRankUpSound: () -> Unit,
    onPlayGameOverSound: () -> Unit,
    onLoadProgress: (Int) -> SavedLevelProgress?,
    onSaveProgress: (Int, List<Int>, Int, Int, Int) -> Unit,
    onClearProgress: (Int) -> Unit,
    onLevelCompleted: (LevelClearSummary) -> LevelClearSummary,
    onBack: () -> Unit
) {
    var activeLevel by remember(levelNumber) { mutableIntStateOf(levelNumber) }

    // key(activeLevel) tears down old gesture detectors, dialogs & states cleanly on EVERY Next Level!
    key(activeLevel) {
        GameplayLevelContent(
            activeLevel = activeLevel,
            coins = coins,
            hintsRemaining = hintsRemaining,
            resetsRemaining = resetsRemaining,
            soundEnabled = soundEnabled,
            onToggleSound = onToggleSound,
            onConsumeHint = onConsumeHint,
            onBuyHintWithCoins = onBuyHintWithCoins,
            onConsumeReset = onConsumeReset,
            onBuyResetWithCoins = onBuyResetWithCoins,
            onPlayExitSound = onPlayExitSound,
            onPlayBlockedSound = onPlayBlockedSound,
            onPlayHintSound = onPlayHintSound,
            onPlayWinSound = onPlayWinSound,
            onPlayRankUpSound = onPlayRankUpSound,
            onPlayGameOverSound = onPlayGameOverSound,
            onLoadProgress = onLoadProgress,
            onSaveProgress = onSaveProgress,
            onClearProgress = onClearProgress,
            onLevelCompleted = onLevelCompleted,
            onAdvanceLevel = { nextLv -> activeLevel = nextLv.coerceAtMost(TOTAL_GAME_LEVELS) },
            onBack = onBack
        )
    }
}

@Composable
private fun GameplayLevelContent(
    activeLevel: Int,
    coins: Int,
    hintsRemaining: Int,
    resetsRemaining: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onConsumeHint: () -> Boolean,
    onBuyHintWithCoins: () -> Boolean,
    onConsumeReset: () -> Boolean,
    onBuyResetWithCoins: () -> Boolean,
    onPlayExitSound: (Int) -> Unit,
    onPlayBlockedSound: () -> Unit,
    onPlayHintSound: () -> Unit,
    onPlayWinSound: () -> Unit,
    onPlayRankUpSound: () -> Unit,
    onPlayGameOverSound: () -> Unit,
    onLoadProgress: (Int) -> SavedLevelProgress?,
    onSaveProgress: (Int, List<Int>, Int, Int, Int) -> Unit,
    onClearProgress: (Int) -> Unit,
    onLevelCompleted: (LevelClearSummary) -> LevelClearSummary,
    onAdvanceLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    var levelData by remember { mutableStateOf<LevelData?>(null) }
    val remainingArrows = remember { mutableStateListOf<ArrowEntity>() }

    var mistakes by remember { mutableIntStateOf(0) }
    var movesCount by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var idleSeconds by remember { mutableIntStateOf(0) }
    var comboCount by remember { mutableIntStateOf(0) }
    var lastExitMs by remember { mutableLongStateOf(0L) }
    var isRunning by remember { mutableStateOf(false) }
    var hintArrowId by remember { mutableStateOf<Int?>(null) }
    var escapeSeq by remember { mutableIntStateOf(0) }
    var escapeEvent by remember { mutableStateOf<Pair<Int, ArrowEntity>?>(null) }
    var blockedSeq by remember { mutableIntStateOf(0) }
    var blockedEvent by remember { mutableStateOf<Pair<Int, BlockedFlash>?>(null) }
    var pendingWinSummary by remember { mutableStateOf<LevelClearSummary?>(null) }
    var winSummary by remember { mutableStateOf<LevelClearSummary?>(null) }
    var showGameOver by remember { mutableStateOf(false) }
    var showNoHintDialog by remember { mutableStateOf(false) }
    var showNoResetDialog by remember { mutableStateOf(false) }
    var showExitConfirmDialog by remember { mutableStateOf(false) }
    var confettiTick by remember { mutableIntStateOf(0) }

    BackHandler(enabled = winSummary == null && !showGameOver && !showNoHintDialog && !showNoResetDialog) {
        showExitConfirmDialog = !showExitConfirmDialog
    }

    LaunchedEffect(Unit) {
        val generated = withContext(Dispatchers.Default) {
            runCatching { LevelGenerator.generateLevel(activeLevel) }.getOrElse {
                val safeArrows = (1..7).map { i ->
                    ArrowEntity(i, listOf(GridPoint(2, i + 1), GridPoint(4, i + 1), GridPoint(6, i + 1)), Direction.RIGHT, i % 7)
                }
                LevelData(activeLevel, 10, 12, "Puzzle", safeArrows.flatMap { it.points }.toSet(), safeArrows)
            }
        }
        levelData = generated

        val saved = onLoadProgress(activeLevel)
        remainingArrows.clear()
        if (saved != null) {
            val restored = generated.arrows.filter { it.id in saved.remainingIds }
            if (restored.isNotEmpty()) {
                remainingArrows.addAll(restored)
                mistakes = saved.mistakes
                movesCount = saved.moves
                elapsedSec = saved.elapsedSec
            } else {
                remainingArrows.addAll(generated.arrows)
            }
        } else {
            remainingArrows.addAll(generated.arrows)
        }
        isRunning = true
    }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000)
            elapsedSec++
            idleSeconds++
        }
    }

    LaunchedEffect(pendingWinSummary) {
        val ready = pendingWinSummary ?: return@LaunchedEffect
        delay(850)
        confettiTick++
        winSummary = ready
        pendingWinSummary = null
    }

    LaunchedEffect(hintArrowId) {
        if (hintArrowId != null) {
            delay(2600)
            hintArrowId = null
        }
    }

    val showHintAttention = isRunning && hintsRemaining > 0 && hintArrowId == null && idleSeconds >= 7
    val hintInf = rememberInfiniteTransition(label = "hintPopAnim")
    val hintAttnScale by hintInf.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hintScale"
    )
    val hintAttnTilt by hintInf.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(280, easing = LinearEasing), RepeatMode.Reverse),
        label = "hintTilt"
    )
    val hintRingAlpha by hintInf.animateFloat(
        initialValue = 0.65f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "hintRing"
    )
    val hintRingScale by hintInf.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.48f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "hintRingS"
    )

    fun resetBoard() {
        val data = levelData ?: return
        onClearProgress(activeLevel)
        remainingArrows.clear()
        remainingArrows.addAll(data.arrows)
        mistakes = 0
        movesCount = 0
        elapsedSec = 0
        idleSeconds = 0
        comboCount = 0
        isRunning = true
        hintArrowId = null
        escapeEvent = null
        blockedEvent = null
        pendingWinSummary = null
        winSummary = null
        showGameOver = false
    }

    val currentData = levelData
    if (currentData == null) {
        Box(modifier = Modifier.fillMaxSize().background(AppColors.BgLight), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AppColors.IndigoAccent)
        }
        return
    }

    val rank = RankTier.forLevel(activeLevel)
    val heartsLeft = (MAX_MISTAKES - mistakes).coerceIn(0, MAX_MISTAKES)

    Box(modifier = Modifier.fillMaxSize().background(AppColors.BgLight)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = AppColors.BgCard,
                    border = BorderStroke(1.dp, AppColors.BorderSoft)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painterResource(rank.badgeRes),
                            rank.shortTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(24.dp).clip(CircleShape).graphicsLayer(scaleX = 1.14f, scaleY = 1.14f)
                        )
                        Text(rank.shortTitle, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary)
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Level $activeLevel", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                    Text(
                        "${currentData.shapeName} • ${remainingArrows.size} left",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AppColors.BgCard,
                    border = BorderStroke(1.dp, AppColors.BorderSoft),
                    modifier = Modifier.size(42.dp).clickable { onToggleSound() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        IconSoundSpeaker(enabled = soundEnabled, color = AppColors.TextPrimary)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = AppColors.BgCard,
                    border = BorderStroke(1.dp, AppColors.BorderSoft)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(MAX_MISTAKES) { idx ->
                            IconHeartCustom(
                                filled = idx < heartsLeft,
                                activeColor = AppColors.CoralError,
                                emptyColor = AppColors.TextSecondary,
                                size = 21.dp
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        IconCoinCustom(size = 16.dp)
                        Text("$coins", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF92400E))
                    }
                }
            }

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
                    border = BorderStroke(1.dp, AppColors.BorderSoft),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    ArrowBoardCanvas(
                        levelKey = activeLevel,
                        cols = currentData.cols,
                        rows = currentData.rows,
                        shapeCells = currentData.shapeCells,
                        remainingArrows = remainingArrows,
                        hintArrowId = hintArrowId,
                        escapeEvent = escapeEvent,
                        blockedEvent = blockedEvent,
                        onArrowTapped = { tapped ->
                            if (!isRunning) return@ArrowBoardCanvas
                            idleSeconds = 0
                            movesCount++
                            val hit = LevelGenerator.findBlockingHitPoint(tapped, remainingArrows, currentData.cols, currentData.rows)
                            if (hit == null) {
                                val now = System.currentTimeMillis()
                                comboCount = if (now - lastExitMs < 1400L) comboCount + 1 else 0
                                lastExitMs = now
                                onPlayExitSound(comboCount)

                                if (hintArrowId == tapped.id) hintArrowId = null
                                escapeSeq++
                                escapeEvent = escapeSeq to tapped
                                remainingArrows.remove(tapped)
                                if (remainingArrows.isNotEmpty()) {
                                    onSaveProgress(activeLevel, remainingArrows.map { it.id }, mistakes, movesCount, elapsedSec)
                                }

                                if (remainingArrows.isEmpty()) {
                                    onClearProgress(activeLevel)
                                    isRunning = false
                                    val draft = LevelClearSummary(
                                        levelNumber = activeLevel,
                                        timeTakenSec = elapsedSec.coerceAtLeast(1),
                                        movesCount = movesCount,
                                        mistakesCount = mistakes
                                    )
                                    val enriched = onLevelCompleted(draft)
                                    if (enriched.promotedToRank != null || enriched.completedFinal400) {
                                        onPlayRankUpSound()
                                    } else {
                                        onPlayWinSound()
                                    }
                                    pendingWinSummary = enriched
                                }
                            } else {
                                mistakes++
                                val steps = kotlin.math.abs(hit.x - tapped.head.x) + kotlin.math.abs(hit.y - tapped.head.y)
                                blockedSeq++
                                blockedEvent = blockedSeq to BlockedFlash(tapped.id, tapped.head, hit, steps.coerceAtLeast(1))

                                if (mistakes >= MAX_MISTAKES) {
                                    onClearProgress(activeLevel)
                                    isRunning = false
                                    onPlayGameOverSound()
                                    showGameOver = true
                                } else {
                                    onSaveProgress(activeLevel, remainingArrows.map { it.id }, mistakes, movesCount, elapsedSec)
                                    onPlayBlockedSound()
                                }
                            }
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = AppColors.BgCard,
                    border = BorderStroke(1.dp, AppColors.BorderSoft),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(56.dp).clickable { showExitConfirmDialog = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        IconBackArrow(color = AppColors.TextPrimary, size = 24.dp)
                    }
                }

                Box(contentAlignment = Alignment.Center) {
                    if (showHintAttention) {
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .graphicsLayer {
                                    scaleX = hintRingScale
                                    scaleY = hintRingScale
                                    alpha = hintRingAlpha
                                }
                                .clip(RoundedCornerShape(24.dp))
                                .background(AppColors.AmberHint)
                        )
                    }

                    Box(
                        contentAlignment = Alignment.TopEnd,
                        modifier = Modifier.graphicsLayer {
                            if (showHintAttention) {
                                scaleX = hintAttnScale
                                scaleY = hintAttnScale
                                rotationZ = hintAttnTilt
                            }
                        }
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = if (hintsRemaining > 0) AppColors.AmberHint else Color(0xFF94A3B8),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .size(66.dp)
                                .clickable {
                                    if (!isRunning) return@clickable
                                    idleSeconds = 0
                                    val candidate = remainingArrows.firstOrNull {
                                        LevelGenerator.findBlockingHitPoint(it, remainingArrows, currentData.cols, currentData.rows) == null
                                    } ?: return@clickable

                                    if (onConsumeHint()) {
                                        hintArrowId = candidate.id
                                        onPlayHintSound()
                                    } else {
                                        onPlayBlockedSound()
                                        showNoHintDialog = true
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                IconHintBulb(color = Color.White, size = 30.dp)
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = AppColors.IndigoAccent,
                            border = BorderStroke(2.dp, Color.White),
                            modifier = Modifier.offset(x = 6.dp, y = (-6).dp).defaultMinSize(minWidth = 24.dp, minHeight = 24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 5.dp)) {
                                Text("$hintsRemaining", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            }
                        }
                    }
                }

                Box(contentAlignment = Alignment.TopEnd) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (resetsRemaining > 0) AppColors.BgCard else Color(0xFFE2E8F0),
                        border = BorderStroke(1.dp, AppColors.BorderSoft),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .size(56.dp)
                            .clickable {
                                idleSeconds = 0
                                if (onConsumeReset()) {
                                    resetBoard()
                                } else {
                                    onPlayBlockedSound()
                                    showNoResetDialog = true
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            IconResetLoop(
                                color = if (resetsRemaining > 0) AppColors.TextPrimary else AppColors.TextSecondary,
                                size = 24.dp
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = AppColors.IndigoAccent,
                        border = BorderStroke(2.dp, Color.White),
                        modifier = Modifier.offset(x = 6.dp, y = (-6).dp).defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text("$resetsRemaining", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }
                    }
                }
            }
        }

        if (showNoHintDialog) {
            Dialog(onDismissRequest = { showNoHintDialog = false }) {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
                    border = BorderStroke(1.dp, AppColors.BorderSoft)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconHintBulb(color = AppColors.AmberHint, size = 44.dp)
                        Text("Out of Hints!", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                        Text("Clear 10 stages to earn a free Hint or unlock with coins!", fontSize = 13.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center)
                        if (coins >= HINT_COIN_COST) {
                            Button(
                                onClick = {
                                    if (onBuyHintWithCoins()) {
                                        showNoHintDialog = false
                                        val candidate = remainingArrows.firstOrNull {
                                            LevelGenerator.findBlockingHitPoint(it, remainingArrows, currentData.cols, currentData.rows) == null
                                        }
                                        if (candidate != null) {
                                            hintArrowId = candidate.id
                                            onPlayHintSound()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.AmberHint)
                            ) {
                                Text("Unlock +1 Hint ($HINT_COIN_COST Coins)", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                        TextButton(onClick = { showNoHintDialog = false }) {
                            Text("Close", color = AppColors.TextSecondary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        if (showNoResetDialog) {
            Dialog(onDismissRequest = { showNoResetDialog = false }) {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
                    border = BorderStroke(1.dp, AppColors.BorderSoft)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconResetLoop(color = AppColors.IndigoAccent, size = 42.dp)
                        Text("Out of Resets!", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                        Text("Complete 10 stages to earn a free Reset or unlock with coins!", fontSize = 13.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center)
                        if (coins >= RESET_COIN_COST) {
                            Button(
                                onClick = {
                                    if (onBuyResetWithCoins()) {
                                        showNoResetDialog = false
                                        resetBoard()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AppColors.IndigoAccent)
                            ) {
                                Text("Reset Now ($RESET_COIN_COST Coins)", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                        TextButton(onClick = { showNoResetDialog = false }) {
                            Text("Close", color = AppColors.TextSecondary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        if (showExitConfirmDialog) {
            Dialog(onDismissRequest = { showExitConfirmDialog = false }) {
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
                        Text("Leave Level?", fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                        Text(
                            "Are you sure you want to go back? Your progress on Level $activeLevel is saved!",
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
                                onClick = {
                                    showExitConfirmDialog = false
                                    if (remainingArrows.isNotEmpty() && (remainingArrows.size < currentData.arrows.size || mistakes > 0)) {
                                        onSaveProgress(activeLevel, remainingArrows.map { it.id }, mistakes, movesCount, elapsedSec)
                                    }
                                    onBack()
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, AppColors.BorderSoft)
                            ) {
                                Text("Yes, Exit", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.CoralError, maxLines = 1, softWrap = false)
                            }
                            Button(
                                onClick = { showExitConfirmDialog = false },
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

        if (showGameOver) {
            Dialog(onDismissRequest = {}) {
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
                    border = BorderStroke(1.5.dp, AppColors.CoralError.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconBrokenHeartCustom(color = AppColors.CoralError, size = 60.dp)
                        Text("Game Over!", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                        Text("You made $MAX_MISTAKES wrong moves. Watch the snake paths closely!", fontSize = 14.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { resetBoard() },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.CoralError)
                        ) {
                            Text("Try Again", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        TextButton(onClick = onBack) {
                            Text("Road Map", color = AppColors.TextSecondary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        winSummary?.let { win ->
            Dialog(
                onDismissRequest = {},
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (win.promotedToRank != null || win.completedFinal400) {
                        val displayRank = win.promotedToRank ?: RankTier.LEGEND
                        Card(
                            shape = RoundedCornerShape(30.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
                            border = BorderStroke(1.dp, AppColors.BorderSoft),
                            modifier = Modifier.fillMaxWidth().padding(26.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(26.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(shape = RoundedCornerShape(99.dp), color = AppColors.AmberHint) {
                                    Text(
                                        if (win.completedFinal400) "ALL 400 STAGES CLEARED!" else "RANK PROMOTED!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                    )
                                }
                                Image(
                                    painter = painterResource(displayRank.badgeRes),
                                    contentDescription = displayRank.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(96.dp).clip(CircleShape).border(3.dp, displayRank.accentColor, CircleShape).graphicsLayer(scaleX = 1.14f, scaleY = 1.14f)
                                )
                                Text(
                                    if (win.completedFinal400) "Apex Champion!" else displayRank.title,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AppColors.TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(displayRank.promotionMessage, fontSize = 14.sp, color = AppColors.TextSecondary, textAlign = TextAlign.Center)

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onBack,
                                        modifier = Modifier.weight(1f).height(50.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.5.dp, AppColors.BorderSoft)
                                    ) {
                                        Text("Road Map", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                                    }
                                    if (!win.completedFinal400) {
                                        Button(
                                            onClick = { onAdvanceLevel(win.levelNumber + 1) },
                                            modifier = Modifier.weight(1f).height(50.dp),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.IndigoAccent)
                                        ) {
                                            Text("Next Level", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Card(
                            shape = RoundedCornerShape(30.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.BgCard),
                            border = BorderStroke(1.dp, AppColors.BorderSoft),
                            modifier = Modifier.fillMaxWidth().padding(26.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(26.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IconCheckCircle(Color(0xFFECFDF5), AppColors.EmeraldSuccess, Color(0xFF059669), 64.dp)
                                Surface(shape = RoundedCornerShape(99.dp), color = AppColors.IndigoAccent.copy(alpha = 0.10f)) {
                                    Text(
                                        "LEVEL ${win.levelNumber}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AppColors.IndigoAccent,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                                Text("Congratulations!", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)
                                Text("Level Complete", fontSize = 14.sp, color = AppColors.TextSecondary)

                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onBack,
                                        modifier = Modifier.weight(1f).height(50.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.5.dp, AppColors.BorderSoft)
                                    ) {
                                        Text("Road Map", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.TextPrimary, maxLines = 1, softWrap = false)
                                    }
                                    Button(
                                        onClick = { onAdvanceLevel(win.levelNumber + 1) },
                                        modifier = Modifier.weight(1f).height(50.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.IndigoAccent)
                                    ) {
                                        Text("Next Level", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }

                    ConfettiOverlay(
                        triggerKey = confettiTick,
                        pieceCount = if (win.promotedToRank != null || win.completedFinal400) 150 else 100
                    )
                }
            }
        }
    }
}
@Composable
fun RanksScreen(
    title: String,
    maxUnlockedLevel: Int,
    coins: Int,
    hintsRemaining: Int,
    resetsRemaining: Int
) {
    val currentTier = RankTier.forLevel(maxUnlockedLevel)

    val infTransition = rememberInfiniteTransition(label = "rankAnim")
    val pulseScale by infTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val shimmerX by infTransition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer"
    )
    val glowAlpha by infTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.70f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.BgLight)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Minimal Game-HUD Top Row: Title (Left) + Clean Icon & Count Pills (Right)
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.TextPrimary)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color(0xFFFEF3C7),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        IconCoinCustom(size = 16.dp)
                        Text("$coins", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF92400E))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color(0xFFFFEDD5),
                    border = BorderStroke(1.dp, Color(0xFFFDBA74))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconHintBulb(color = AppColors.AmberHint, size = 15.dp)
                        Text("$hintsRemaining", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF9A3412))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = Color(0xFFEEF2FF),
                    border = BorderStroke(1.dp, Color(0xFFC7D2FE))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconResetLoop(color = AppColors.IndigoAccent, size = 15.dp)
                        Text("$resetsRemaining", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AppColors.IndigoAccent)
                    }
                }
            }
        }

        RankTier.entries.forEach { tier ->
            val isUnlocked = maxUnlockedLevel >= tier.minLevel
            val isCurrent = tier == currentTier
            val isCleared = maxUnlockedLevel > tier.maxLevel

            val (bgStart, bgEnd, borderColor, textAccent) = when (tier) {
                RankTier.BRONZE   -> listOf(Color(0xFFFFF5EB), Color(0xFFF6D5B0), Color(0xFFCD7F32), Color(0xFF7C2D12))
                RankTier.SILVER   -> listOf(Color(0xFFF8FAFC), Color(0xFFD5DFEB), Color(0xFF64748B), Color(0xFF1E293B))
                RankTier.GOLD     -> listOf(Color(0xFFFEFCE8), Color(0xFFFDE047), Color(0xFFCA8A04), Color(0xFF713F12))
                RankTier.PLATINUM -> listOf(Color(0xFFECFEFF), Color(0xFFA5F3FC), Color(0xFF0891B2), Color(0xFF155E75))
                RankTier.DIAMOND  -> listOf(Color(0xFFEFF6FF), Color(0xFFBFDBFE), Color(0xFF2563EB), Color(0xFF1E3A8A))
                RankTier.LEGEND   -> listOf(Color(0xFFF5F3FF), Color(0xFFDDD6FE), Color(0xFF7C3AED), Color(0xFF4C1D95))
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(if (isCurrent) 2.2.dp else 1.2.dp, borderColor.copy(alpha = if (isCurrent) 0.95f else 0.55f)),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isCurrent) 8.dp else 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(bgStart, bgEnd)))
                ) {
                    if (isCurrent) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val sx = size.width * shimmerX
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.42f), Color.Transparent),
                                    start = Offset(sx - 120f, 0f),
                                    end = Offset(sx + 120f, size.height)
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isCurrent) {
                                    Box(
                                        modifier = Modifier.size(72.dp).clip(CircleShape).background(borderColor.copy(alpha = glowAlpha * 0.35f))
                                    )
                                }
                                Image(
                                    painter = painterResource(tier.badgeRes),
                                    contentDescription = tier.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .graphicsLayer {
                                            if (isCurrent) {
                                                scaleX = pulseScale
                                                scaleY = pulseScale
                                            }
                                        }
                                        .shadow(6.dp, CircleShape)
                                        .clip(CircleShape)
                                        .border(2.5.dp, borderColor, CircleShape)
                                        .graphicsLayer(scaleX = 1.15f, scaleY = 1.15f)
                                )
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(tier.title, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = textAccent)
                                Text("Levels ${tier.minLevel} – ${tier.maxLevel}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = textAccent.copy(alpha = 0.78f))
                                if (isCurrent) {
                                    val span = (tier.maxLevel - tier.minLevel + 1).coerceAtLeast(1)
                                    val prog = ((maxUnlockedLevel - tier.minLevel).toFloat() / span.toFloat()).coerceIn(0.04f, 1f)
                                    LinearProgressIndicator(
                                        progress = { prog },
                                        modifier = Modifier.fillMaxWidth(0.9f).height(7.dp).clip(RoundedCornerShape(99.dp)),
                                        color = borderColor,
                                        trackColor = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }

                        when {
                            isCurrent -> {
                                Surface(shape = RoundedCornerShape(99.dp), color = borderColor, shadowElevation = 3.dp) {
                                    Text("ACTIVE", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp))
                                }
                            }
                            isCleared -> {
                                Surface(shape = RoundedCornerShape(99.dp), color = AppColors.EmeraldSuccess) {
                                    Text("CLEARED", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                }
                            }
                            !isUnlocked -> {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = Color(0xCCFFFFFF),
                                    border = BorderStroke(1.dp, borderColor.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        IconLockMini(color = textAccent, size = 13.dp)
                                        Text("LOCKED", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = textAccent)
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