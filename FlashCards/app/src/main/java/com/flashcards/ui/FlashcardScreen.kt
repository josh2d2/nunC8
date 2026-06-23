@file:OptIn(ExperimentalLayoutApi::class)

package com.flashcards.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flashcards.viewmodel.CardPhase
import com.flashcards.viewmodel.FlashcardViewModel
import com.flashcards.viewmodel.FlashcardViewModelFactory
import com.flashcards.viewmodel.SyllableTile

@Composable
fun FlashcardScreen() {
    val context = LocalContext.current
    val viewModel: FlashcardViewModel = viewModel(
        factory = FlashcardViewModelFactory(context.applicationContext as android.app.Application)
    )
    val card = viewModel.currentCard

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        ScoreBar(viewModel.score, viewModel.cardsStudied)

        Spacer(modifier = Modifier.height(32.dp))

        card?.let {
            when (viewModel.phase) {
                CardPhase.REVIEW -> {
                    FlashcardFace(viewModel)
                    Spacer(modifier = Modifier.height(32.dp))
                    ReviewControls(viewModel)
                }
                CardPhase.CHALLENGE -> {
                    ChallengeScreen(viewModel)
                }
                CardPhase.RESULT -> {
                    ResultScreen(viewModel)
                }
            }
        }
    }
}

@Composable
fun ScoreBar(score: Int, studied: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Score: $score",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Card #$studied",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun FlashcardFace(viewModel: FlashcardViewModel) {
    val card = viewModel.currentCard ?: return
    val revealed = viewModel.getRevealedText()
    val hidden = viewModel.getHiddenText()

    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(300),
        label = "cardScale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .scale(scale),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "SOUND IT OUT!",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = card.word.uppercase(),
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                SyllableDisplay(revealed, hidden)

                Spacer(modifier = Modifier.height(24.dp))

                if (viewModel.showDefinition) {
                    Text(
                        text = card.definition,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun SyllableDisplay(revealed: String, hidden: String) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (revealed.isNotEmpty()) {
            Text(
                text = revealed,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (revealed.isNotEmpty() && hidden.isNotEmpty()) {
            Text(
                text = " — ",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.outline
            )
        }
        if (hidden.isNotEmpty()) {
            Text(
                text = hidden,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun ReviewControls(viewModel: FlashcardViewModel) {
    val card = viewModel.currentCard ?: return
    val allRevealed = viewModel.revealedSyllables >= card.syllables.size

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = { viewModel.revealNextSyllable() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !allRevealed,
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = if (viewModel.revealedSyllables == 0) "Reveal 1st Syllable" else "Reveal Next Syllable",
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        OutlinedButton(
            onClick = { viewModel.revealAllSyllables() },
            modifier = Modifier.fillMaxWidth(),
            enabled = !allRevealed,
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Show All Syllables")
        }

        OutlinedButton(
            onClick = { viewModel.toggleDefinition() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(if (viewModel.showDefinition) "Hide Definition" else "Show Definition")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { viewModel.startChallenge() },
            modifier = Modifier.fillMaxWidth(),
            enabled = allRevealed,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text(
                text = if (allRevealed) "Start Spelling Challenge" else "Reveal all syllables first",
                modifier = Modifier.padding(vertical = 8.dp),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun ChallengeScreen(viewModel: FlashcardViewModel) {
    val card = viewModel.currentCard ?: return
    val availableOptions = viewModel.challengeOptions.filter { it !in viewModel.selectedTiles }

    LaunchedEffect(viewModel.lastWrongTileId, viewModel.lastCorrectTileId) {
        if (viewModel.lastWrongTileId != -1 || viewModel.lastCorrectTileId != -1) {
            kotlinx.coroutines.delay(300)
            viewModel.clearTileFeedback()
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Spell it out!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )

            Text(
                text = "Tap the syllables in order",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
            )

            // Build sequence display
            BuildSequenceDisplay(viewModel)

            // Mistakes indicator
            if (viewModel.challengeMistakes > 0) {
                Text(
                    text = "Mistakes: ${viewModel.challengeMistakes}",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Options grid
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                maxItemsInEachRow = 4
            ) {
                availableOptions.forEach { tile ->
                    SyllableOptionButton(
                        tile = tile,
                        isWrong = tile.id == viewModel.lastWrongTileId,
                        onClick = { viewModel.selectChallengeTile(tile) }
                    )
                }
            }
        }
    }
}

@Composable
fun SyllableOptionButton(tile: SyllableTile, isWrong: Boolean, onClick: () -> Unit) {
    val containerColor by animateColorAsState(
        targetValue = if (isWrong) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        animationSpec = tween(150),
        label = "tileColor"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isWrong) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary,
        animationSpec = tween(150),
        label = "tileContentColor"
    )

    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Text(
            text = tile.text,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun BuildSequenceDisplay(viewModel: FlashcardViewModel) {
    val card = viewModel.currentCard ?: return
    val total = card.syllables.size
    val lastCorrectIndex = viewModel.selectedTiles.size - 1

    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until total) {
            if (i < viewModel.selectedTiles.size) {
                val isNewest = i == lastCorrectIndex && viewModel.lastCorrectTileId != -1
                val bgColor by animateColorAsState(
                    targetValue = if (isNewest) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    animationSpec = tween(200),
                    label = "seqColor"
                )
                val fgColor by animateColorAsState(
                    targetValue = if (isNewest) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimary,
                    animationSpec = tween(200),
                    label = "seqFgColor"
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = bgColor,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Text(
                        text = viewModel.selectedTiles[i].text,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        color = fgColor,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    modifier = Modifier.padding(4.dp)
                ) {
                    Text(
                        text = "?",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outline,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
fun ResultScreen(viewModel: FlashcardViewModel) {
    val failed = viewModel.challengeMistakes >= 3 && viewModel.challengeScore == 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (failed) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = when {
                    failed -> "Keep practicing!"
                    viewModel.challengeMistakes == 0 -> "Perfect!"
                    else -> "Good job!"
                },
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = if (failed) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (failed) {
                val card = viewModel.currentCard
                if (card != null) {
                    Text(
                        text = card.syllables.joinToString("-"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Text(
                text = if (failed) "0 points" else "+${viewModel.challengeScore} points",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )

            if (viewModel.challengeMistakes > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${viewModel.challengeMistakes} mistake${if (viewModel.challengeMistakes == 1) "" else "s"}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (failed) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { viewModel.nextCardFromResult() },
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Next Card →",
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
