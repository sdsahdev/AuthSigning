# Publishing Google Sign-In SDK

This guide explains how to publish the SDK so it can be used as a remote dependency in other projects.

## Option 1: Maven Central ⭐ (Recommended - No Credentials for Users)

**Best choice if you want developers to use your library without any credentials or special setup!**

Once published, developers can use it with just:

```gradle
implementation("com.signingauth:googlesignin-sdk:1.0.0")
```

**No credentials, no repository setup needed!** Maven Central is included by default in all Gradle projects.

**See:** `MAVEN_CENTRAL_PUBLISHING.md` for complete step-by-step guide.

### Quick Summary:

- ✅ No credentials needed for users
- ✅ No repository URL needed
- ✅ Industry standard
- ⚠️ Requires one-time setup (~30 minutes)

---

## Option 1B: JitPack (Easiest Setup - Requires Repository URL)

JitPack automatically builds and publishes your library from GitHub.

**Note:** Users need to add the JitPack repository URL (but no credentials).

### Steps:

1. **Push your code to GitHub**

   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   git remote add origin https://github.com/yourusername/AuthSigning.git
   git push -u origin main
   ```

2. **Create a release tag**

   ```bash
   git tag -a v1.0.0 -m "Release version 1.0.0"
   git push origin v1.0.0
   ```

3. **Use in other projects**
   Add to your `settings.gradle.kts`:

   ```kotlin
   dependencyResolutionManagement {
       repositories {
           maven { url = uri("https://jitpack.io") }
           // ... other repositories
       }
   }
   ```

   Add to your `build.gradle.kts`:

   ```kotlin
   dependencies {
       implementation("com.github.yourusername:AuthSigning:googlesignin-sdk-1.0.0")
   }
   ```

   Or use the tag:

   ```kotlin
   dependencies {
       implementation("com.github.yourusername:AuthSigning:v1.0.0")
   }
   ```

## Option 2: Maven Central (Official Repository)

### Prerequisites:

- Sonatype account (sign up at https://issues.sonatype.org)
- GPG key for signing
- Domain ownership verification

### Steps:

1. **Add signing configuration** to `googlesignin-sdk/build.gradle.kts`:

   ```kotlin
   signing {
       sign(publishing.publications["release"])
   }
   ```

2. **Configure repository** in `googlesignin-sdk/build.gradle.kts`:

   ```kotlin
   publishing {
       repositories {
           maven {
               name = "OSSRH"
               url = uri("https://s01.oss.sonatype.org/service/local/staging/deploy/maven2/")
               credentials {
                   username = project.findProperty("ossrhUsername") as String?
                   password = project.findProperty("ossrhPassword") as String?
               }
           }
       }
   }
   ```

3. **Add credentials** to `gradle.properties`:

   ```properties
   ossrhUsername=your-username
   ossrhPassword=your-password
   ```

4. **Publish**:
   ```bash
   ./gradlew publishReleasePublicationToOSSRHRepository
   ```

## Option 3: Local Maven Repository

For testing or internal distribution:

1. **Publish to local Maven**:

   ```bash
   ./gradlew :googlesignin-sdk:publishToMavenLocal
   ```

2. **Use in other projects**:
   Add to `settings.gradle.kts`:

   ```kotlin
   dependencyResolutionManagement {
       repositories {
           mavenLocal()
           // ... other repositories
       }
   }
   ```

   Add to `build.gradle.kts`:

   ```kotlin
   dependencies {
       implementation("com.signingauth:googlesignin-sdk:1.0.0")
   }
   ```

## Option 4: GitHub Packages (Recommended for React Native)

GitHub Packages provides a Maven repository hosted on GitHub. This is ideal for React Native projects as it allows you to publish the exact AAR file and use it as a dependency.

### Prerequisites:

- GitHub account
- Personal Access Token (PAT) with `write:packages` and `read:packages` permissions

### Steps:

1. **Create a Personal Access Token (PAT)**:

   - Go to GitHub Settings → Developer settings → Personal access tokens → Tokens (classic)
   - Generate a new token with `write:packages` and `read:packages` permissions
   - Save the token securely

2. **Configure repository** in `googlesignin-sdk/build.gradle.kts`:

   ```kotlin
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
   }
   ```

3. **Add credentials** to `gradle.properties` (or use environment variables):

   ```properties
   gpr.user=YOUR_GITHUB_USERNAME
   gpr.token=YOUR_PERSONAL_ACCESS_TOKEN
   ```

   **OR** set environment variables:

   ```bash
   export GITHUB_USERNAME=your-username
   export GITHUB_TOKEN=your-token
   ```

4. **Update the publication** in `googlesignin-sdk/build.gradle.kts` to ensure proper packaging:

   ```kotlin
   afterEvaluate {
       publishing {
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

5. **Publish**:

   ```bash
   ./gradlew :googlesignin-sdk:publishReleasePublicationToGitHubPackagesRepository
   ```

6. **Use in React Native projects**:

   Add to `android/build.gradle` or `android/settings.gradle`:

   ```gradle
   repositories {
       maven {
           url = uri("https://maven.pkg.github.com/YOUR_USERNAME/AuthSigning")
           credentials {
               username = project.findProperty("gpr.user") as String? ?: System.getenv("GITHUB_USERNAME")
               password = project.findProperty("gpr.token") as String? ?: System.getenv("GITHUB_TOKEN")
           }
       }
   }
   ```

   Add to `android/app/build.gradle`:

   ```gradle
   dependencies {
       implementation("com.signingauth:googlesignin-sdk:1.0.0")
   }
   ```

### Benefits:

- ✅ Free for public repositories
- ✅ Works seamlessly with React Native
- ✅ Version control integrated with GitHub
- ✅ No need to manually copy AAR files
- ✅ Supports private packages

## Option 5: Private Maven Repository

For internal company repositories (Nexus, Artifactory, etc.):

1. **Configure repository** in `googlesignin-sdk/build.gradle.kts`:

   ```kotlin
   publishing {
       repositories {
           maven {
               url = uri("https://your-repo-url/repository/maven-releases/")
               credentials {
                   username = project.findProperty("repoUsername") as String?
                   password = project.findProperty("repoPassword") as String?
               }
           }
       }
   }
   ```

2. **Publish**:
   ```bash
   ./gradlew :googlesignin-sdk:publishReleasePublicationToMavenRepository
   ```

## Current Configuration

The SDK is already configured with:

- **Group ID**: `com.signingauth`
- **Artifact ID**: `googlesignin-sdk`
- **Version**: `1.0.0`

## Building AAR Manually

You can also build the AAR file manually:

```bash
./gradlew :googlesignin-sdk:assembleRelease
```

The AAR will be at: `googlesignin-sdk/build/outputs/aar/googlesignin-sdk-release.aar`

Then you can:

- Share the AAR file directly
- Upload to a file hosting service
- Use in projects by copying to `libs/` folder and adding:
  ```kotlin
  dependencies {
      implementation(files("libs/googlesignin-sdk-release.aar"))
  }
  ```

## Recommended Options

- **For no-credentials usage**: **Maven Central (Option 1)** ⭐ - Users just add dependency, no setup needed
- **For quick setup**: **JitPack (Option 1B)** - Easy setup, users just add repository URL
- **For React Native with credentials**: **GitHub Packages (Option 4)** - Requires credentials but good for private repos
- **For official/public libraries**: **Maven Central (Option 1)** - Industry standard, most trusted

## Quick Decision Guide

**Want users to use without any credentials or repository setup?**
→ Use **Maven Central** (see `MAVEN_CENTRAL_PUBLISHING.md`)

**Want quick setup and users don't mind adding one repository URL?**
→ Use **JitPack** (see Option 1B above)

**Want private packages or need GitHub integration?**
→ Use **GitHub Packages** (see Option 4)
