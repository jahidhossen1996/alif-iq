package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ALL_WORLDS
import com.example.model.AppLanguage
import com.example.model.BiStrings
import com.example.model.WorldInfo
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.DeepNavyText
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldDark
import kotlin.math.roundToInt
import kotlin.math.sin

fun candyWaveFraction(level: Int): Float = sin((level - 1) * 0.72).toFloat()

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CandyLevelLegend(
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LegendBadge(
            color = SuccessGreen,
            text = BiStrings.doneBadge(language),
            icon = Icons.Filled.CheckCircle
        )
        LegendBadge(
            color = Color(0xFFFF6B35),
            text = BiStrings.playNowBadge(language),
            icon = Icons.Filled.PlayArrow
        )
        LegendBadge(
            color = SkyBluePrimary,
            text = BiStrings.unfinishedBadge(language),
            icon = Icons.Filled.Star
        )
        LegendBadge(
            color = CosmicViolet,
            text = BiStrings.hardShortBadge(language),
            icon = Icons.Filled.Bolt
        )
        LegendBadge(
            color = Color(0xFF7B8794),
            text = BiStrings.lockedLabel(language),
            icon = Icons.Filled.Lock
        )
    }
}

@Composable
private fun LegendBadge(
    color: Color,
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CandyWorldJumpBar(
    selectedWorldId: Int,
    highestUnlockedLevel: Int,
    language: AppLanguage,
    onJumpToWorld: (WorldInfo) -> Unit,
    onJumpToCurrent: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = true,
            onClick = onJumpToCurrent,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            },
            label = {
                Text(
                    text = BiStrings.jumpToCurrentLevel(language, highestUnlockedLevel),
                    fontWeight = FontWeight.ExtraBold
                )
            },
            colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = SunnyGold,
                selectedLabelColor = DeepNavyText,
                selectedLeadingIconColor = DeepNavyText
            ),
            modifier = Modifier.testTag("jump_to_current_level_chip")
        )

        ALL_WORLDS.forEach { world ->
            val isWorldUnlocked = highestUnlockedLevel >= world.startLevel
            FilterChip(
                selected = selectedWorldId == world.id,
                onClick = { onJumpToWorld(world) },
                label = {
                    Text(
                        text = "${world.id}. ${world.localizedName(language)} (${world.startLevel}–${world.endLevel})",
                        fontWeight = FontWeight.Bold
                    )
                },
                leadingIcon = if (!isWorldUnlocked) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = BiStrings.lockedLabel(language),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = world.accentColor,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                ),
                modifier = Modifier.testTag("world_tab_${world.id}")
            )
        }
    }
}

@Composable
fun CandyWorldSectionBanner(
    world: WorldInfo,
    completedCountInWorld: Int,
    isWorldUnlocked: Boolean,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(114.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_world_castle),
                contentDescription = world.localizedName(language),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                world.accentColor.copy(alpha = 0.92f),
                                world.accentColor.copy(alpha = 0.45f)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${world.id}. ${world.localizedName(language)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${world.localizedSubtitle(language)} • ${world.startLevel}–${world.endLevel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.94f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.95f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isWorldUnlocked) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = BiStrings.lockedLabel(language),
                                    tint = world.accentColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = "$completedCountInWorld/100 ★",
                                style = MaterialTheme.typography.labelLarge,
                                color = world.accentColor,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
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
}

@Composable
fun CandyLevelPathRow(
    level: Int,
    world: WorldInfo,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    isHard: Boolean,
    highestUnlockedLevel: Int,
    language: AppLanguage,
    tagPrefix: String,
    onSelectLevel: (Int) -> Unit
) {
    val rowHeight = 114.dp
    val nodeSize = if (isHard || isCurrent) 82.dp else 74.dp
    val density = LocalDensity.current

    val pulseScale = if (isCurrent && !isCompleted) {
        val infinite = rememberInfiniteTransition(label = "candy_pulse_$level")
        val s by infinite.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(850),
                repeatMode = RepeatMode.Reverse
            ),
            label = "candy_scale_$level"
        )
        s
    } else 1f

    val isFirstInWorld = level == world.startLevel
    val isLastInWorld = level == world.endLevel

    val stateDesc = when {
        isCompleted -> BiStrings.doneBadge(language)
        isCurrent -> BiStrings.playNowBadge(language)
        isUnlocked -> BiStrings.unfinishedBadge(language)
        else -> BiStrings.lockedLabel(language)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(rowHeight)
            .clipToBounds()
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { rowHeight.toPx() }
        val nodeSizePx = with(density) { nodeSize.toPx() }
        val maxAmplitudePx = ((widthPx - nodeSizePx - with(density) { 40.dp.toPx() }) / 2f)
            .coerceAtLeast(0f)
            .coerceAtMost(with(density) { 108.dp.toPx() })

        val centerX = widthPx / 2f
        val xCurr = centerX + candyWaveFraction(level) * maxAmplitudePx
        val xPrev = centerX + candyWaveFraction(level - 1) * maxAmplitudePx
        val xNext = centerX + candyWaveFraction(level + 1) * maxAmplitudePx

        val topSegmentUnlocked = level <= highestUnlockedLevel
        val bottomSegmentUnlocked = (level + 1) <= highestUnlockedLevel

        // Winding Candy Crush Road + Decorative Candy Dots
        Canvas(modifier = Modifier.fillMaxSize()) {
            val midY = heightPx / 2f
            val roadBorderWidth = 22.dp.toPx()
            val roadFillWidth = 13.dp.toPx()
            val dashEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)

            if (!isFirstInWorld) {
                val topPath = Path().apply {
                    moveTo(xPrev, -midY)
                    cubicTo(xPrev, 0f, xCurr, 0f, xCurr, midY)
                }
                drawPath(
                    path = topPath,
                    color = Color.White,
                    style = Stroke(width = roadBorderWidth, cap = StrokeCap.Round)
                )
                drawPath(
                    path = topPath,
                    color = if (topSegmentUnlocked) world.accentColor.copy(alpha = 0.85f) else Color(0xFFD5DCE4),
                    style = Stroke(
                        width = roadFillWidth,
                        cap = StrokeCap.Round,
                        pathEffect = if (topSegmentUnlocked) null else dashEffect
                    )
                )
            }

            if (!isLastInWorld) {
                val bottomPath = Path().apply {
                    moveTo(xCurr, midY)
                    cubicTo(xCurr, heightPx, xNext, heightPx, xNext, heightPx + midY)
                }
                drawPath(
                    path = bottomPath,
                    color = Color.White,
                    style = Stroke(width = roadBorderWidth, cap = StrokeCap.Round)
                )
                drawPath(
                    path = bottomPath,
                    color = if (bottomSegmentUnlocked) world.accentColor.copy(alpha = 0.85f) else Color(0xFFD5DCE4),
                    style = Stroke(
                        width = roadFillWidth,
                        cap = StrokeCap.Round,
                        pathEffect = if (bottomSegmentUnlocked) null else dashEffect
                    )
                )
            }

            // Playful candy sparkles on the opposite side of the wave
            if (level % 3 == 0) {
                val sideOffset = if (candyWaveFraction(level) >= 0f) -maxAmplitudePx * 0.72f else maxAmplitudePx * 0.72f
                val decoCenter = Offset((centerX + sideOffset).coerceIn(28f, widthPx - 28f), midY)
                drawCircle(
                    color = world.accentColor.copy(alpha = 0.16f),
                    radius = 14.dp.toPx(),
                    center = decoCenter
                )
                drawCircle(
                    color = SunnyGold.copy(alpha = 0.55f),
                    radius = 5.dp.toPx(),
                    center = decoCenter
                )
            }
        }

        // Candy Button Colors by State (Completed vs Current vs Unlocked-Unfinished vs Hard vs Locked)
        val topCandyColor: Color
        val bottomCandyColor: Color
        val lipColor: Color
        val ringColor: Color
        val numberColor: Color

        when {
            !isUnlocked && isHard -> {
                topCandyColor = Color(0xFFD7D2E8)
                bottomCandyColor = Color(0xFFB9B0D6)
                lipColor = Color(0xFF9388BA)
                ringColor = Color(0xFFEAE6F5)
                numberColor = Color(0xFF5D537B)
            }
            !isUnlocked -> {
                topCandyColor = Color(0xFFE5E9EF)
                bottomCandyColor = Color(0xFFCDD5DF)
                lipColor = Color(0xFFA7B2C0)
                ringColor = Color(0xFFF5F7FA)
                numberColor = Color(0xFF6B7785)
            }
            isCompleted && isHard -> {
                topCandyColor = Color(0xFF7B4DFF)
                bottomCandyColor = CosmicIndigo
                lipColor = Color(0xFF281A6B)
                ringColor = SunnyGold
                numberColor = Color.White
            }
            isCompleted -> {
                topCandyColor = Color(0xFF34D399)
                bottomCandyColor = SuccessGreen
                lipColor = Color(0xFF176B3A)
                ringColor = SunnyGold
                numberColor = Color.White
            }
            isCurrent -> {
                topCandyColor = Color(0xFFFF8A3D)
                bottomCandyColor = Color(0xFFFF5252)
                lipColor = Color(0xFFC42D2D)
                ringColor = Color.White
                numberColor = Color.White
            }
            isHard -> {
                topCandyColor = CosmicViolet
                bottomCandyColor = CosmicIndigo
                lipColor = Color(0xFF281A6B)
                ringColor = CosmicGold
                numberColor = CosmicGold
            }
            else -> {
                topCandyColor = Color(0xFF4FC3F7)
                bottomCandyColor = SkyBluePrimary
                lipColor = SkyBlueDark
                ringColor = Color.White
                numberColor = Color.White
            }
        }

        // Node X/Y centering
        val nodeLeftPx = (xCurr - nodeSizePx / 2f).roundToInt()
        val nodeTopPx = ((heightPx - nodeSizePx) / 2f - with(density) { 4.dp.toPx() }).roundToInt()

        Box(
            modifier = Modifier
                .offset { IntOffset(nodeLeftPx, nodeTopPx) }
                .size(nodeSize)
                .scale(pulseScale)
        ) {
            // Animated halo on Current Unfinished Level
            if (isCurrent && !isCompleted) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .offset(y = 2.dp)
                        .clip(CircleShape)
                        .background(SunnyGold.copy(alpha = 0.35f))
                )
            }

            // 3D Candy bottom lip shadow
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = 5.dp)
                    .clip(CircleShape)
                    .background(lipColor)
            )

            // Main Glossy Candy Disc
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(topCandyColor, bottomCandyColor)))
                    .border(3.dp, ringColor, CircleShape)
                    .clickable(enabled = isUnlocked) { onSelectLevel(level) }
                    .semantics {
                        contentDescription = "${BiStrings.levelLabel(language, level)}, $stateDesc"
                    }
                    .testTag("$tagPrefix$level"),
                contentAlignment = Alignment.Center
            ) {
                // Top glossy candy shine
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 5.dp)
                        .fillMaxWidth(0.64f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = if (isUnlocked) 0.36f else 0.25f))
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$level",
                        fontSize = if (level >= 100) 19.sp else 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = numberColor
                    )
                    when {
                        !isUnlocked -> Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = numberColor,
                            modifier = Modifier.size(14.dp)
                        )
                        isCompleted -> Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = SunnyGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        isHard -> Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = null,
                            tint = CosmicGold,
                            modifier = Modifier.size(15.dp)
                        )
                        isCurrent -> Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        else -> Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color.White, CircleShape)
                        )
                    }
                }
            }

            // Corner Finished Checkmark Badge OR Hard Challenge Bolt Badge
            if (isCompleted) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-2).dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.5.dp, SuccessGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = BiStrings.completedLabel(language),
                        tint = SuccessGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else if (isHard) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-2).dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(CosmicIndigo)
                        .border(1.5.dp, CosmicGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = BiStrings.hardChallengeBadge(language),
                        tint = CosmicGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Distinct Bottom Status Pill: "শেষ ✓" (Finished) vs "খেলো!" (Current) vs "বাকি" (Unfinished)
            if (isCompleted || isCurrent || isUnlocked) {
                val pillBg = when {
                    isCompleted -> SuccessGreen
                    isCurrent -> Color(0xFFFF5252)
                    else -> SkyBlueDark
                }
                val pillText = when {
                    isCompleted -> BiStrings.doneBadge(language)
                    isCurrent -> BiStrings.playNowBadge(language)
                    else -> BiStrings.unfinishedBadge(language)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = pillBg,
                    border = BorderStroke(1.5.dp, Color.White),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 11.dp)
                ) {
                    Text(
                        text = pillText,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
