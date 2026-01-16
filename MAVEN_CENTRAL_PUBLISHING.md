# Publishing to Maven Central (No Credentials Required for Users)

This guide shows you how to publish your AAR to Maven Central so developers can use it with just:

```gradle
implementation("com.signingauth:googlesignin-sdk:1.0.0")
```

**No credentials, no special repository setup needed!** It works like any standard library from Maven Central.

## Overview

Once published to Maven Central:

- ✅ Developers just add the dependency - no credentials needed
- ✅ Works in all Android/React Native projects automatically
- ✅ No special repository configuration required
- ✅ Standard Maven Central repository (already included by default)

## Step 1: Create Sonatype Account

1. Go to https://issues.sonatype.org
2. Click "Sign Up" and create an account
3. Remember your username and password

## Step 2: Create a JIRA Ticket for Namespace

1. Go to https://issues.sonatype.org
2. Click "Create" → "New Project"
3. Select "Community Support - Open Source Project Repository Hosting"
4. Fill in the form:
   - **Summary**: Create repository for com.signingauth
   - **Description**:

     ```
     I would like to publish Android libraries under the group ID com.signingauth

     Project: AuthSigning SDK
     Description: Android SDK for Google and Facebook Sign-In
     GitHub: https://github.com/YOUR_USERNAME/AuthSigning
     ```

   - **Group Id**: `com.signingauth`
   - **Project URL**: `https://github.com/YOUR_USERNAME/AuthSigning`
   - **SCM URL**: `https://github.com/YOUR_USERNAME/AuthSigning.git`
5. Submit the ticket

**Wait for approval** (usually 1-2 business days). Sonatype will comment on your ticket when approved.

## Step 3: Set Up GPG Signing

Maven Central requires all artifacts to be signed with GPG.

### 3.1 Install GPG

**macOS:**

```bash
brew install gnupg
```

**Linux:**

```bash
sudo apt-get install gnupg
```

**Windows:**
Download from https://www.gnupg.org/download/

### 3.2 Generate GPG Key

```bash
gpg --gen-key
```

Follow the prompts:

- Choose `(1) RSA and RSA` (default)
- Key size: `4096`
- Expiration: `0` (no expiration) or your preferred duration
- Enter your name and email
- Enter a passphrase (remember this!)

### 3.3 List Your Keys

```bash
gpg --list-secret-keys --keyid-format LONG
```

You'll see output like:

```
sec   rsa4096/ABC123DEF456 2024-01-01 [SC]
```

Copy the key ID (the part after `/`, e.g., `ABC123DEF456`).

### 3.4 Export Public Key

```bash
gpg --armor --export ABC123DEF456
```

Copy the entire output (starts with `-----BEGIN PGP PUBLIC KEY BLOCK-----`).

### 3.5 Upload to Keyservers

```bash
gpg --keyserver keyserver.ubuntu.com --send-keys ABC123DEF456
gpg --keyserver keys.openpgp.org --send-keys ABC123DEF456
gpg --keyserver pgp.mit.edu --send-keys ABC123DEF456
```

### 3.6 Add Public Key to Sonatype Ticket

1. Go back to your Sonatype JIRA ticket
2. Add a comment with your public key:

   ```
   Here is my GPG public key:

   [paste the entire public key output here]
   ```

## Step 4: Configure Gradle for Maven Central

### 4.1 Add Signing Plugin

Update `googlesignin-sdk/build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    `maven-publish`
    signing  // Add this
}
```

### 4.2 Add Signing Configuration

Add to `googlesignin-sdk/build.gradle.kts`:

```kotlin
// Signing configuration
signing {
    val signingKeyId: String? = project.findProperty("signing.keyId") as String?
    val signingPassword: String? = project.findProperty("signing.password") as String?
    val signingKey: String? = project.findProperty("signing.secretKeyRingFile") as String?

    if (signingKeyId != null) {
        useInMemoryPgpKeys(signingKeyId, signingKey, signingPassword)
        sign(publishing.publications["release"])
    }
}
```

### 4.3 Update Publishing Configuration

Update the `publishing` block in `googlesignin-sdk/build.gradle.kts`:

```kotlin
afterEvaluate {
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

                    scm {
                        connection.set("scm:git:git://github.com/YOUR_USERNAME/AuthSigning.git")
                        developerConnection.set("scm:git:ssh://github.com:YOUR_USERNAME/AuthSigning.git")
                        url.set("https://github.com/YOUR_USERNAME/AuthSigning/tree/main")
                    }
                }
            }
        }
    }

    // Signing configuration
    signing {
        val signingKeyId: String? = project.findProperty("signing.keyId") as String?
        val signingPassword: String? = project.findProperty("signing.password") as String?
        val signingKey: String? = project.findProperty("signing.secretKeyRingFile") as String?

        if (signingKeyId != null) {
            useInMemoryPgpKeys(signingKeyId, signingKey, signingPassword)
            sign(publishing.publications["release"])
        }
    }
}
```

**Replace `YOUR_USERNAME` with your GitHub username!**

### 4.4 Export GPG Key for Gradle

Export your private key:

```bash
gpg --export-secret-keys --armor ABC123DEF456 > ~/.gnupg/secring.gpg
```

### 4.5 Add Credentials to gradle.properties

Create or edit `gradle.properties` in the project root:

```properties
# Sonatype credentials
ossrhUsername=YOUR_SONATYPE_USERNAME
ossrhPassword=YOUR_SONATYPE_PASSWORD

# GPG signing
signing.keyId=ABC123DEF456
signing.password=YOUR_GPG_PASSPHRASE
signing.secretKeyRingFile=/Users/YOUR_USERNAME/.gnupg/secring.gpg
```

**Replace:**

- `YOUR_SONATYPE_USERNAME` - Your Sonatype username
- `YOUR_SONATYPE_PASSWORD` - Your Sonatype password
- `ABC123DEF456` - Your GPG key ID
- `YOUR_GPG_PASSPHRASE` - Your GPG key passphrase
- `/Users/YOUR_USERNAME/.gnupg/secring.gpg` - Path to your exported key file

## Step 5: Publish to Staging Repository

Once your Sonatype ticket is approved:

```bash
./gradlew :googlesignin-sdk:publishReleasePublicationToOSSRHRepository
```

This publishes to a **staging repository** (not public yet).

## Step 6: Release to Maven Central

### 6.1 Login to Sonatype Nexus

1. Go to https://s01.oss.sonatype.org
2. Login with your Sonatype credentials
3. Click "Staging Repositories"

### 6.2 Find Your Repository

Look for a repository named something like `comsigningauth-XXXX`

### 6.3 Close the Repository

1. Select your repository
2. Click "Close"
3. Wait for validation (may take a few minutes)
4. Check the "Activity" tab for any errors

### 6.4 Release the Repository

1. Once closed successfully, select the repository again
2. Click "Release"
3. Confirm the release

### 6.5 Wait for Sync

- It takes **10-30 minutes** for the artifact to sync to Maven Central
- Check at: https://repo1.maven.org/maven2/com/signingauth/googlesignin-sdk/

## Step 7: Use in Projects (No Credentials Needed!)

Once published, developers can use it like any standard library:

### In Android Projects

**No special repository needed!** Just add to `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.signingauth:googlesignin-sdk:1.0.0")
}
```

### In React Native Projects

**No credentials, no special setup!** Just add to `android/app/build.gradle`:

```gradle
dependencies {
    implementation("com.signingauth:googlesignin-sdk:1.0.0")
}
```

That's it! Maven Central is already included by default in all Gradle projects.

## Publishing New Versions

For future versions:

1. Update version in `build.gradle.kts`:

   ```kotlin
   version = "1.0.1"
   ```

2. Publish:

   ```bash
   ./gradlew :googlesignin-sdk:publishReleasePublicationToOSSRHRepository
   ```

3. Close and release in Nexus (same as Step 6)

## Troubleshooting

### Error: Invalid signature

**Solution:** Make sure your GPG key is uploaded to keyservers and added to the Sonatype ticket.

### Error: Repository not found

**Solution:** Wait for Sonatype to approve your JIRA ticket first.

### Error: 401 Unauthorized

**Solution:** Check your Sonatype credentials in `gradle.properties`.

### Artifact not appearing in Maven Central

**Solution:**

- Wait 10-30 minutes after release
- Check the staging repository was properly closed and released
- Verify the URL: https://repo1.maven.org/maven2/com/signingauth/googlesignin-sdk/

## Benefits

✅ **No credentials needed for users** - Works out of the box  
✅ **Standard Maven Central** - Most trusted repository  
✅ **Automatic inclusion** - Already in all Gradle projects  
✅ **Professional** - Industry standard for Android libraries  
✅ **Version history** - All versions available forever

## Alternative: JitPack (Easier but requires repository URL)

If Maven Central setup is too complex, **JitPack** is easier but users need to add the repository:

```gradle
repositories {
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    implementation("com.github.YOUR_USERNAME:AuthSigning:v1.0.0")
}
```

**No credentials needed**, but requires adding the JitPack repository URL.

## Next Steps

1. Set up Sonatype account and create JIRA ticket
2. Configure GPG signing
3. Update build.gradle.kts
4. Wait for approval
5. Publish and release!

Once done, developers worldwide can use your library with just one line! 🎉
