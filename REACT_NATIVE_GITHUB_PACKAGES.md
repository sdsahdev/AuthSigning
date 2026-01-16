# React Native Integration via GitHub Packages

This guide shows you how to publish your AAR to GitHub Packages and use it in React Native projects without manually copying files.

## Overview

Instead of manually copying AAR files, we'll:

1. Publish the AAR to GitHub Packages (Maven repository)
2. Configure React Native projects to use it as a dependency
3. Use it directly in your React Native module

## Step 1: Publish AAR to GitHub Packages

### 1.1 Create GitHub Personal Access Token

1. Go to GitHub → Settings → Developer settings → Personal access tokens → Tokens (classic)
2. Click "Generate new token (classic)"
3. Give it a name (e.g., "Gradle Publishing")
4. Select scopes:
   - ✅ `write:packages` (to publish)
   - ✅ `read:packages` (to download)
5. Generate and **copy the token** (you won't see it again!)

### 1.2 Configure Gradle for Publishing

Update `googlesignin-sdk/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    `maven-publish`
}

// ... existing android configuration ...

// Publishing configuration
afterEvaluate {
    publishing {
        repositories {
            maven {
                name = "GitHubPackages"
                url = uri("https://maven.pkg.github.com/YOUR_USERNAME/AuthSigning")
                credentials {
                    username = project.findProperty("gpr.user") as String? ?: System.getenv("GITHUB_USERNAME")
                    password = project.findProperty("gpr.token") as String? ?: System.getenv("GITHUB_TOKEN")
                }
            }
        }

        publications {
            create<MavenPublication>("release") {
                from(components["release"])

                groupId = "com.signingauth"
                artifactId = "googlesignin-sdk"
                version = "1.0.0"

                pom {
                    name.set("Google Sign-In SDK")
                    description.set("A simple and easy-to-use SDK for Google Sign-In authentication on Android")
                    url.set("https://github.com/YOUR_USERNAME/AuthSigning")

                    licenses {
                        license {
                            name.set("The Apache License, Version 2.0")
                            url.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
                        }
                    }

                    developers {
                        developer {
                            id.set("your-id")
                            name.set("Your Name")
                            email.set("your.email@example.com")
                        }
                    }
                }
            }
        }
    }
}
```

**Replace `YOUR_USERNAME` with your GitHub username!**

### 1.3 Set Credentials

**Option A: Using gradle.properties** (recommended for local development)

Create or edit `gradle.properties` in the project root:

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.token=YOUR_PERSONAL_ACCESS_TOKEN
```

**Option B: Using Environment Variables** (recommended for CI/CD)

```bash
export GITHUB_USERNAME=your-username
export GITHUB_TOKEN=your-token
```

### 1.4 Publish

```bash
./gradlew :googlesignin-sdk:publishReleasePublicationToGitHubPackagesRepository
```

If successful, you'll see:

```
> Task :googlesignin-sdk:publishReleasePublicationToGitHubPackagesRepository
BUILD SUCCESSFUL
```

You can verify the package was published at:
`https://github.com/YOUR_USERNAME/AuthSigning/packages`

## Step 2: Update React Native Module to Use Published Package

### 2.1 Update React Native Module's build.gradle

Instead of using the AAR file directly, update `react-native-module/android/build.gradle`:

```gradle
buildscript {
    ext {
        buildToolsVersion = "34.0.0"
        minSdkVersion = 24
        compileSdkVersion = 36
        targetSdkVersion = 36
        kotlinVersion = "2.0.21"
    }
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.1.0")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:$kotlinVersion")
    }
}

apply plugin: 'com.android.library'
apply plugin: 'kotlin-android'

android {
    compileSdkVersion rootProject.ext.compileSdkVersion
    namespace "com.signingauth.reactnative"

    defaultConfig {
        minSdkVersion rootProject.ext.minSdkVersion
        targetSdkVersion rootProject.ext.targetSdkVersion
    }

    buildTypes {
        release {
            minifyEnabled false
        }
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_11
        targetCompatibility JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }
}

repositories {
    mavenLocal()
    maven {
        url("$rootDir/../node_modules/react-native/android")
    }
    maven {
        url("$rootDir/../node_modules/jsc-android/dist")
    }
    google()
    mavenCentral()

    // Add GitHub Packages repository
    maven {
        url = uri("https://maven.pkg.github.com/YOUR_USERNAME/AuthSigning")
        credentials {
            username = project.findProperty("gpr.user") as String? ?: System.getenv("GITHUB_USERNAME")
            password = project.findProperty("gpr.token") as String? ?: System.getenv("GITHUB_TOKEN")
        }
    }
}

dependencies {
    implementation("com.facebook.react:react-native:+")
    implementation("org.jetbrains.kotlin:kotlin-stdlib:$kotlinVersion")

    // Use published package instead of AAR file
    implementation("com.signingauth:googlesignin-sdk:1.0.0")

    // Google Sign-In dependencies
    implementation("com.google.android.gms:play-services-auth:21.2.0")

    // Facebook Sign-In SDK (if you also publish it)
    // implementation("com.signingauth:facebook-sdk:1.0.0")
    // Or keep using AAR for Facebook if not published yet
    implementation(name: 'facebook-sdk-release', ext: 'aar')
    implementation("com.facebook.android:facebook-login:16.3.0")
}
```

**Remove the `libs/` directory reference and AAR file dependency!**

### 2.2 Remove AAR File from libs Directory

You no longer need the AAR file in `react-native-module/android/libs/`:

```bash
# Optional: Remove the AAR file (or keep it as backup)
rm react-native-module/android/libs/googlesignin-sdk-release.aar
```

## Step 3: Use in React Native Project

### 3.1 Install the React Native Module

In your React Native project:

```bash
npm install ./react-native-google-signin-sdk
# or
yarn add ./react-native-google-signin-sdk
```

### 3.2 Configure React Native Project's Android Build

**Update `android/settings.gradle`:**

```gradle
include ':react-native-google-signin-sdk'
project(':react-native-google-signin-sdk').projectDir = new File(rootProject.projectDir, '../node_modules/react-native-google-signin-sdk/android')
```

**Update `android/app/build.gradle`:**

Add to `dependencies`:

```gradle
dependencies {
    // ... existing dependencies
    implementation project(':react-native-google-signin-sdk')
}
```

**Update `android/build.gradle` or `android/settings.gradle`:**

Add GitHub Packages repository:

```gradle
allprojects {
    repositories {
        // ... existing repositories
        maven {
            url = uri("https://maven.pkg.github.com/YOUR_USERNAME/AuthSigning")
            credentials {
                username = project.findProperty("gpr.user") as String? ?: System.getenv("GITHUB_USERNAME")
                password = project.findProperty("gpr.token") as String? ?: System.getenv("GITHUB_TOKEN")
            }
        }
    }
}
```

### 3.3 Set Credentials in React Native Project

**Option A: gradle.properties**

Add to `android/gradle.properties`:

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.token=YOUR_PERSONAL_ACCESS_TOKEN
```

**Option B: Environment Variables**

```bash
export GITHUB_USERNAME=your-username
export GITHUB_TOKEN=your-token
```

### 3.4 Build and Run

```bash
cd android
./gradlew clean
cd ..
npx react-native run-android
```

## Step 4: Publishing New Versions

When you need to publish a new version:

1. **Update version** in `googlesignin-sdk/build.gradle.kts`:

   ```kotlin
   version = "1.0.1"  // Increment version
   ```

2. **Publish**:

   ```bash
   ./gradlew :googlesignin-sdk:publishReleasePublicationToGitHubPackagesRepository
   ```

3. **Update React Native projects** to use the new version:
   ```gradle
   implementation("com.signingauth:googlesignin-sdk:1.0.1")
   ```

## Benefits of This Approach

✅ **No manual AAR file copying** - Everything is handled by Gradle  
✅ **Version management** - Easy to update and track versions  
✅ **Dependency resolution** - Gradle automatically handles transitive dependencies  
✅ **CI/CD friendly** - Works seamlessly with automated builds  
✅ **Team collaboration** - Team members just need credentials, not AAR files  
✅ **Cleaner project structure** - No need for `libs/` directories

## Troubleshooting

### Error: Could not find com.signingauth:googlesignin-sdk:1.0.0

**Solution:**

- Verify credentials are set correctly
- Check that the package was published successfully
- Ensure the repository URL matches your GitHub username
- Try invalidating Gradle cache: `./gradlew clean --refresh-dependencies`

### Error: 401 Unauthorized

**Solution:**

- Verify your Personal Access Token has `read:packages` permission
- Check that the token hasn't expired
- Ensure credentials are set in the correct location (gradle.properties or environment variables)

### Error: 403 Forbidden

**Solution:**

- If the repository is private, ensure the token has access
- For public repositories, you still need a token with `read:packages` permission

## Publishing Facebook SDK Too

If you want to publish the Facebook SDK as well:

1. Update `facebook-sdk/build.gradle.kts` with the same GitHub Packages configuration
2. Change the `artifactId` to `facebook-sdk`
3. Publish: `./gradlew :facebook-sdk:publishReleasePublicationToGitHubPackagesRepository`
4. Use in React Native module: `implementation("com.signingauth:facebook-sdk:1.0.0")`

## Next Steps

- Set up CI/CD to automatically publish on version tags
- Create a changelog to track version changes
- Consider publishing to npm as well for easier React Native installation
