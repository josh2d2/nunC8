# Syllable Flash Cards

A simple Android flashcard game for 2nd-grade vocabulary, emphasizing syllabic phonetic reading of longer words.

## Features

- **20 vocabulary words** with hand-segmented syllables (editable JSON)
- **Tap-to-reveal syllables** — build the word one chunk at a time
- **Score system** — earn points for revealing syllables and definitions
- **Shuffle & repeat** — cards are shuffled; deck auto-refills when empty
- **Jetpack Compose** modern UI with smooth animations

## Project Structure

```
FlashCards/
├── app/src/main/
│   ├── assets/vocabulary.json          ← Edit this to add/change words
│   ├── java/com/flashcards/
│   │   ├── MainActivity.kt
│   │   ├── data/Flashcard.kt
│   │   ├── data/VocabularyRepository.kt
│   │   ├── ui/FlashcardScreen.kt
│   │   └── viewmodel/FlashcardViewModel.kt
│   └── res/...
├── build.gradle.kts
└── settings.gradle.kts
```

## Editing Vocabulary

Open `app/src/main/assets/vocabulary.json` and add objects like:

```json
{
  "word": "banana",
  "syllables": ["ba", "na", "na"],
  "definition": "A long yellow fruit."
}
```

## Building

1. Open the `FlashCards/` folder in **Android Studio Hedgehog (2023.1.1)** or newer.
2. Let Gradle sync (Studio will generate the wrapper on first open).
3. Run on an emulator or device with API 26+.

Or from command line (if you have Gradle installed):

```bash
cd FlashCards
gradle wrapper
./gradlew assembleDebug
```

## Gameplay

- Tap **Reveal Next Syllable** to uncover the word chunk by chunk.
- Tap **Show All Syllables** if you're stuck.
- Tap **Show Definition** to see what the word means.
- Tap **Next Card** to move on.
