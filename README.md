<div align="center">

# BugLens

**An Android app that uses a small on-device AI model to tell what kind of bug you have.**

</div>

## About

BugLens (project name: BugsDetection) is an Android app written in Java. You type or paste text, tap **Detect Bugs**, and the app predicts the bug type with a confidence percentage. The model is a TensorFlow Lite file bundled inside the app, so everything runs on the phone and no internet connection is needed.

## Bug types it detects

| Type | Meaning |
|---|---|
| Syntax | The code breaks the grammar rules of the language |
| Runtime | The error happens while the program is running |
| Compilation | The code fails to compile |
| Import | A module, package or library cannot be found |
| Index_Bounds | A position outside a list or array is accessed |

## How to use

1. Open the app. A splash screen shows for 2.5 seconds.
2. Pick a language (Java, Python or C++).
3. Paste an error message or a short description of the problem.
4. Tap **Detect Bugs** to see the predicted bug type and the confidence.

## How it works

The app turns the first 12 words of your text into numbers using a built-in vocabulary of 87 words. It feeds them to the TensorFlow Lite model, which scores the five bug types, and shows the highest one.

**Good to know:**
- The vocabulary is made of error-message words such as "index", "bounds", "semicolon" and "module". It works best with a short error message, not a whole source file.
- Words outside the vocabulary are treated as unknown, and only the first 12 words are read.
- The language you pick is shown in the result, but it does not change the prediction.

## Tech stack

| Area | Details |
|---|---|
| Language | Java 11 |
| Android | minSdk 23, targetSdk and compileSdk 35 |
| AI | TensorFlow Lite 2.14.0 |
| UI | AppCompat 1.7.0, XML layouts |
| Build | Android Gradle Plugin 8.6.1, Gradle wrapper 9.3.0 |

## Project files

| File | Purpose |
|---|---|
| `SplashActivity.java` | Splash screen, then opens the main screen |
| `MainActivity.java` | Main screen: language picker, text box, button and result |
| `BugDetector.java` | Loads the model and vocabulary, and predicts the bug type |
| `assets/buglens_model.tflite` | The AI model |
| `assets/buglens_vocab.json` | Word list the model understands |
| `assets/buglens_labels.json` | The five bug types and the maximum input length |

## Run it

1. Install Android Studio and open the project folder (the one that contains `settings.gradle`).
2. Wait for the Gradle sync to finish. The first sync needs internet.
3. Choose an emulator or a connected Android phone and press **Run**.

## Ideas for next steps

- Train on real code snippets, not only error messages
- Use the selected language as part of the prediction
- Show a short fix suggestion for each bug type
