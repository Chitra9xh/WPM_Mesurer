# Typing Speed Tester (Monkeytype // GitHub Style)

An Android application designed to test and track your typing speed with a sleek, minimalist UI inspired by Monkeytype and GitHub's dark theme.

## 🚀 Features

### 1. Dynamic Typing Environment
*   **Random Text Prompts**: A diverse library of coding quotes and technical sentences.
*   **Short vs. Long Modes**: Toggle between quick snippets and challenging paragraphs using the "Short/Long" button.
*   **Live Feedback**: The text changes color in real-time as you type:
    *   **Light Gray**: Correct characters.
    *   **Red**: Typos/Errors.
    *   **Dark Gray**: Upcoming text.

### 2. Performance Analytics
*   **WPM Calculator**: Real-time Words Per Minute (WPM) calculation using the formula: `(Correct Characters / 5) / Time Elapsed`.
*   **Accuracy Score**: Live percentage tracking of correct vs. total keystrokes.
*   **Live WPM Graph**: A custom-drawn line chart that visualizes your speed stability over the course of the test.

### 3. Progress Tracking
*   **Recent History**: Stores and displays your last 3 test results.
*   **Top Scores**: Maintains a "Hall of Fame" for your top 5 best performances.
*   **Persistence**: All scores are saved locally using `SharedPreferences`, so your progress is never lost.

### 4. Daily Engagement
*   **Daily Reminders**: Automated notifications to keep you practicing.
*   **Boot Persistence**: Reminders are automatically rescheduled if you restart your device.

---

## 🛠 Implementation Details

### Core Logic (`MainActivity.java`)
*   **Test Lifecycle**: The test triggers on the first character input and stops automatically when the prompt is completed perfectly.
*   **Stat Updates**: A `TextWatcher` listens for every keystroke to update WPM and Accuracy instantly.
*   **Data Recording**: Every 1 second, the current WPM is captured and pushed to the graph.

### Live Graphing (`GraphView.java`)
*   **Custom Rendering**: A specialized Android `View` that uses `Canvas` and `Paint` APIs to draw a smooth line graph.
*   **Dynamic Scaling**: The graph automatically scales its Y-axis based on your peak speed to ensure visual clarity.

### Background Tasks & Notifications (`ReminderReceiver.java`)
*   **AlarmManager**: Uses the system alarm service to trigger notifications at 10:00 AM daily without consuming battery in the background.
*   **Notification Channels**: Implements modern Android notification channels for user control.
*   **Permissions**: Handles the runtime `POST_NOTIFICATIONS` permission introduced in Android 13 (API 33).

---

## 🔔 Enabling Notifications

To ensure you receive daily practice reminders:

1.  **First Launch**: The app will prompt you for "Notification Permission" on the first run (Android 13+). Click **Allow**.
2.  **Scheduling**: The app automatically schedules a reminder for **10:00 AM** every day.
3.  **Manual Check**: If you missed the prompt, you can enable them in:
    *   `Settings > Apps > WPM > Notifications > Allow Notifications`.
4.  **How it works**: The `ReminderReceiver` class waits for a signal from the `AlarmManager`. When triggered, it builds a notification using `NotificationCompat` and sends it to the system tray.

---

## 🎨 UI Theme (GitHub Dark)
*   **Background**: `#0d1117` (Deep Dark)
*   **Surface**: `#161b22` (Graph/Button background)
*   **Text Primary**: `#c9d1d9` (GitHub Light Gray)
*   **Errors**: `#f85149` (GitHub Red)
*   **Font**: `monospace` used throughout for a consistent developer feel.

---

## 📝 How to Use
1.  Launch the app.
2.  Read the prompt in the center of the screen.
3.  Start typing in the "Start typing..." box.
4.  Watch your WPM and Graph update live.
5.  Complete the text to save your score.
6.  Use **Reset** to retry or **Next** for a new sentence.
