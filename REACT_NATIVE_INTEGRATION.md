# React Native Integration Guide

This guide explains how to integrate the Google Sign-In SDK (AAR) into a React Native project.

## Prerequisites

- React Native project (0.60+)
- Android development environment set up
- AAR file: `googlesignin-sdk-release.aar`

## Step 1: Create React Native Module Structure

### Option A: Create as a Separate Package (Recommended)

1. **Create a new directory for your module:**
   ```bash
   mkdir react-native-google-signin-sdk
   cd react-native-google-signin-sdk
   ```

2. **Initialize the package:**
   ```bash
   npm init -y
   ```

3. **Create the directory structure:**
   ```
   react-native-google-signin-sdk/
   ├── android/
   │   ├── build.gradle
   │   ├── src/
   │   │   └── main/
   │   │       ├── AndroidManifest.xml
   │   │       ├── java/
   │   │       │   └── com/
   │   │       │       └── signingauth/
   │   │       │           └── reactnative/
   │   │       │               └── GoogleSignInModule.kt
   │   │       └── res/
   │   └── libs/
   │       └── googlesignin-sdk-release.aar
   ├── src/
   │   └── index.ts
   ├── package.json
   └── README.md
   ```

### Option B: Integrate Directly into Your React Native Project

If you prefer to integrate directly into your existing React Native project, follow the steps below in your project's `android` directory.

## Step 2: Copy AAR File

1. Copy `googlesignin-sdk-release.aar` to:
   - **Option A**: `react-native-google-signin-sdk/android/libs/`
   - **Option B**: `your-react-native-project/android/app/libs/`

## Step 3: Create Native Module (Kotlin)

Create the bridge file that connects React Native to your Android SDK.

**Location**: `android/src/main/java/com/signingauth/reactnative/GoogleSignInModule.kt`

## Step 4: Configure Android Build

Update `android/build.gradle` and `android/app/build.gradle` files.

## Step 5: Install in React Native Project

Add the module to your React Native project's `package.json`.

## Step 6: Use in JavaScript/TypeScript

Import and use the module in your React Native code.

---

## Detailed Implementation

See the code files below for complete implementation.









