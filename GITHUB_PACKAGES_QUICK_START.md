# GitHub Packages Quick Start

## Quick Setup (5 Minutes)

### 1. Get GitHub Token

- Go to: https://github.com/settings/tokens
- Generate new token (classic) with `write:packages` and `read:packages` permissions
- Copy the token

### 2. Set Credentials

Add to `gradle.properties`:

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.token=YOUR_TOKEN_HERE
```

**OR** set environment variables:

```bash
export GITHUB_USERNAME=your-username
export GITHUB_TOKEN=your-token
```

### 3. Update build.gradle.kts

In `googlesignin-sdk/build.gradle.kts`, replace `YOUR_USERNAME` with your GitHub username in the repository URL.

### 4. Publish

```bash
./gradlew :googlesignin-sdk:publishReleasePublicationToGitHubPackagesRepository
```

### 5. Use in React Native

In your React Native project's `android/build.gradle`:

```gradle
allprojects {
    repositories {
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

In `android/app/build.gradle` (or your React Native module's build.gradle):

```gradle
dependencies {
    implementation("com.signingauth:googlesignin-sdk:1.0.0")
}
```

## That's It! 🎉

Your AAR is now published and can be used as a dependency in any React Native project.

For detailed instructions, see `REACT_NATIVE_GITHUB_PACKAGES.md`
