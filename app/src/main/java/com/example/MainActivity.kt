package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameDatabase
import com.example.data.GameRepository
import com.example.viewmodel.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Setup Repository and Database
        val database = GameDatabase.getDatabase(applicationContext)
        val repository = GameRepository(database.gameHistoryDao())
        val factory = GameViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory)[GameViewModel::class.java]

        setContent {
            val themeOverride by viewModel.themeOverride.collectAsStateWithLifecycle()
            val isSystemDark = isSystemInDarkTheme()
            val isDarkTheme = themeOverride ?: isSystemDark

            val colors = if (isDarkTheme) DarkColors else LightColors

            MaterialTheme(
                colorScheme = colors,
                content = {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        ScoreTrackerApp(viewModel = viewModel, isDarkTheme = isDarkTheme)
                    }
                }
            )
        }
    }
}

// Modern Slate Color Themes for a luxurious, modern look
private val DarkColors = darkColorScheme(
    primary = Color(0xFF60A5FA), // Slate electric blue
    onPrimary = Color(0xFF0F172A),
    primaryContainer = Color(0xFF1E293B),
    onPrimaryContainer = Color(0xFFF1F5F9),
    secondary = Color(0xFF34D399), // Mint green
    secondaryContainer = Color(0xFF064E3B),
    onSecondary = Color(0xFF0F172A),
    background = Color(0xFF0B0F19), // Deep rich space-slate
    surface = Color(0xFF161E2E), // Card backgrounds
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFE2E8F0)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2563EB), // Rich vivid blue
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEFF6FF),
    onPrimaryContainer = Color(0xFF1E40AF),
    secondary = Color(0xFF059669), // Vivid emerald
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondary = Color.White,
    background = Color(0xFFF8FAFC), // Soft pristine off-white
    surface = Color.White, // Glowing white containers
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF334155)
)

// Supported Emojis for Player Avatars
val AVAILABLE_EMOJIS = listOf("🎲", "🎯", "🏆", "🧩", "♟️", "🚀", "👑", "👻", "👾", "🎨", "⚽", "🃏")

// Helper mappings for individualized player visual style (Vibrant candy-colors)
fun getPlayerColor(id: Int, isDark: Boolean): Color {
    return when (id) {
        1 -> if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB) // Blue
        2 -> if (isDark) Color(0xFF34D399) else Color(0xFF10B981) // Green / Teal
        3 -> if (isDark) Color(0xFFF87171) else Color(0xFFEF4444) // Coral Red
        4 -> if (isDark) Color(0xFFFBBF24) else Color(0xFFF59E0B) // Amber Gold
        else -> if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    }
}

fun getPlayerContainerColor(id: Int, isDark: Boolean): Color {
    return when (id) {
        1 -> if (isDark) Color(0xFF0F1E33) else Color(0xFFEFF6FF)
        2 -> if (isDark) Color(0xFF0E281F) else Color(0xFFECFDF5)
        3 -> if (isDark) Color(0xFF311515) else Color(0xFFFEF2F2)
        4 -> if (isDark) Color(0xFF2E2208) else Color(0xFFFFFBEB)
        else -> if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreTrackerApp(viewModel: GameViewModel, isDarkTheme: Boolean) {
    var selectedTab by remember { mutableStateOf(0) }
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Logo",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "ScoreKeep 4",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.toggleTheme(isDarkTheme) },
                            modifier = Modifier.testTag("theme_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star, // Styled default info pointer
                                contentDescription = "Toggle Theme",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )

                // Navigation Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Game Match", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Active Game") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Match History", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Analytics List") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (selectedTab) {
                0 -> {
                    // Current active match routing
                    when (gameState) {
                        GameState.SETUP -> SetupScreen(viewModel = viewModel, isDarkTheme = isDarkTheme)
                        GameState.ACTIVE -> ActiveGameScreen(viewModel = viewModel, isDarkTheme = isDarkTheme)
                        GameState.GAME_OVER -> GameOverOverlay(viewModel = viewModel, isDarkTheme = isDarkTheme)
                    }
                }
                1 -> HistoryScreen(viewModel = viewModel, isDarkTheme = isDarkTheme)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(viewModel: GameViewModel, isDarkTheme: Boolean) {
    val players by viewModel.players.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome and Intro UI card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Configure Player Profiles",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap any avatar emoji to cycle or enter player names to start. Reaching 100 points triggers game over!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 4 Players profile customization cards
            players.forEachIndexed { index, player ->
                val playerColor = getPlayerColor(player.id, isDarkTheme)
                val playerContainer = getPlayerContainerColor(player.id, isDarkTheme)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = playerContainer),
                    border = BorderStroke(1.5.dp, playerColor.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Clickable Avatar badge
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(playerColor.copy(alpha = 0.2f))
                                .clickable {
                                    // Cycle Emojis
                                    val nextIndex = (AVAILABLE_EMOJIS.indexOf(player.emoji) + 1) % AVAILABLE_EMOJIS.size
                                    viewModel.updatePlayerEmoji(index, AVAILABLE_EMOJIS[nextIndex])
                                }
                                .padding(12.dp)
                                .testTag("avatar_button_${player.id}")
                        ) {
                            Text(
                                text = player.emoji,
                                fontSize = 32.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Tap",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = playerColor
                            )
                        }

                        // Name input
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "PLAYER ${player.id}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = playerColor
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = player.name,
                                onValueChange = { viewModel.updatePlayerName(index, it) },
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(fontWeight = FontWeight.SemiBold),
                                placeholder = { Text("Enter name...") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("player_input_${player.id}")
                            )
                        }
                    }
                }
            }
        }

        // Sticky Bottom Dock Panel
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)),
            color = MaterialTheme.colorScheme.surface
        ) {
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth()
            ) {
                Button(
                    onClick = { viewModel.startGame() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("start_game_button"),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
                        Text(
                            text = "START SCORING MATCH",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ActiveGameScreen(viewModel: GameViewModel, isDarkTheme: Boolean) {
    val players by viewModel.players.collectAsStateWithLifecycle()
    val scoreInputs by viewModel.scoreInputs.collectAsStateWithLifecycle()
    val roundsHistory by viewModel.roundsHistory.collectAsStateWithLifecycle()

    val focusRequester1 = remember { FocusRequester() }
    val focusRequester2 = remember { FocusRequester() }
    val focusRequester3 = remember { FocusRequester() }
    val focusRequester4 = remember { FocusRequester() }

    val focusRequesters = listOf(focusRequester1, focusRequester2, focusRequester3, focusRequester4)
    val focusManager = LocalFocusManager.current

    // Auto-focus first player on initial load
    LaunchedEffect(Unit) {
        try {
            focusRequester1.requestFocus()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. Scrollable Scoring Workspace and Log
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Round Counter & Overview Banner
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${roundsHistory.size + 1}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 18.sp
                        )
                    }
                    Column {
                        Text(
                            text = "Round ${roundsHistory.size + 1}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Enter points for this round below",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }

                // Simple undo button in the header
                if (roundsHistory.isNotEmpty()) {
                    FilledTonalButton(
                        onClick = { viewModel.undoLastRound() },
                        modifier = Modifier.testTag("undo_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh, // Standard visual rollback look
                            contentDescription = "Undo round",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Undo Last", fontSize = 12.sp)
                    }
                }
            }

            // Stacked player entries with current points totals and round input
            players.forEachIndexed { index, player ->
                val playerColor = getPlayerColor(player.id, isDarkTheme)
                val playerContainer = getPlayerContainerColor(player.id, isDarkTheme)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = playerContainer),
                    border = BorderStroke(1.dp, playerColor.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Profile Icon
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(playerColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(player.emoji, fontSize = 28.sp)
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Player Cumulative Info with score update animations
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = player.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = playerColor
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AnimatedContent(
                                    targetState = player.cumulativeScore,
                                    transitionSpec = {
                                        if (targetState > initialState) {
                                            (slideInVertically { height -> height } + fadeIn()) togetherWith
                                                    (slideOutVertically { height -> -height } + fadeOut())
                                        } else {
                                            (slideInVertically { height -> -height } + fadeIn()) togetherWith
                                                    (slideOutVertically { height -> height } + fadeOut())
                                        }.using(SizeTransform(clip = false))
                                    }
                                ) { score ->
                                    Text(
                                        text = "$score pts",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }

                                // Show last delta added if available
                                if (player.scoreHistory.isNotEmpty()) {
                                    val lastScore = player.scoreHistory.last()
                                    val label = if (lastScore >= 0) "+$lastScore" else "$lastScore"
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(playerColor.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = playerColor
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Live Points Input for current round
                        OutlinedTextField(
                            value = scoreInputs[index],
                            onValueChange = { viewModel.updateScoreInput(index, it) },
                            modifier = Modifier
                                .width(84.dp)
                                .focusRequester(focusRequesters[index])
                                .testTag("score_field_${player.id}"),
                            singleLine = true,
                            placeholder = { Text("0") },
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = if (index < 3) ImeAction.Next else ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onNext = {
                                    if (index < 3) {
                                        try {
                                            focusRequesters[index + 1].requestFocus()
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }
                                },
                                onDone = {
                                    if (index == 3) {
                                        focusManager.clearFocus()
                                        viewModel.submitRound()
                                        if (viewModel.gameState.value == GameState.ACTIVE) {
                                            try {
                                                focusRequester1.requestFocus()
                                            } catch (e: Exception) {
                                                e.printStackTrace()
                                            }
                                        }
                                    }
                                }
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Live Scorecard History log list
            if (roundsHistory.isNotEmpty()) {
                Card(
                     modifier = Modifier.fillMaxWidth(),
                     shape = RoundedCornerShape(16.dp),
                     colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                     border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Scorecard Log",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))

                        // Let's print out the table in a beautiful scrolling manner
                        roundsHistory.forEachIndexed { rIndex, rData ->
                            Row(
                                modifier = Modifier
                                    .padding(vertical = 8.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "R${rIndex + 1}",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    rData.forEachIndexed { pIndex, points ->
                                        val color = getPlayerColor(players[pIndex].id, isDarkTheme)
                                        val styledPoints = if (points >= 0) "+$points" else "$points"
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(players[pIndex].emoji, fontSize = 12.sp)
                                            Text(
                                                text = styledPoints,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                color = color
                                            )
                                        }
                                    }
                                }
                            }
                            if (rIndex < roundsHistory.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
                            }
                        }
                    }
                }
            }
        }

        // 2. Sticky Bottom Dock Panel
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f)),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.startNewGame() },
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp)
                        .testTag("reset_match_button"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Restart Game", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.submitRound()
                        if (viewModel.gameState.value == GameState.ACTIVE) {
                            try {
                                focusRequester1.requestFocus()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp)
                        .testTag("submit_round_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SUBMIT ROUND", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GameOverOverlay(viewModel: GameViewModel, isDarkTheme: Boolean) {
    val details by viewModel.gameOverDetails.collectAsStateWithLifecycle()

    Dialog(onDismissRequest = { /* Prevent dismiss to maintain ranking results integrity */ }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .shadow(16.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Trophy Celebration Header
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFEF3C7)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🏆", fontSize = 42.sp)
                }

                Text(
                    text = "Match Completed!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )

                details?.let { info ->
                    // Summary narrative
                    Text(
                        text = info.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))

                    // Winners section (Lowest scores)
                    Text(
                        text = "🥳 WINNERS (Lowest points)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981)
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WinnerRow(name = info.winner1Name, score = info.winner1Score, rank = 1)
                        WinnerRow(name = info.winner2Name, score = info.winner2Score, rank = 2)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Losers Section (Highest scores)
                    Text(
                        text = "💀 LOSERS (Highest points)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEF4444)
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LoserRow(name = info.loser1Name, score = info.loser1Score, rank = 3)
                        LoserRow(name = info.loser2Name, score = info.loser2Score, rank = 4)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))

                // Actions buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.startGame() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("play_again_button"),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play Again", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { viewModel.startNewGame() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("exit_setup_button"),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Configure New Match", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun WinnerRow(name: String, score: Int, rank: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F4EA))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (rank == 1) "🥇" else "🥈",
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = name,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF137333),
                    fontSize = 14.sp
                )
            }
            Text(
                text = "$score pts",
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF137333),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun LoserRow(name: String, score: Int, rank: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE8E6))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (rank == 3) "🥉" else "💀",
                        fontSize = 12.sp
                    )
                }
                Text(
                    text = name,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC5221F),
                    fontSize = 14.sp
                )
            }
            Text(
                text = "$score pts",
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFC5221F),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun HistoryScreen(viewModel: GameViewModel, isDarkTheme: Boolean) {
    val historyList by viewModel.gameHistory.collectAsStateWithLifecycle()
    var showConfirmDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Past Games History",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (historyList.isNotEmpty()) {
                TextButton(
                    onClick = { showConfirmDialog = true },
                    modifier = Modifier.testTag("reset_history_button"),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear All")
                }
            }
        }

        if (historyList.isEmpty()) {
            // Empty state display with tips and custom style
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "📜",
                        fontSize = 64.sp
                    )
                    Text(
                        text = "No games recorded yet",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "Deploy matches to 100 points to view reports and local rankings here.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(historyList) { game ->
                    val dateFormatted = remember(game.timestamp) {
                        try {
                            val sdf = SimpleDateFormat("MMM dd, yyyy - hh:mm a", Locale.getDefault())
                            sdf.format(Date(game.timestamp))
                        } catch (e: Exception) {
                            "Unknown time"
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Date row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = dateFormatted,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFE6F4EA))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Complete",
                                        color = Color(0xFF137333),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))

                            // Winners
                            Column {
                                Text(
                                    "🏆 Winners:",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF10B981)
                                )
                                Text(
                                    text = game.winnersText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // Losers
                            Column {
                                Text(
                                    "💀 Punished / Losers:",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFEF4444)
                                )
                                Text(
                                    text = game.losersText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))

                            // Final breakdown row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "All Scores:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ScoreSmallTag(name = game.player1Name, score = game.player1Score, playerId = 1, isDarkTheme = isDarkTheme)
                                    ScoreSmallTag(name = game.player2Name, score = game.player2Score, playerId = 2, isDarkTheme = isDarkTheme)
                                    ScoreSmallTag(name = game.player3Name, score = game.player3Score, playerId = 3, isDarkTheme = isDarkTheme)
                                    ScoreSmallTag(name = game.player4Name, score = game.player4Score, playerId = 4, isDarkTheme = isDarkTheme)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation wipe history modal
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Clear History", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to permanently delete all match score logs? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetHistory()
                        showConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Reset History")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ScoreSmallTag(name: String, score: Int, playerId: Int, isDarkTheme: Boolean) {
    val abbreviation = name.take(3).uppercase()
    val playerColor = getPlayerColor(playerId, isDarkTheme)
    val containerColor = getPlayerContainerColor(playerId, isDarkTheme)
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .border(BorderStroke(1.dp, playerColor.copy(alpha = 0.35f)), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = abbreviation,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = playerColor
            )
            Text(
                text = "$score",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
