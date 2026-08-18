===========================================================
PROJECT EXPENSE TRACKER - ADMIN APP (NATIVE ANDROID)
Coursework: COMP1786 - Mobile Application Development
===========================================================

1. TECHNICAL STACK:
-------------------
- Language: Java
- IDE: Android Studio (Ladybug or newer recommended)
- SDK: Min SDK 24, Target SDK 34
- Database: SQLite (Local storage)
- Cloud: Firebase Firestore (Remote synchronization)
- Architecture: Repository Pattern & Singleton DatabaseHelper

2. PREREQUISITES:
-----------------
- Android Studio installed on your machine.
- Java Development Kit (JDK) 17 or newer.
- An Android Emulator or physical device (API 24+).

3. INSTALLATION & SETUP:
------------------------
- Unzip the source code folder.
- Open Android Studio and select "Open" -> Navigate to the 'AdminApp' folder.
- Wait for Gradle to finish syncing the project.
- IMPORTANT: Ensure the 'google-services.json' file is present in the 'app/' directory for Firebase connectivity.

4. HOW TO RUN:
--------------
- Select your target device (Emulator or Physical Device).
- Click the 'Run' button (Green play icon) or press Shift + F10.
- Once the app is installed, you can start adding projects.

5. KEY FEATURES TO TEST:
------------------------
- Add Project: Test the validation and the Confirmation Dialog.
- Search: Use the search bar to filter projects by name or status.
- Sync: Tap the Cloud icon in the toolbar to perform a Two-Way Sync with Firebase.
- Manage Expenses: Click on a project to view and manage its linked expenses.