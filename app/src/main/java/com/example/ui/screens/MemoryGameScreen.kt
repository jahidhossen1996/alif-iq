package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.EmojiNature
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AppLanguage
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.EnglishColor
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenBg
import com.example.ui.theme.SunnyGold
import kotlinx.coroutines.delay

private data class MemoryItem(
    val pairId: Int,
    val labelEn: String,
    val labelBn: String,
    val icon: ImageVector,
    val tint: Color
)

private data class MemoryCardState(
    val uid: Int,
    val item: MemoryItem,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

private val MEMORY_POOL = listOf(
    MemoryItem(1, "Sun", "সূর্য", Icons.Filled.Brightness5, SunnyGold),
    MemoryItem(2, "Star", "তারা", Icons.Filled.Star, Color(0xFFFF8F00)),
    MemoryItem(3, "Flower", "ফুল", Icons.Filled.LocalFlorist, CoralAccent),
    MemoryItem(4, "Heart", "হৃদয়", Icons.Filled.Favorite, Color(0xFFE91E63)),
    MemoryItem(5, "Book", "বই", Icons.AutoMirrored.Filled.MenuBook, SkyBluePrimary),
    MemoryItem(6, "Cat", "বিড়াল", Icons.Filled.Pets, EnglishColor),
    MemoryItem(7, "Leaf", "পাতা", Icons.Filled.EmojiNature, MintGreen),
    MemoryItem(8, "Rocket", "রকেট", Icons.Filled.RocketLaunch, Color(0xFF3949AB))
)

@Composable
fun MemoryGameScreen(
    language: AppLanguage,
    onWinGame: () -> Unit,
    onBack: () -> Unit
) {
    var pairCount by remember { mutableIntStateOf(4) }
    var gameNonce by remember { mutableIntStateOf(0) }
    var cards by remember(pairCount, gameNonce) {
        val chosen = MEMORY_POOL.take(pairCount)
        val deck = (chosen + chosen)
            .shuffled()
            .mapIndexed { idx, item -> MemoryCardState(uid = idx, item = item) }
        mutableStateOf(deck)
    }
    var selectedIndices by remember(pairCount, gameNonce) { mutableStateOf<List<Int>>(emptyList()) }
    var moves by remember(pairCount, gameNonce) { mutableIntStateOf(0) }
    var isBusy by remember(pairCount, gameNonce) { mutableStateOf(false) }

    val allMatched = cards.isNotEmpty() && cards.all { it.isMatched }

    LaunchedEffect(allMatched) {
        if (allMatched) {
            onWinGame()
        }
    }

    LaunchedEffect(selectedIndices) {
        if (selectedIndices.size == 2) {
            isBusy = true
            val firstIdx = selectedIndices[0]
            val secondIdx = selectedIndices[1]
            val first = cards[firstIdx]
            val second = cards[secondIdx]
            moves++
            if (first.item.pairId == second.item.pairId) {
                cards = cards.mapIndexed { idx, c ->
                    if (idx == firstIdx || idx == secondIdx) c.copy(isMatched = true) else c
                }
                selectedIndices = emptyList()
                isBusy = false
            } else {
                delay(750L)
                cards = cards.mapIndexed { idx, c ->
                    if (idx == firstIdx || idx == secondIdx) c.copy(isFaceUp = false) else c
                }
                selectedIndices = emptyList()
                isBusy = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("memory_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = if (language == AppLanguage.BANGLA) "মেমোরি ম্যাচ" else "Memory Match",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = SkyBlueDark
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = SkyBlueLight
                ) {
                    Text(
                        text = if (language == AppLanguage.BANGLA) "চাল: $moves" else "Moves: $moves",
                        style = MaterialTheme.typography.labelLarge,
                        color = SkyBlueDark,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Difficulty pair selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(4, 6, 8).forEach { count ->
                    FilterChip(
                        selected = pairCount == count,
                        onClick = { pairCount = count },
                        label = {
                            Text(
                                text = if (language == AppLanguage.BANGLA) "${count * 2} কার্ড" else "${count * 2} Cards",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val columns = if (pairCount <= 4) 2 else if (pairCount == 6) 3 else 4

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(cards, key = { _, c -> c.uid }) { idx, card ->
                    val revealed = card.isFaceUp || card.isMatched
                    Surface(
                        modifier = Modifier
                            .aspectRatio(0.95f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(enabled = !isBusy && !revealed) {
                                cards = cards.mapIndexed { i, c ->
                                    if (i == idx) c.copy(isFaceUp = true) else c
                                }
                                selectedIndices = selectedIndices + idx
                            }
                            .testTag("memory_card_$idx"),
                        shape = RoundedCornerShape(20.dp),
                        color = when {
                            card.isMatched -> SuccessGreenBg
                            revealed -> Color.White
                            else -> SkyBluePrimary
                        },
                        border = BorderStroke(
                            2.5.dp,
                            when {
                                card.isMatched -> SuccessGreen
                                revealed -> card.item.tint
                                else -> SkyBlueDark
                            }
                        ),
                        shadowElevation = 3.dp
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (revealed) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = card.item.icon,
                                        contentDescription = card.item.labelEn,
                                        tint = card.item.tint,
                                        modifier = Modifier.size(38.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (language == AppLanguage.BANGLA) card.item.labelBn else card.item.labelEn,
                                        style = MaterialTheme.typography.labelLarge,
                                        textAlign = TextAlign.Center,
                                        color = SkyBlueDark
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.QuestionMark,
                                    contentDescription = "Hidden card",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (allMatched) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SuccessGreenBg,
                    border = BorderStroke(2.dp, SuccessGreen),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == AppLanguage.BANGLA) {
                                "শাবাশ! $moves চালে সব জোড়া মিলিয়েছ!"
                            } else {
                                "Awesome! Matched all pairs in $moves moves!"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { gameNonce++ },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (language == AppLanguage.BANGLA) "আবার খেলো" else "Play Again",
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        ConfettiBurstOverlay(visible = allMatched)
    }
}
