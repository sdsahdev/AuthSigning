# Using JitPack in React Native Projects

This guide shows you how to publish your SDK to JitPack and use it in React Native projects.

## Part 1: Publish to JitPack (One-Time Setup)

### Step 1: Push Code to GitHub

**Important:** You need to push the **ENTIRE root repository** (the `AuthSigning` folder) to GitHub, not just the `googlesignin-sdk` module.

**What to push:**

- ✅ Root folder (`AuthSigning/`) with all files
- ✅ `googlesignin-sdk/` module (the SDK you want to publish)
- ✅ `build.gradle.kts` (root build file)
- ✅ `settings.gradle.kts` (module configuration)
- ✅ `jitpack.yml` (JitPack configuration)
- ✅ `gradle/` folder (Gradle wrapper)
- ✅ `gradlew` and `gradlew.bat` (Gradle scripts)

**What NOT to push (optional):**

- ❌ `build/` folders (build artifacts - add to .gitignore)
- ❌ `app/` module (test app - optional, can exclude)
- ❌ `react-native-module/` (separate package, doesn't need to be in same repo)
- ❌ `local.properties` (local config - add to .gitignore)

**Create .gitignore first:**

```bash
# Create .gitignore file
cat > .gitignore << EOF
# Build files
build/
*/build/
*.iml
.idea/
.gradle/

# Local configuration
local.properties

# OS files
.DS_Store
Thumbs.db

# AAR files (optional - if you don't want to commit them)
*.aar
EOF
```

**Then push to GitHub:**

```bash
# Navigate to your AuthSigning root folder
cd /path/to/AuthSigning

# Initialize git (if not already done)
git init

# Add all files (respects .gitignore)
git add .

# Commit
git commit -m "Initial commit - Add Google Sign-In SDK for JitPack"

# Add remote (replace YOUR_USERNAME)
git remote add origin https://github.com/YOUR_USERNAME/AuthSigning.git

# Push to GitHub
git push -u origin main
```

**Why the entire repository?**

- JitPack needs the root `build.gradle.kts` and `settings.gradle.kts` to understand your project structure
- It needs to know about all modules to build the `googlesignin-sdk` module correctly
- The `jitpack.yml` file must be at the root level

### Step 2: Create Release Tag

```bash
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```

**That's it!** JitPack will automatically build and publish your library.

You can verify at: https://jitpack.io/#YOUR_USERNAME/AuthSigning

**Repository Structure on GitHub should look like:**

```
AuthSigning/
├── build.gradle.kts          # Root build file
├── settings.gradle.kts       # Module settings
├── jitpack.yml               # JitPack config
├── gradle/                    # Gradle wrapper
├── gradlew                    # Gradle script
├── googlesignin-sdk/         # Your SDK module (this gets published)
│   ├── build.gradle.kts
│   └── src/
├── facebook-sdk/             # Optional: Another module
└── .gitignore                # Git ignore file
```

## Part 2: Update React Native Module to Use JitPack

Instead of using AAR files, we'll use the JitPack dependency.

### Step 1: Update React Native Module's build.gradle

Update `react-native-module/android/build.gradle`:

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

    // Add JitPack repository
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    implementation("com.facebook.react:react-native:+")
    implementation("org.jetbrains.kotlin:kotlin-stdlib:$kotlinVersion")

    // Use JitPack dependency instead of AAR file
    // Format: com.github.USERNAME:REPO:MODULE-VERSION
    implementation("com.github.YOUR_USERNAME:AuthSigning:googlesignin-sdk-v1.0.0")

    // Or use the tag version (recommended):
    // implementation("com.github.YOUR_USERNAME:AuthSigning:v1.0.0")

    // Google Sign-In dependencies
    implementation("com.google.android.gms:play-services-auth:21.2.0")

    // Facebook Sign-In SDK (if you also publish it to JitPack)
    // implementation("com.github.YOUR_USERNAME:AuthSigning:facebook-sdk-v1.0.0")
    // Or keep using AAR for Facebook if not published yet
    implementation(name: 'facebook-sdk-release', ext: 'aar')
    implementation("com.facebook.android:facebook-login:16.3.0")
}
```

**Important:** Replace `YOUR_USERNAME` with your GitHub username!

### Step 2: Remove AAR File (Optional)

You no longer need the AAR file in `react-native-module/android/libs/`:

```bash
# Optional: Remove the AAR file (or keep it as backup)
rm react-native-module/android/libs/googlesignin-sdk-release.aar
```

### Step 3: Remove flatDir Configuration

If you had `flatDir` configuration for the AAR file, you can remove it from your React Native project's `android/app/build.gradle` (if it was only for this SDK):

```gradle
android {
    // Remove this if it was only for googlesignin-sdk:
    // repositories {
    //     flatDir {
    //         dirs 'libs', '../react-native-google-signin-sdk/android/libs'
    //     }
    // }
}
```

## Part 3: Use in React Native Projects

### Step 1: Install React Native Module

In your React Native project:

```bash
npm install ./react-native-google-signin-sdk
# or
yarn add ./react-native-google-signin-sdk
```

### Step 2: Configure React Native Project's Android Build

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

Add JitPack repository (if not already added by the module):

```gradle
allprojects {
    repositories {
        // ... existing repositories
        maven { url = uri("https://jitpack.io") }
    }
}
```

**Note:** The React Native module already includes JitPack in its `build.gradle`, but adding it to the main project ensures it's available everywhere.

### Step 3: Register Package

In `android/app/src/main/java/.../MainApplication.java` (or `.kt`):

```java
import com.signingauth.reactnative.GoogleSignInPackage;
import com.signingauth.reactnative.FacebookSignInPackage;

// In getPackages() method:
packages.add(new GoogleSignInPackage());
packages.add(new FacebookSignInPackage());
```

### Step 4: Build and Run

```bash
cd android
./gradlew clean
cd ..
npx react-native run-android
```

## JitPack Dependency Formats

JitPack supports multiple ways to reference your library:

### Option 1: Using Release Tag (Recommended)

```gradle
implementation("com.github.YOUR_USERNAME:AuthSigning:v1.0.0")
```

### Option 2: Using Module Name

```gradle
implementation("com.github.YOUR_USERNAME:AuthSigning:googlesignin-sdk-v1.0.0")
```

### Option 3: Using Commit Hash

```gradle
implementation("com.github.YOUR_USERNAME:AuthSigning:abc123def456")
```

### Option 4: Using Branch Name

```gradle
implementation("com.github.YOUR_USERNAME:AuthSigning:main-SNAPSHOT")
```

**Recommended:** Use release tags (Option 1) for stable versions.

## Publishing New Versions

When you need to publish a new version:

1. **Update version** in your code (if you have version management)
2. **Create a new release tag:**

   ```bash
   git tag -a v1.0.1 -m "Release version 1.0.1"
   git push origin v1.0.1
   ```

3. **Update React Native module** to use the new version:

   ```gradle
   implementation("com.github.YOUR_USERNAME:AuthSigning:v1.0.1")
   ```

4. **JitPack automatically builds** the new version (takes 2-5 minutes)

## Troubleshooting

### Error: Could not find com.github.YOUR_USERNAME:AuthSigning:v1.0.0

**Solutions:**

1. Check that the tag exists on GitHub: `https://github.com/YOUR_USERNAME/AuthSigning/tags`
2. Wait a few minutes - JitPack needs time to build (check at https://jitpack.io/#YOUR_USERNAME/AuthSigning)
3. Verify the repository name matches exactly (case-sensitive)
4. Check JitPack build logs: https://jitpack.io/com/github/YOUR_USERNAME/AuthSigning/v1.0.0/build.log

### Error: Module not found

**Solutions:**

1. Make sure JitPack repository is added:
   ```gradle
   maven { url = uri("https://jitpack.io") }
   ```
2. Check that your module name in JitPack matches (e.g., `googlesignin-sdk`)
3. Try using the full module path: `com.github.YOUR_USERNAME:AuthSigning:googlesignin-sdk-v1.0.0`

### Build Fails on JitPack

**Solutions:**

1. Check build logs: https://jitpack.io/com/github/YOUR_USERNAME/AuthSigning/v1.0.0/build.log
2. Ensure your `build.gradle.kts` is correct
3. Make sure all dependencies are available
4. Check that your module structure is correct

## Benefits of JitPack

✅ **No credentials needed** - Users just add repository URL  
✅ **Automatic builds** - JitPack builds from your GitHub repo  
✅ **Easy versioning** - Use Git tags for versions  
✅ **Free** - No cost for public repositories  
✅ **Quick setup** - Just push to GitHub

## Complete Example

Here's a complete example of using JitPack in a React Native module:

**react-native-module/android/build.gradle:**

```gradle
repositories {
    maven { url = uri("https://jitpack.io") }
    // ... other repositories
}

dependencies {
    // JitPack dependency
    implementation("com.github.YOUR_USERNAME:AuthSigning:v1.0.0")

    // React Native
    implementation("com.facebook.react:react-native:+")
}
```

**React Native project's android/app/build.gradle:**

```gradle
dependencies {
    implementation project(':react-native-google-signin-sdk')
}
```

**React Native project's android/build.gradle:**

```gradle
allprojects {
    repositories {
        maven { url = uri("https://jitpack.io") }
        // ... other repositories
    }
}
```

That's it! Your SDK is now available via JitPack and can be used in any React Native project. 🎉
