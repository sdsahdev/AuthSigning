# What to Push to GitHub for JitPack

## Quick Answer

**Push the ENTIRE `AuthSigning` root folder** to GitHub, not just individual modules.

## Detailed Explanation

### ✅ What to Push (Required)

You need to push the complete root repository because:

1. **Root build files** - JitPack needs `build.gradle.kts` and `settings.gradle.kts` to understand your project structure
2. **Module folders** - The `googlesignin-sdk/` module you want to publish
3. **Gradle wrapper** - `gradle/` folder, `gradlew`, `gradlew.bat` for building
4. **JitPack config** - `jitpack.yml` file at the root
5. **Version catalog** - `gradle/libs.versions.toml` (if you use it)

### ❌ What NOT to Push (Add to .gitignore)

```gitignore
# Build artifacts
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

# Optional: AAR files (if you don't want to commit them)
*.aar
```

### 📁 Repository Structure

Your GitHub repository should have this structure:

```
AuthSigning/                    # Root folder (push this entire folder)
├── build.gradle.kts           # ✅ Required
├── settings.gradle.kts        # ✅ Required
├── jitpack.yml                # ✅ Required
├── gradle.properties          # ✅ Required
├── gradle/
│   └── wrapper/               # ✅ Required
├── gradlew                    # ✅ Required
├── gradlew.bat                # ✅ Required
├── .gitignore                 # ✅ Recommended
├── googlesignin-sdk/          # ✅ Required (the SDK you're publishing)
│   ├── build.gradle.kts
│   ├── src/
│   └── ...
├── facebook-sdk/              # ⚠️ Optional (if you want to publish it too)
│   └── ...
└── app/                       # ⚠️ Optional (test app, can exclude)
    └── ...
```

## Step-by-Step: First Time Setup

### 1. Create .gitignore

```bash
cd /path/to/AuthSigning

cat > .gitignore << 'EOF'
# Build files
build/
*/build/
*.iml
.idea/
.gradle/
.gradle/
local.properties

# OS files
.DS_Store
Thumbs.db

# Optional: AAR files
*.aar
EOF
```

### 2. Initialize Git and Push

```bash
# Initialize git
git init

# Add all files (respects .gitignore)
git add .

# Commit
git commit -m "Initial commit - Google Sign-In SDK for JitPack"

# Add remote (replace YOUR_USERNAME)
git remote add origin https://github.com/YOUR_USERNAME/AuthSigning.git

# Push to GitHub
git push -u origin main
```

### 3. Create Release Tag

```bash
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```

## What About react-native-module?

The `react-native-module/` folder is **separate** and doesn't need to be in the same repository. It's a **consumer** of your SDK, not part of the SDK itself.

**Options:**
1. **Keep it separate** - Publish it as a separate npm package or in a different repo
2. **Include it** - If you want everything in one repo, you can include it (but it's not required for JitPack)

## Verify on GitHub

After pushing, check your GitHub repository:
- ✅ Root `build.gradle.kts` exists
- ✅ `settings.gradle.kts` exists
- ✅ `jitpack.yml` exists
- ✅ `googlesignin-sdk/` folder exists
- ✅ `gradle/` folder exists

## Verify on JitPack

1. Go to: https://jitpack.io/#YOUR_USERNAME/AuthSigning
2. Wait 2-5 minutes for the build
3. Check build logs if there are issues

## Common Mistakes

❌ **Pushing only the `googlesignin-sdk/` folder**
- JitPack won't be able to build it without the root build files

❌ **Pushing `build/` folders**
- These are build artifacts, not source code
- Add to `.gitignore`

❌ **Forgetting `jitpack.yml`**
- JitPack needs this to know how to build your project

❌ **Missing `settings.gradle.kts`**
- JitPack needs this to know about your modules

## Summary

**Push the entire `AuthSigning` root folder** with:
- ✅ All build configuration files
- ✅ The `googlesignin-sdk/` module
- ✅ Gradle wrapper files
- ✅ `jitpack.yml` configuration

**Don't push:**
- ❌ Build artifacts (`build/` folders)
- ❌ Local configuration (`local.properties`)

That's it! Once pushed, JitPack will automatically build your SDK. 🎉
