plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    `maven-publish`
    signing  // Required for Maven Central
}

android {
    namespace = "com.signingauth.googlesignin"
    compileSdk = 36

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.google.signin)
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

// Publishing configuration
afterEvaluate {
    publishing {
        repositories {
            // Maven Central (Sonatype OSSRH) - No credentials needed for users!
            maven {
                name = "OSSRH"
                url = uri("https://s01.oss.sonatype.org/service/local/staging/deploy/maven2/")
                credentials {
                    username = project.findProperty("ossrhUsername") as String?
                    password = project.findProperty("ossrhPassword") as String?
                }
            }
            
            // GitHub Packages repository (optional - requires credentials for users)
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
                    url.set("https://github.com/yourusername/AuthSigning")
                    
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
                        connection.set("scm:git:git://github.com/yourusername/AuthSigning.git")
                        developerConnection.set("scm:git:ssh://github.com:yourusername/AuthSigning.git")
                        url.set("https://github.com/yourusername/AuthSigning/tree/main")
                    }
                }
            }
        }
    }
    
    // Signing configuration for Maven Central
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

