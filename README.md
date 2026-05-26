# Obstacle Race HW

Simple Android/Kotlin obstacle racing game for homework.

## Game Rules

- The road has three lanes.
- The player car can move left and right.
- Obstacles move toward the player at a constant speed.
- A crash shows a Toast message, vibrates the phone, and removes one life.
- The player starts with 3 lives.
- The game is endless until all lives are gone.

## What The Project Uses

- Kotlin
- Multiple Activities
- Intents and extras
- Data model classes
- Business logic separated from the Activity
- Companion objects
- Handler + Runnable timer
- TextViews, ImageViews, Buttons
- RelativeLayout and LinearLayout
- Resource files: strings, colors, dimens, drawables
- Hebrew strings
- Day and night color resources

## Main Files

- `MainActivity.kt` - start screen
- `GameActivity.kt` - game screen and timer
- `GameOverActivity.kt` - final score screen
- `RaceGame.kt` - game logic
- `RaceModels.kt` - data model classes

## Run

Open the project in Android Studio and run the `app` configuration.

You can also build from the terminal:

```bash
./gradlew :app:assembleDebug
```
