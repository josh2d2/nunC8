package com.flashcards.ui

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
import com.flashcards.viewmodel.FlashcardViewModel
import com.flashcards.viewmodel.FlashcardViewModelFactory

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
            FlashcardFace(viewModel)

            Spacer(modifier = Modifier.height(32.dp))

            ControlButtons(viewModel)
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
fun ControlButtons(viewModel: FlashcardViewModel) {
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
            onClick = { viewModel.drawNextCard() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text(
                text = "Next Card →",
                modifier = Modifier.padding(vertical = 8.dp),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}
