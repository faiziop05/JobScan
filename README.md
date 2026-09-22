# LogBook — Job Tracker

A native Android app for tracking job applications, built with Kotlin and Jetpack Compose.

## Overview

LogBook is a job-application tracker: users sign in (email/password or Google Sign-In via Firebase Auth), log jobs they've applied to (title, company, description, status, date), and browse them with search and date-range filtering (today / this week / this month) backed by paginated Firestore queries. The app repo is named `JobScan` on GitHub but the app itself (package `com.example.logbook_jobtracker`, display name "LogBook - Job Tracker") is a job-application logbook rather than a resume/job scanner.

## Problem it solves

Job hunting across many applications gets hard to track in a spreadsheet or notes app — LogBook gives applicants a dedicated, mobile-first place to log each application with status and date, then search or filter that list (e.g. "what did I apply to this week") without needing a general-purpose tool.

## Key features

- **Firebase Authentication**: email/password sign-up and login, plus Google Sign-In (`play-services-auth`, `web_client_id` configured in `strings.xml`)
- **Job CRUD backed by Firestore**: jobs stored in a `jobs` collection with title, company, description, status, date, and a `createdAt` timestamp
- **Cursor-based pagination**: `HomeViewModel.fetchJobs()` uses Firestore's `startAfter(lastVisibleDocument)` pattern to page through results 10 at a time rather than loading the whole collection
- **Prefix search + date filtering**: title search uses Firestore's `>=`/`<=` + `` trick for prefix matching; date filters (today/this week/this month) compute midnight-aligned range boundaries client-side, since Firestore can't combine free-text search with range filters in one query
- **Status tracking** per job entry with a dedicated status-selection UI
- **Local preferences** via Jetpack DataStore (`UserPreferences.kt`)
- **Compose Navigation** with a bottom tab bar and a sealed `Screen`/`UiState` pattern for typed navigation and loading/error/success states

## What's unique about it

- Firestore query logic explicitly branches between search mode (prefix search, title-ordered) and filter mode (date-ranged, `createdAt`-ordered) because Firestore doesn't support combining the two in a single query — the `HomeViewModel` reflects that constraint directly instead of hiding it.
- Fully Jetpack Compose + Kotlin, no XML layouts, using a sealed-class `UiState<T>` wrapper for consistent loading/success/error handling across ViewModels.

## Tech stack

- **Language**: Kotlin
- **UI**: Jetpack Compose (Material 3), Compose Navigation
- **Backend-as-a-service**: Firebase Auth, Firebase Firestore, Google Sign-In
- **Local storage**: AndroidX DataStore (Preferences)
- **Serialization**: `kotlinx.serialization`
- **Build**: Gradle (Kotlin DSL), compileSdk 36 / minSdk 24 / targetSdk 36

## Setup / running instructions

Prerequisites: Android Studio, a Firebase project with Authentication (Email/Password + Google) and Firestore enabled.

1. This repo already includes an `app/google-services.json` for its own Firebase project. To point it at your own Firebase project, replace `app/google-services.json` with your project's file and update `web_client_id` in `app/src/main/res/values/strings.xml` to match your Google OAuth web client ID.
2. Open the project in Android Studio (or build from the command line):
   ```bash
   ./gradlew assembleDebug
   ```
3. Run on a device/emulator via Android Studio's Run button, or:
   ```bash
   ./gradlew installDebug
   ```
4. Tests:
   ```bash
   ./gradlew test              # unit tests
   ./gradlew connectedAndroidTest  # instrumented tests
   ```
