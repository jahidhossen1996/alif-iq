package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LevelCompletionEntity
import com.example.data.local.UserProgressEntity
import com.example.engine.LevelScheduler
import com.example.model.ALL_WORLDS
import com.example.model.AppLanguage
import com.example.model.BiStrings
import com.example.model.WorldInfo
import com.example.ui.components.AnimatedStarCounterPill
import com.example.ui.components.CandyLevelLegend
import com.example.ui.components.CandyLevelPathRow
import com.example.ui.components.CandyWorldJumpBar
import com.example.ui.components.CandyWorldSectionBanner
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.SkyBlueDark
import kotlinx.coroutines.launch

sealed interface CandyMapEntry {
    val key: String

    data class WorldHeader(val world: WorldInfo) : CandyMapEntry {
        override val key: String = "world_${world.id}"
    }

    data class LevelNode(val level: Int, val world: WorldInfo) : CandyMapEntry {
        override val key: String = "level_$level"
    }
}

fun buildSerialCandyMapEntries(): List<CandyMapEntry> = buildList(505) {
    ALL_WORLDS.forEach { world ->
        add(CandyMapEntry.WorldHeader(world))
        for (level in world.startLevel..world.endLevel) {
            add(CandyMapEntry.LevelNode(level, world))
        }
    }
}

@Composable
fun AdventureMapScreen(
    progress: UserProgressEntity,
    completions: Map<Int, LevelCompletionEntity>,
    language: AppLanguage,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    val currentLevel = progress.highestUnlockedLevel.coerceIn(1, 500)
    val mapEntries = remember { buildSerialCandyMapEntries() }
    val worldStartIndex = remember(mapEntries) {
        buildMap {
            mapEntries.forEachIndexed { idx, entry ->
                if (entry is CandyMapEntry.WorldHeader) put(entry.world.id, idx)
            }
        }
    }
    val levelIndexMap = remember(mapEntries) {
        buildMap {
            mapEntries.forEachIndexed { idx, entry ->
                if (entry is CandyMapEntry.LevelNode) put(entry.level, idx)
            }
        }
    }

    val initialScrollIdx = remember(currentLevel) {
        ((levelIndexMap[currentLevel] ?: 0) - 2).coerceAtLeast(0)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialScrollIdx)
    val coroutineScope = rememberCoroutineScope()

    val visibleWorldId by remember {
        derivedStateOf {
            val firstIdx = listState.firstVisibleItemIndex.coerceIn(0, mapEntries.lastIndex)
            when (val entry = mapEntries[firstIdx]) {
                is CandyMapEntry.WorldHeader -> entry.world.id
                is CandyMapEntry.LevelNode -> entry.world.id
            }
        }
    }

    val completedPerWorld = remember(completions) {
        ALL_WORLDS.associate { world ->
            world.id to (world.startLevel..world.endLevel).count { completions[it]?.isCompleted == true }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE3F2FD), CreamBackground, Color(0xFFFFF8E1))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("map_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                    Text(
                        text = BiStrings.adventureMap(language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = SkyBlueDark
                    )
                }
                AnimatedStarCounterPill(
                    stars = progress.totalStars,
                    bounceTrigger = false,
                    language = language
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            CandyWorldJumpBar(
                selectedWorldId = visibleWorldId,
                highestUnlockedLevel = currentLevel,
                language = language,
                onJumpToWorld = { world ->
                    val target = worldStartIndex[world.id] ?: 0
                    coroutineScope.launch { listState.animateScrollToItem(target) }
                },
                onJumpToCurrent = {
                    val target = ((levelIndexMap[currentLevel] ?: 0) - 1).coerceAtLeast(0)
                    coroutineScope.launch { listState.animateScrollToItem(target) }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            CandyLevelLegend(language = language)

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(bottom = 28.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("map_lazy_list")
            ) {
                items(
                    items = mapEntries,
                    key = { it.key }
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
                                tagPrefix = "level_node_",
                                onSelectLevel = onSelectLevel
                            )
                        }
                    }
                }
            }
        }
    }
}
