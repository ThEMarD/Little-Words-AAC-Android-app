# Learning Words

Learning Words is a calm, picture-based AAC (augmentative and alternative communication) app for Android. Children and other people who need help to communicate can tap picture cards to build a sentence and hear it spoken out loud.

The app works fully on the device. It has no accounts, no ads, and no internet access.

## Features

- **Built-in board**: 160 picture words and 22 quick phrases in 9 categories:
  Full board, Core words, Quick phrases, Needs, Feelings, People & pets,
  Food & drink, Play, and Routines.
- **Sentence building**: Tap cards to add words to a sentence. Tap a word in the
  sentence to remove it. Use Backspace, Clear, and Speak. Quick phrases speak as
  soon as they are tapped.
- **Undo and recent sentences**: Tap Undo to bring back the last change to the
  sentence. Tap Recent to pick one of the last 5 spoken sentences and say it
  again.
- **My words**: Add your own words and phrases in the Grown-ups area. Choose an
  emoji or a photo from the device. Set the spoken text and choose whether the
  word speaks at once or joins a sentence.
- **Voice and board settings**: Change speech speed and pitch, choose an English
  text-to-speech voice, turn on "Speak each word as it is tapped", or use
  bigger buttons. A test voice button reads a short sample.
- **Board words**: Hide built-in categories or single words in Grown-ups so the
  board only shows what your child needs. Hidden items are kept in backups.
- **My categories**: Make your own categories like School or Family and move words
  into them. Rename a category or use the arrows to change its order on the
  board. Removing a category sends its words back to their old categories.
  Custom categories and moved words are kept in backups.
- **Grown-ups gate**: Settings open after a simple addition question, so young
  children do not change the setup by accident.
- **Tablets**: The "Full board view" button shows every word and phrase on one
  screen in landscape and portrait. The button is shown only on tablet screens.
- **Flexible layouts**: The board adapts to phones, tablets, landscape phones,
  and split-screen panes. A thin scroll bar on the right side shows when there
  are more cards below.
- **Privacy**: All words, settings, and photos stay on the device. The app does
  not request the internet permission.

## Requirements

- An Android device with Android 8.0 (API 26) or newer and an installed
  text-to-speech engine with an English voice.
- To build from source: JDK 17 and the Android SDK with Platform 36. The Gradle
  wrapper (Gradle 8.11.1) is included.

## Build and run

Build the debug APK:

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Install it on a connected device or emulator:

```bash
./gradlew installDebug
```

You can also install the APK directly with adb:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

To build from the command line, set `ANDROID_HOME` to your Android SDK path, or
add a `local.properties` file with `sdk.dir=/path/to/Android/Sdk`. You can also
open the project in Android Studio and run the `app` configuration.

## Signed release build

A release build is signed so Android treats new versions as updates of the same app. This keeps the family's words, photos, and settings when they update. The signing key is private. Do not commit it or share it.

1. Create the keystore once and keep a safe backup of it:

```bash
keytool -genkeypair -keystore keystore/little-words-release.jks -alias little-words -keyalg RSA -keysize 2048 -validity 10000
```

2. Create `keystore.properties` in the project root with the store file path and passwords:

```properties
storeFile=keystore/little-words-release.jks
storePassword=your-store-password
keyAlias=little-words
keyPassword=your-key-password
```

`keystore.properties` and the `keystore` folder are ignored by git.

3. Build the signed APK:

```bash
./gradlew assembleRelease
```

The APK is written to `app/build/outputs/apk/release/app-release.apk`.

4. For each update, increase `versionCode` in `app/build.gradle.kts` and build with the same keystore. Install the new APK over the old app to keep its data. Do not change `applicationId`. If you lose the keystore, you cannot update an installed copy of the app.

The debug build uses a different key. Uninstall the debug app before you install the release app for the first time. This removes debug app data.

## How to use

1. On the first launch, read the welcome screen and tap **Start talking**.
2. Pick a category at the top of the board and tap picture cards to build a
   sentence.
3. Tap a word in the sentence to remove it, or use **Backspace**, **Clear**,
   **Speak**, and **Stop**.
4. Tap **Grown-ups** in the top bar and answer the addition question to open the
   parent settings. There you can manage **My words** and change the voice and
   board options.
5. On a tablet, tap **Full board view** in the top bar to show all cards on one
   screen. Tap it again to go back to the category board.

## Project structure

```
app/src/main/java/com/littlewords/aac/
  MainActivity.kt          Android entry point
  MainViewModel.kt         App state, settings, sentence, and custom words
  data/
    AppRepository.kt       Local storage for settings, custom words, and photos
    BoardContent.kt        Built-in categories, words, and phrases
    Models.kt              Data classes and enums
  speech/
    SpeechController.kt    Android TextToSpeech engine wrapper
  ui/
    AacApp.kt              Root navigation, pane tracking, and screen sizing
    BoardScreen.kt         Main board, sentence bar, tablet full board view
    WelcomeScreen.kt       First-launch welcome screen
    ParentZoneScreen.kt    Grown-ups gate, My words, voice and board settings
    WordEditorSheet.kt     Add and edit custom word dialog
    Components.kt          Shared UI pieces
    Theme.kt               Colors, typography, and card palettes
app/src/main/res/          App resources, icons, themes, and Nunito fonts
licenses/Nunito-OFL.txt    License for the Nunito font
LICENSE                    GNU General Public License v3.0
```

## Data and privacy

- Settings and custom words are stored in the app's private storage
  (`SharedPreferences` file `little_words`).
- Custom photos are scaled down, compressed, and saved in the app's private
  `word_photos` folder.
- The app has no network permission. Uninstalling the app removes its stored
  words, settings, and photos. Grown-ups shows a reminder to save a backup when
  no backup has been saved yet or the last one is more than 30 days old. The
  Backup card can save a backup file in the Downloads folder with one tap, or
  let you choose another folder. On first run, the board shows a short tip
  about saving a backup until you tap Got it or save a backup.

## Fonts

Learning Words uses the Nunito font family. Nunito is licensed under the SIL Open
Font License 1.1. See `licenses/Nunito-OFL.txt` for the full text.

## License

Copyright (C) 2026 Marc Bourgoin

Learning Words is free software, released under the GNU General Public License,
version 3. You can run, study, share, and modify it.

This program comes with no warranty. See `LICENSE` for the full license text.
