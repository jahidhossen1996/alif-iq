package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.ALL_WORLDS
import com.example.model.AppLanguage
import com.example.model.BiStrings
import com.example.model.WorldInfo
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldLight
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun FlyingAirplaneLevelHeader(
    level: Int,
    world: WorldInfo,
    isHardChallenge: Boolean,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "airplane_sky")
    val flightProgress by infiniteTransition.animateFloat(
        initialValue = -0.15f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "plane_x"
    )
    val bobOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "plane_bob"
    )

    val skyBrush = if (isHardChallenge) {
        Brush.horizontalGradient(listOf(CosmicIndigo, CosmicViolet))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFF4FC3F7), SkyBluePrimary))
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 4.dp,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .background(skyBrush)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Animated Airplane Sky Track above Level Number
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
            ) {
                val trackWidthPx = constraints.maxWidth.toFloat()
                // Decorative clouds
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cloudColor = Color.White.copy(alpha = if (isHardChallenge) 0.2f else 0.7f)
                    drawCircle(cloudColor, radius = 16f, center = Offset(size.width * 0.16f, 22f))
                    drawCircle(cloudColor, radius = 21f, center = Offset(size.width * 0.21f, 18f))
                    drawCircle(cloudColor, radius = 15f, center = Offset(size.width * 0.26f, 23f))

                    drawCircle(cloudColor, radius = 14f, center = Offset(size.width * 0.72f, 20f))
                    drawCircle(cloudColor, radius = 20f, center = Offset(size.width * 0.77f, 16f))
                    drawCircle(cloudColor, radius = 14f, center = Offset(size.width * 0.82f, 21f))

                    // Dashed sky trail behind airplane
                    val planeX = trackWidthPx * flightProgress
                    val planeY = 21f + sin(bobOffset) * 5f
                    for (step in 1..6) {
                        val trailX = planeX - step * 22f
                        if (trailX > 0f && trailX < size.width) {
                            drawCircle(
                                color = Color.White.copy(alpha = (0.7f - step * 0.1f).coerceAtLeast(0.1f)),
                                radius = (5f - step * 0.5f).coerceAtLeast(2f),
                                center = Offset(trailX, planeY)
                            )
                        }
                    }
                }

                val planeXOffset = (trackWidthPx * flightProgress).roundToInt() - 28
                val planeYOffset = (sin(bobOffset) * 6f).roundToInt()
                Icon(
                    imageVector = Icons.Filled.AirplanemodeActive,
                    contentDescription = "Flying airplane",
                    tint = if (isHardChallenge) CosmicGold else Color(0xFFFFE066),
                    modifier = Modifier
                        .size(34.dp)
                        .offset { IntOffset(planeXOffset, planeYOffset) }
                        .rotate(90f)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Level Number & World Badge directly below airplane
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isHardChallenge) CosmicGold else SunnyGold,
                    modifier = Modifier.testTag("quiz_level_badge")
                ) {
                    Text(
                        text = BiStrings.levelLabel(language, level),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1D2939),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = world.localizedName(language),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedStarCounterPill(
    stars: Int,
    bounceTrigger: Boolean,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (bounceTrigger) 1.18f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 350f),
        label = "star_scale"
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .testTag("star_counter_pill"),
        shape = RoundedCornerShape(50),
        color = SunnyGoldLight,
        border = androidx.compose.foundation.BorderStroke(2.dp, SunnyGold)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = BiStrings.starsLabel(language),
                tint = SunnyGold,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$stars",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF5D4000)
            )
        }
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val startPhase: Float
)

@Composable
fun ConfettiBurstOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    val particles = remember {
        val colors = listOf(SunnyGold, CoralAccent, MintGreen, SkyBluePrimary, Color(0xFFAB47BC))
        val rng = Random(77)
        List(44) {
            ConfettiParticle(
                xFraction = rng.nextFloat(),
                speed = 0.7f + rng.nextFloat() * 0.7f,
                size = 10f + rng.nextFloat() * 12f,
                color = colors[it % colors.size],
                startPhase = rng.nextFloat()
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_fall"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEachIndexed { idx, p ->
            val yFrac = (p.startPhase + progress * p.speed) % 1f
            val x = p.xFraction * size.width + sin((yFrac * 10f + idx).toDouble()).toFloat() * 18f
            val y = yFrac * size.height
            rotate(degrees = (progress * 360f + idx * 35f), pivot = Offset(x, y)) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(x - p.size / 2f, y - p.size / 2f),
                    size = Size(p.size, p.size * 0.65f)
                )
            }
        }
    }
}

@Composable
fun AnimatedMascotCard(
    greeting: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mascot_bounce")
    val dy by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascot_dy"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_mascot_alif),
                contentDescription = "Alif Mascot",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(76.dp)
                    .offset(y = dy.dp)
                    .clip(CircleShape)
                    .border(3.dp, SunnyGold, CircleShape)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SkyBlueLight
                ) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = SkyBlueDark,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WorldUnlockDialog(
    worldId: Int?,
    completedAll500: Boolean,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    if (worldId == null && !completedAll500) return
    val unlockedWorld = worldId?.let { id -> ALL_WORLDS.firstOrNull { it.id == id } }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_world_castle),
                    contentDescription = "World Unlocked",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
                Spacer(modifier = Modifier.height(16.dp))
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = SunnyGold,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (completedAll500) {
                        if (language == AppLanguage.BANGLA) "অভিনন্দন! তুমি সব ৫০০ ধাপ জয় করেছ!" else "Grand Champion! All 500 Levels Complete!"
                    } else {
                        BiStrings.worldUnlockedTitle(language)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    color = SkyBlueDark
                )
                if (unlockedWorld != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${unlockedWorld.localizedName(language)} — ${unlockedWorld.localizedSubtitle(language)}",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        color = unlockedWorld.accentColor
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(18.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.BANGLA) "দারুণ! চলো এগিয়ে যাই" else "Awesome! Let's Go!",
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }
        }
    }
}

@Composable
fun PlayBreakReminderDialog(
    visible: Boolean,
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    if (!visible) return
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBF2))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mascot_alif),
                    contentDescription = "Alif Break Reminder",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .border(4.dp, MintGreen, CircleShape)
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = BiStrings.breakTitle(language),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MintGreen,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = BiStrings.breakMessage(language),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
                ) {
                    Text(
                        text = BiStrings.breakResume(language),
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }
        }
    }
}
