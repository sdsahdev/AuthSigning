# Publishing Without Credentials (For End Users)

This guide shows you how to publish your SDK so developers can use it **without any credentials** - just like standard libraries.

## Two Options

### Option 1: Maven Central ⭐ (Recommended - No Repository URL Needed)

**Result:** Developers just add:

```gradle
implementation("com.signingauth:googlesignin-sdk:1.0.0")
```

**That's it!** No credentials, no repository setup - Maven Central is included by default.

**Setup:** Requires initial Sonatype account setup (one-time, ~30 minutes)
**See:** `MAVEN_CENTRAL_PUBLISHING.md` for complete guide

### Option 2: JitPack (Easier Setup - Requires Repository URL)

**Result:** Developers add repository URL once, then use:

```gradle
repositories {
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    implementation("com.github.YOUR_USERNAME:AuthSigning:v1.0.0")
}
```

**No credentials needed**, but requires adding the JitPack repository.

**Setup:** Just push to GitHub and create a release tag (2 minutes)
**See:** `PUBLISHING.md` Option 1 for complete guide

## Quick Comparison

| Feature             | Maven Central         | JitPack               |
| ------------------- | --------------------- | --------------------- |
| **User Setup**      | ✅ Just dependency    | ⚠️ Add repository URL |
| **Credentials**     | ✅ None needed        | ✅ None needed        |
| **Publisher Setup** | ⚠️ ~30 min (one-time) | ✅ 2 minutes          |
| **Professional**    | ⭐⭐⭐⭐⭐            | ⭐⭐⭐⭐              |
| **Standard**        | ✅ Industry standard  | ⚠️ Third-party        |

## Recommendation

- **For professional/public libraries**: Use **Maven Central**
- **For quick testing/private use**: Use **JitPack**

## Quick Start: Maven Central

1. Create Sonatype account at https://issues.sonatype.org
2. Create JIRA ticket for namespace `com.signingauth`
3. Set up GPG signing
4. Follow `MAVEN_CENTRAL_PUBLISHING.md`

## Quick Start: JitPack

1. Push code to GitHub
2. Create release tag: `git tag v1.0.0 && git push origin v1.0.0`
3. Done! Users add JitPack repository and use your library

See `PUBLISHING.md` for details.
