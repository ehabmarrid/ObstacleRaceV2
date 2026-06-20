# Obstacle Race HW

An upgraded Android/Kotlin obstacle racing game featuring multiple modes, sensor controls, and high scores.

## Game Rules

- The road now has **five lanes**.
- The player car can move left and right.
- Obstacles and coins move toward the player at a constant speed.
- Collecting coins increases your score.
- A crash plays an alert sound, vibrates the phone, and removes one life.
- The player starts with 3 lives.
- An **odometer** tracks the distance traveled.
- The game is endless until all lives are gone.

## Control Modes
- **Button Mode**: Move the car using on-screen buttons. Supports Slow and Fast modes.
- **Sensor Mode**: Move the car by tilting the device left or right. 
  - **Bonus**: Tilt the device forward or backward to dynamically adjust the speed of the game!

## High Scores
- After losing all lives, your score and location are recorded.
- View the top 10 scores on the High Scores screen.
- Select a score to see the location mapped using Glide.

## What The Project Uses (Part 1 & 2)

- Kotlin & Gradle Configuration
- App Icons
- Multiple Activities (`AppCompatActivity`)
- Fragments & Fragment Transactions
- Interfaces & Callbacks
- Shared Preferences (storing High Scores)
- JSON Serialization with Gson
- Application Context
- Singleton Design Pattern (`ScoreManager`, `SignalManager`, `ImageLoader`)
- Sensor Manager (Accelerometer)
- Glide for External Image Loading
- Signal Manager (Vibrations, Toasts, Sounds)
- UI Components: `GridLayout`, `LinearLayout`, `FrameLayout`, `ScrollView`

## Main Files

- `MainActivity.kt` - Main menu for selecting modes and viewing scores
- `GameActivity.kt` - Core game loop, UI rendering, and sensor controls
- `HighScoresActivity.kt` - Displays top scores and their map locations
- `ScoresListFragment.kt` - Fragment listing the top 10 scores
- `MapFragment.kt` - Fragment loading map images via Glide
- `RaceGame.kt` - Core game logic
- `ScoreManager.kt`, `SignalManager.kt`, `ImageLoader.kt` - Singleton managers

## Run

Open the project in Android Studio and run the `app` configuration.

You can also build from the terminal:

```bash
./gradlew :app:assembleDebug
```
