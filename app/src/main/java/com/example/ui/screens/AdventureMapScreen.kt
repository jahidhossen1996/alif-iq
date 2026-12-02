package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LevelCompletionEntity
import com.example.data.local.UserProgressEntity
import com.example.engine.LevelScheduler
import com.example.model.ALL_WORLDS
import com.example.model.AppLanguage
import com.example.model.BiStrings
import com.example.ui.components.AnimatedStarCounterPill
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGold

@Composable
fun AdventureMapScreen(
    progress: UserProgressEntity,
    completions: Map<Int, LevelCompletionEntity>,
    language: AppLanguage,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    val currentWorldId = LevelScheduler.worldForLevel(progress.highestUnlockedLevel.coerceIn(1, 500)).id
    var selectedWorldId by rememberSaveable { mutableIntStateOf(currentWorldId) }
    val selectedWorld = ALL_WORLDS.first { it.id == selectedWorldId }
    val levelsInWorld = (selectedWorld.startLevel..selectedWorld.endLevel).toList()
    val completedCountInWorld = levelsInWorld.count { completions[it]?.isCompleted == true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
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

            Spacer(modifier = Modifier.height(8.dp))

            // 5 Worlds Selector Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ALL_WORLDS.forEach { world ->
                    val isWorldUnlocked = progress.highestUnlockedLevel >= world.startLevel
                    FilterChip(
                        selected = selectedWorldId == world.id,
                        onClick = { selectedWorldId = world.id },
                        label = {
                            Text(
                                text = "${world.id}. ${world.localizedName(language)}",
                                fontWeight = FontWeight.Bold
                            )
                        },
                        leadingIcon = if (!isWorldUnlocked) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = BiStrings.lockedLabel(language),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = world.accentColor,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("world_tab_${world.id}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Selected World Header Banner
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(112.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_world_castle),
                        contentDescription = selectedWorld.localizedName(language),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        selectedWorld.accentColor.copy(alpha = 0.88f),
                                        selectedWorld.accentColor.copy(alpha = 0.35f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = selectedWorld.localizedName(language),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "${selectedWorld.localizedSubtitle(language)} (${selectedWorld.startLevel}–${selectedWorld.endLevel})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.92f)
                            ) {
                                Text(
                                    text = "$completedCountInWorld / 100 ★",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = selectedWorld.accentColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { completedCountInWorld / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = SunnyGold,
                            trackColor = Color.White.copy(alpha = 0.35f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Level Nodes Grid (100 levels per world)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 70.dp),
                contentPadding = PaddingValues(bottom = 24.dp, top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(levelsInWorld, key = { it }) { level ->
                    val isCompleted = completions[level]?.isCompleted == true
                    val isUnlocked = level <= progress.highestUnlockedLevel
                    val isCurrent = level == progress.highestUnlockedLevel
                    val isHard = LevelScheduler.isHardChallenge(level)

                    val bgColor = when {
                        isHard && isUnlocked -> CosmicIndigo
                        isCompleted -> selectedWorld.accentColor
                        isCurrent -> SkyBluePrimary
                        isUnlocked -> Color(0xFFE3F2FD)
                        else -> Color(0xFFE5E7EB)
                    }
                    val contentColor = when {
                        isHard && isUnlocked -> CosmicGold
                        isCompleted || isCurrent -> Color.White
                        isUnlocked -> SkyBlueDark
                        else -> Color(0xFF9CA3AF)
                    }

                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(bgColor)
                            .then(
                                if (isCurrent) {
                                    Modifier.border(3.dp, SunnyGold, RoundedCornerShape(18.dp))
                                } else if (isHard) {
                                    Modifier.border(2.dp, CosmicGold, RoundedCornerShape(18.dp))
                                } else Modifier
                            )
                            .clickable(enabled = isUnlocked) { onSelectLevel(level) }
                            .testTag("level_node_$level"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$level",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = contentColor
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            when {
                                !isUnlocked -> Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = BiStrings.lockedLabel(language),
                                    tint = contentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                isCompleted -> Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = BiStrings.completedLabel(language),
                                    tint = SunnyGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                isHard -> Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = BiStrings.hardChallengeBadge(language),
                                    tint = CosmicGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                else -> Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(SunnyGold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
