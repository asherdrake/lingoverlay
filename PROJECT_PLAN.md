# MVP Roadmap: Lingoverlay

This document outlines the phased development of the Lingoverlay MVP. The goal is to achieve a "Frictionless Loop" where a user can identify and track Tagalog word familiarity over any Android app without copy-pasting.

## Phase 1: The Foundation (Project Skeleton & Permissions)
**Goal:** A running Android 17 app that can successfully request the "System Overlay" and "Media Projection" permissions.

* [ ] **1.1 Project Scaffolding:** * Initialize Gradle (Kotlin DSL) targeting API 36.
    * Set up `MainActivity` with a "Check Permissions" UI in Compose.
* [ ] **1.2 Permission Management:** * Implement logic to check and request `SYSTEM_ALERT_WINDOW`.
    * Implement logic to request `MEDIA_PROJECTION` (Screen Capture).
    * Implement Notification permission (required for Foreground Services).
* [ ] **1.3 Service Lifecycle:** * Create `OverlayService.kt` as a Foreground Service.
    * Ensure the service stays alive and displays a persistent notification.

## Phase 2: The Vision Engine (Capture & OCR)
**Goal:** Prove the app can "read" the screen and extract text locations.

* [ ] **2.1 Media Projection Capture:** * Set up a `VirtualDisplay` to stream screen contents to an `ImageReader`.
    * Implement a "Snapshot" function to grab a single `Bitmap` from the stream.
* [ ] **2.2 ML Kit Integration:** * Add Google ML Kit Text Recognition v2 dependencies.
    * Create a `VisionProcessor` class to process Bitmaps.
* [ ] **2.3 Extraction Logic:** * Identify words and their exact bounding box coordinates (`Rect`).
    * Log detected words to `Logcat` for verification.

## Phase 3: The Memory (Room Database)
**Goal:** Persistently store and retrieve word familiarity levels.

* [ ] **3.1 Schema Design:** * Create `WordEntry` entity: `word` (Primary Key), `familiarityScore` (Int 1-5).
* [ ] **3.2 DAO & Repository:** * Implement basic CRUD operations (Insert, Query, Update).
    * Add a helper function to query a list of words simultaneously.
* [ ] **3.3 Pre-seed Data:** * Create a few test entries (e.g., "salamat": 5, "kamusta": 3) to test highlighting later.

## Phase 4: The Overlay UI (Interaction)
**Goal:** Draw the highlights on the screen and allow user interaction.

* [ ] **4.1 WindowManager Implementation:** * Add a full-screen transparent `ComposeView` to the `WindowManager`.
* [ ] **4.2 Highlight Rendering:** * Draw semi-transparent colored rectangles over detected Tagalog words.
    * **Logic:** Green (5) to Red (1). Non-tracked words remain transparent.
* [ ] **4.3 Familiarity Popup:** * Implement a clickable trigger on each highlight.
    * Show a small Jetpack Compose popup with a 1-5 slider to update the score.

## Phase 5: MVP Polish & Optimization
**Goal:** Fix the "Small Things" that break the experience.

* [ ] **5.1 Coordinate Mapping:** * Scale OCR bounding boxes to match display pixels based on device density/scaling.
* [ ] **5.2 Text Sanitization:** * Ensure "Salamat!" and "Salamat..." are both treated as "salamat."
* [ ] **5.3 Floating Trigger:** * Replace the "Main App" trigger with a floating "Action Bubble" that follows the user across apps.

---

## Technical Specifications
- **Target SDK:** 36 (Android 17)
- **Min SDK:** 31 (Android 12)
- **Architecture:** MVVM (Model-View-ViewModel)
- **Concurrency:** Kotlin Coroutines & Flow
- **Service Type:** `foregroundServiceType="mediaProjection"`

## Success Criteria for MVP
1. Open **TikTok**, **Reddit**, or **Spotify** on a Tagalog post/lyrics.
2. Tap the **Lingoverlay Bubble**.
3. Known words are highlighted in color based on the Room DB.
4. User can tap a word, change the score from 2 to 4, and see