# Complete JitPack Setup Guide

## Overview

This guide shows you how to set up JitPack for your multi-module Android project so developers can use your SDK in React Native projects without credentials.

## Step 1: Prepare Your Repository

### 1.1 Ensure Your Project Structure

Your project should have this structure:
```
AuthSigning/
├── googlesignin-sdk/        # Your SDK module
│   ├── build.gradle.kts
│   └── src/
├── facebook-sdk/            # Optional: Another SDK module
│   ├── build.gradle.kts
│   └── src/
├── build.gradle.kts         # Root build file
├── settings.gradle.kts      # Module settings
└── jitpack.yml              # JitPack configuration (create this)
```

### 1.2 Create jitpack.yml

Create `jitpack.yml` in the root of your repository:

```yaml
# JitPack build configuration
jdk:
  - openjdk11

before_install:
  - echo "Starting build for AuthSigning SDK"

# Build the googlesignin-sdk module
install:
  - ./gradlew :googlesignin-sdk:install
```

This tells JitPack to build the `googlesignin-sdk` module.

## Step 2: Push to GitHub

```bash
# Initialize git (if not already done)
git init
git add .
git commit -m "Initial commit with JitPack configuration"

# Add remote (replace YOUR_USERNAME)
git remote add origin https://github.com/YOUR_USERNAME/AuthSigning.git
git push -u origin main
```

## Step 3: Create Release Tag

```bash
# Create and push release tag
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```

## Step 4: Verify on JitPack

1. Go to: https://jitpack.io/#YOUR_USERNAME/AuthSigning
2. Wait 2-5 minutes for the build to complete
3. Check the build log if there are any issues

## Step 5: Update React Native Module

### 5.1 Update react-native-module/android/build.gradle

Replace the AAR file dependency with JitPack:

```gradle
repositories {
    // ... existing repositories
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    // OLD: implementation(name: 'googlesignin-sdk-release', ext: 'aar')
    
    // NEW: Use JitPack (replace YOUR_USERNAME)
    implementation("com.github.YOUR_USERNAME:AuthSigning:v1.0.0")
    
    // Or use module-specific format:
    // implementation("com.github.YOUR_USERNAME:AuthSigning:googlesignin-sdk-v1.0.0")
    
    // ... rest of dependencies
}
```

## Step 6: Use in React Native Projects

### 6.1 Add JitPack Repository

In your React Native project's `android/build.gradle` or `android/settings.gradle`:

```gradle
allprojects {
    repositories {
        // ... existing repositories
        maven { url = uri("https://jitpack.io") }
    }
}
```

### 6.2 Install React Native Module

```bash
npm install ./react-native-google-signin-sdk
```

### 6.3 Build and Run

```bash
cd android
./gradlew clean
cd ..
npx react-native run-android
```

## JitPack Dependency Formats

JitPack supports several ways to reference your library:

### Format 1: Using Release Tag (Recommended)
```gradle
implementation("com.github.YOUR_USERNAME:AuthSigning:v1.0.0")
```

### Format 2: Using Module Name
```gradle
implementation("com.github.YOUR_USERNAME:AuthSigning:googlesignin-sdk-v1.0.0")
```

### Format 3: Using Commit Hash
```gradle
implementation("com.github.YOUR_USERNAME:AuthSigning:abc123def456")
```

### Format 4: Using Branch Name
```gradle
implementation("com.github.YOUR_USERNAME:AuthSigning:main-SNAPSHOT")
```

**Note:** For multi-module projects, JitPack will publish all modules. You can reference specific modules using the module name format.

## Publishing Multiple Modules

If you have multiple modules (e.g., `googlesignin-sdk` and `facebook-sdk`), JitPack will build both. Users can reference them as:

```gradle
// Google Sign-In SDK
implementation("com.github.YOUR_USERNAME:AuthSigning:googlesignin-sdk-v1.0.0")

// Facebook Sign-In SDK
implementation("com.github.YOUR_USERNAME:AuthSigning:facebook-sdk-v1.0.0")
```

Or use the main tag (JitPack will include all modules):
```gradle
implementation("com.github.YOUR_USERNAME:AuthSigning:v1.0.0")
```

## Troubleshooting

### Build Fails on JitPack

1. **Check build logs**: https://jitpack.io/com/github/YOUR_USERNAME/AuthSigning/v1.0.0/build.log

2. **Common issues:**
   - Missing dependencies: Ensure all dependencies are available in public repositories
   - Gradle version: JitPack uses specific Gradle versions, check compatibility
   - Android SDK: Ensure your `compileSdk` version is available

3. **Update jitpack.yml** if needed:
   ```yaml
   jdk:
     - openjdk11
   
   before_install:
     - echo "Setting up build environment"
   
   install:
     - ./gradlew :googlesignin-sdk:install --stacktrace
   ```

### Module Not Found

1. **Verify the module name** matches exactly (case-sensitive)
2. **Check JitPack status**: https://jitpack.io/#YOUR_USERNAME/AuthSigning
3. **Wait a few minutes** - JitPack needs time to build
4. **Try different format**: Use module-specific format if tag format doesn't work

### Dependency Resolution Issues

If transitive dependencies aren't resolved:

1. **Check your POM file** - JitPack generates it automatically
2. **Verify dependencies** are in public repositories (Maven Central, Google, etc.)
3. **Add explicit dependencies** if needed in your React Native module

## Best Practices

1. **Use release tags** for stable versions (e.g., `v1.0.0`)
2. **Test locally first** - Build your module locally before pushing to GitHub
3. **Check build logs** on JitPack after creating a tag
4. **Document the dependency format** in your README
5. **Keep jitpack.yml simple** - Only add what's necessary

## Example: Complete Setup

### 1. Repository Structure
```
AuthSigning/
├── jitpack.yml
├── build.gradle.kts
├── settings.gradle.kts
└── googlesignin-sdk/
    └── build.gradle.kts
```

### 2. jitpack.yml
```yaml
jdk:
  - openjdk11

install:
  - ./gradlew :googlesignin-sdk:install
```

### 3. GitHub Release
```bash
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```

### 4. React Native Module
```gradle
dependencies {
    implementation("com.github.YOUR_USERNAME:AuthSigning:v1.0.0")
}
```

### 5. React Native Project
```gradle
allprojects {
    repositories {
        maven { url = uri("https://jitpack.io") }
    }
}
```

## Next Steps

- See `REACT_NATIVE_JITPACK.md` for React Native-specific integration
- See `JITPACK_QUICK_START.md` for a quick reference
- Check JitPack documentation: https://jitpack.io/docs/

That's it! Your SDK is now available via JitPack. 🎉
