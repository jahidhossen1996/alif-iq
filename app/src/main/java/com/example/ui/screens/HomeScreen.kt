package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.LevelCompletionEntity
import com.example.data.local.UserProgressEntity
import com.example.engine.LevelScheduler
import com.example.model.ALL_WORLDS
import com.example.model.AppLanguage
import com.example.model.BiStrings
import com.example.ui.components.AnimatedMascotCard
import com.example.ui.components.AnimatedStarCounterPill
import com.example.ui.components.CandyLevelLegend
import com.example.ui.components.CandyLevelPathRow
import com.example.ui.components.CandyWorldJumpBar
import com.example.ui.components.CandyWorldSectionBanner
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.DeepNavyText
import com.example.ui.theme.EnglishColor
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import kotlinx.coroutines.launch

private const val HOME_FIXED_ITEMS_BEFORE_MAP = 2

@Composable
fun HomeScreen(
    progress: UserProgressEntity,
    completions: Map<Int, LevelCompletionEntity>,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onPlayNow: () -> Unit,
    onContinueGame: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    onOpenAdventureMap: () -> Unit,
    onOpenPracticeZone: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenParentDashboard: () -> Unit
) {
    val currentLevel = progress.highestUnlockedLevel.coerceIn(1, 500)
    val currentWorld = LevelScheduler.worldForLevel(currentLevel)

    val mapEntries = remember { buildSerialCandyMapEntries() }
    val worldStartIndex = remember(mapEntries) {
        buildMap {
            mapEntries.forEachIndexed { idx, entry ->
                if (entry is CandyMapEntry.WorldHeader) {
                    put(entry.world.id, HOME_FIXED_ITEMS_BEFORE_MAP + idx)
                }
            }
        }
    }
    val levelIndexMap = remember(mapEntries) {
        buildMap {
            mapEntries.forEachIndexed { idx, entry ->
                if (entry is CandyMapEntry.LevelNode) {
                    put(entry.level, HOME_FIXED_ITEMS_BEFORE_MAP + idx)
                }
            }
        }
    }

    val completedPerWorld = remember(completions) {
        ALL_WORLDS.associate { world ->
            world.id to (world.startLevel..world.endLevel).count { completions[it]?.isCompleted == true }
        }
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val visibleWorldId by remember {
        derivedStateOf {
            val mapIdx = (listState.firstVisibleItemIndex - HOME_FIXED_ITEMS_BEFORE_MAP)
                .coerceIn(0, mapEntries.lastIndex)
            when (val entry = mapEntries[mapIdx]) {
                is CandyMapEntry.WorldHeader -> entry.world.id
                is CandyMapEntry.LevelNode -> entry.world.id
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE3F2FD), CreamBackground, Color(0xFFFFF8E1))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .testTag("home_lazy_list")
        ) {
            // Item 0: Header, Banner, Mascot, Play/Continue, Menu Tiles & Settings/Parent
            item(key = "home_dashboard_top") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Header: App Logo + Title + Language Pill + Stars
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.alif_launcher_fg),
                                contentDescription = BiStrings.appTitle(language),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(2.dp, SunnyGold, RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = BiStrings.appTitle(language),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 18.sp,
                                        lineHeight = 23.sp
                                    ),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SkyBlueDark,
                                    maxLines = 2
                                )
                                Text(
                                    text = BiStrings.tagline(language),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    ),
                                    color = SunnyGoldDark,
                                    maxLines = 2
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White,
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, SkyBluePrimary),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onToggleLanguage)
                                    .testTag("home_language_toggle")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Language,
                                        contentDescription = BiStrings.languageLabel(language),
                                        tint = SkyBluePrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (language == AppLanguage.BANGLA) "বাংলা" else "EN",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SkyBlueDark
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            AnimatedStarCounterPill(
                                stars = progress.totalStars,
                                bounceTrigger = false,
                                language = language
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Hero Storybook Banner
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(modifier = Modifier.height(110.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_adventure),
                                contentDescription = "Alif's Adventure Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xB30B2545))
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = currentWorld.localizedName(language),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = SunnyGold,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "${BiStrings.levelLabel(language, currentLevel)} / 500",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.94f)
                                ) {
                                    Text(
                                        text = "${progress.totalStars} ★",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SkyBlueDark,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Animated Mascot Greeting
                    AnimatedMascotCard(
                        greeting = BiStrings.mascotGreeting(language, progress.totalStars, currentLevel)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Primary Action Buttons: Play Now & Continue Game (full wrapped labels, zero clipping!)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onPlayNow,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SkyBluePrimary),
                            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .heightIn(min = 62.dp)
                                .testTag("play_now_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = BiStrings.playNow(language),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }

                        Button(
                            onClick = onContinueGame,
                            shape = RoundedCornerShape(22.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SunnyGold,
                                contentColor = DeepNavyText
                            ),
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .heightIn(min = 62.dp)
                                .testTag("continue_game_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FastForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = BiStrings.continueGame(language),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 14.sp,
                                        lineHeight = 18.sp
                                    ),
                                    maxLines = 2
                                )
                                Text(
                                    text = BiStrings.levelLabel(language, currentLevel),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Menu Tiles Grid (2x2) with full-width wrapped Bangla/English labels
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeMenuTile(
                            title = BiStrings.adventureMap(language),
                            subtitle = if (language == AppLanguage.BANGLA) "৫টি জগৎ • ৫০০ ধাপ" else "5 Worlds • 500 Levels",
                            icon = Icons.Filled.Map,
                            accent = MintGreen,
                            onClick = onOpenAdventureMap,
                            testTag = "menu_adventure_map",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        HomeMenuTile(
                            title = BiStrings.practiceZone(language),
                            subtitle = if (language == AppLanguage.BANGLA) "গেম ও অনুশীলন" else "Games & Practice",
                            icon = Icons.Filled.Extension,
                            accent = EnglishColor,
                            onClick = onOpenPracticeZone,
                            testTag = "menu_practice_zone",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeMenuTile(
                            title = BiStrings.myProgress(language),
                            subtitle = if (language == AppLanguage.BANGLA) "${progress.totalCorrect}টি সঠিক উত্তর" else "${progress.totalCorrect} Correct ✓",
                            icon = Icons.Filled.Insights,
                            accent = SkyBluePrimary,
                            onClick = onOpenProgress,
                            testTag = "menu_my_progress",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        HomeMenuTile(
                            title = BiStrings.achievements(language),
                            subtitle = if (language == AppLanguage.BANGLA) "ট্রফি ও ব্যাজ" else "Trophies & Badges",
                            icon = Icons.Filled.EmojiEvents,
                            accent = CoralAccent,
                            onClick = onOpenAchievements,
                            testTag = "menu_achievements",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Bottom Utility Buttons (Settings & Parent Dashboard) - full wrapped text
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenSettings,
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .heightIn(min = 52.dp)
                                .testTag("menu_settings")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = BiStrings.settings(language),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 14.sp,
                                    lineHeight = 18.sp
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenParentDashboard,
                            shape = RoundedCornerShape(18.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .heightIn(min = 52.dp)
                                .testTag("menu_parent_dashboard")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SupervisorAccount,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = BiStrings.parentDashboard(language),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 17.sp
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                }
            }

            // Item 1: Candy Crush 1–500 Trail Section Header + Legend + Quick-Jump Bar
            item(key = "home_candy_trail_header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = BiStrings.candyTrailTitle(language),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = SkyBlueDark,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SkyBluePrimary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "${completions.values.count { it.isCompleted }} / 500 ✓",
                                style = MaterialTheme.typography.labelLarge,
                                color = SkyBlueDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    CandyLevelLegend(language = language)
                    Spacer(modifier = Modifier.height(8.dp))
                    CandyWorldJumpBar(
                        selectedWorldId = visibleWorldId,
                        highestUnlockedLevel = currentLevel,
                        language = language,
                        onJumpToWorld = { world ->
                            val target = worldStartIndex[world.id] ?: HOME_FIXED_ITEMS_BEFORE_MAP
                            coroutineScope.launch { listState.animateScrollToItem(target) }
                        },
                        onJumpToCurrent = {
                            val target = ((levelIndexMap[currentLevel] ?: HOME_FIXED_ITEMS_BEFORE_MAP) - 1)
                                .coerceAtLeast(HOME_FIXED_ITEMS_BEFORE_MAP)
                            coroutineScope.launch { listState.animateScrollToItem(target) }
                        }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Items 2..506: Serial Candy Crush 1–500 Level Nodes across 5 Worlds
            items(
                items = mapEntries,
                key = { "home_${it.key}" }
            ) { entry ->
                when (entry) {
                    is CandyMapEntry.WorldHeader -> {
                        CandyWorldSectionBanner(
                            world = entry.world,
                            completedCountInWorld = completedPerWorld[entry.world.id] ?: 0,
                            isWorldUnlocked = currentLevel >= entry.world.startLevel,
                            language = language
                        )
                    }
                    is CandyMapEntry.LevelNode -> {
                        val level = entry.level
                        val isCompleted = completions[level]?.isCompleted == true
                        val isUnlocked = level <= currentLevel
                        val isCurrent = level == currentLevel
                        val isHard = LevelScheduler.isHardChallenge(level)
                        CandyLevelPathRow(
                            level = level,
                            world = entry.world,
                            isCompleted = isCompleted,
                            isUnlocked = isUnlocked,
                            isCurrent = isCurrent,
                            isHard = isHard,
                            highestUnlockedLevel = currentLevel,
                            language = language,
                            tagPrefix = "home_level_node_",
                            onSelectLevel = onSelectLevel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeMenuTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    lineHeight = 20.sp
                ),
                fontWeight = FontWeight.Bold,
                color = DeepNavyText,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}
