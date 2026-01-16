# JitPack Quick Start for React Native

## Step 1: Publish to JitPack (2 minutes)

```bash
# 1. Push to GitHub (if not already done)
git add .
git commit -m "Prepare for JitPack"
git push

# 2. Create release tag
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```

**Done!** JitPack will automatically build your library.

Check status: https://jitpack.io/#YOUR_USERNAME/AuthSigning

## Step 2: Update React Native Module

### Update `react-native-module/android/build.gradle`

**Add JitPack repository:**
```gradle
repositories {
    // ... existing repositories
    maven { url = uri("https://jitpack.io") }
}
```

**Replace AAR dependency with JitPack:**
```gradle
dependencies {
    // OLD: implementation(name: 'googlesignin-sdk-release', ext: 'aar')
    // NEW:
    implementation("com.github.YOUR_USERNAME:AuthSigning:v1.0.0")
}
```

**Replace `YOUR_USERNAME` with your GitHub username!**

## Step 3: Use in React Native Project

### In React Native project's `android/build.gradle`:

```gradle
allprojects {
    repositories {
        maven { url = uri("https://jitpack.io") }
        // ... other repositories
    }
}
```

### In React Native project's `android/app/build.gradle`:

```gradle
dependencies {
    implementation project(':react-native-google-signin-sdk')
}
```

## That's It! 🎉

Your SDK is now available via JitPack. Developers can use it by:
1. Adding JitPack repository (one-time)
2. Adding your dependency

**No credentials needed!**

## Next Steps

- See `REACT_NATIVE_JITPACK.md` for complete guide
- Check JitPack status: https://jitpack.io/#YOUR_USERNAME/AuthSigning
