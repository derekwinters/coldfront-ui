import kotlinx.kover.gradle.plugin.dsl.AggregationType
import kotlinx.kover.gradle.plugin.dsl.CoverageUnit
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

// The Android library every app depends on: Maven com.derekwinters.coldfront:coldfront-ui, Kotlin
// package com.derekwinters.coldfront.ui (docs/spec/build.md, docs/spec/publishing.md).
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kover)
    alias(libs.plugins.roborazzi)
    `maven-publish`
}

android {
    namespace = "com.derekwinters.coldfront.ui"
    // BUILD-001: the floor the consuming apps build at. Raising either is a breaking change.
    compileSdk = 35

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    // PUB-002: one publication, the release AAR with its sources jar.
    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }

    testOptions {
        unitTests {
            // Robolectric needs the merged resources and manifest to host a composition.
            isIncludeAndroidResources = true
        }
    }
}

kotlin {
    // BUILD-002: every public declaration states its visibility and type.
    explicitApi()
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        // BUILD-003: the metadata the library ships stays readable by the consumers' Kotlin 2.0.21
        // compiler even when this build's own Kotlin is upgraded. KotlinMetadataTest checks it.
        languageVersion.set(KotlinVersion.KOTLIN_2_0)
        apiVersion.set(KotlinVersion.KOTLIN_2_0)
    }
}

// BUILD-011: 100% line coverage of the library's own code, over every unit test (debug and
// release). `koverVerify` fails the build below it; `koverHtmlReport` shows which line is missing.
kover {
    reports {
        total {
            verify {
                rule("100% line coverage") {
                    bound {
                        minValue.set(100)
                        coverageUnits.set(CoverageUnit.LINE)
                        aggregationForGroup.set(AggregationType.COVERED_PERCENTAGE)
                    }
                }
            }
        }
    }
}

// BUILD-012: reference images live in the docs site, under docs/screenshots/, so the specification
// and the gallery show the committed images themselves. `verifyRoborazziDebug` (what CI runs)
// compares against them; `recordRoborazziDebug` rewrites them, only when a person asks.
roborazzi {
    outputDir.set(rootProject.layout.projectDirectory.dir("docs/screenshots"))
}

tasks.withType<Test>().configureEach {
    // BUILD-010: CI points Robolectric at an unreachable repository for the gating run, so a cold
    // android-all cache fails loudly instead of downloading. Unset locally, where Robolectric
    // downloads the jar as usual.
    providers.environmentVariable("ROBOLECTRIC_DEPENDENCY_REPO_URL").orNull?.let { repoUrl ->
        systemProperty("robolectric.dependency.repo.url", repoUrl)
    }
    testLogging {
        events("passed", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showCauses = true
        showStackTraces = true
    }
}

// PUB-001: version.txt is the only version. release-please writes it and nothing else does; there
// is no -Pversion override, so a release can only publish the version its tag names (PUB-021).
val releaseVersion: String =
    providers.fileContents(rootProject.layout.projectDirectory.file("version.txt")).asText.get().trim()

publishing {
    publications {
        register<MavenPublication>("release") {
            groupId = "com.derekwinters.coldfront"
            artifactId = "coldfront-ui"
            version = releaseVersion
            // AGP creates the `release` component once the project is evaluated. Its POM maps `api`
            // to compile scope and `implementation` to runtime (PUB-004, PUB-005).
            afterEvaluate { from(components["release"]) }
            // PUB-003
            pom {
                name.set("coldfront-ui")
                description.set(
                    "The shared UI design system for Derek's apps: Jetpack Compose components and " +
                        "brand themes built from one token source.",
                )
                url.set("https://github.com/derekwinters/coldfront-ui")
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }
                developers {
                    developer {
                        id.set("derekwinters")
                        name.set("Derek Winters")
                    }
                }
                scm {
                    connection.set("scm:git:https://github.com/derekwinters/coldfront-ui.git")
                    developerConnection.set("scm:git:ssh://git@github.com/derekwinters/coldfront-ui.git")
                    url.set("https://github.com/derekwinters/coldfront-ui")
                }
            }
        }
    }
    repositories {
        // PUB-022: a release publishes here with the workflow's GITHUB_TOKEN, passed as the
        // GitHubPackagesUsername and GitHubPackagesPassword Gradle properties. Only a task that
        // publishes to this repository asks for them.
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/derekwinters/coldfront-ui")
            credentials(PasswordCredentials::class)
        }
        // PUB-030: the dry run stages the same publication here, under the build directory, and
        // checks it (.github/scripts/check_publication.py). Not ~/.m2, which CI caches for
        // Robolectric.
        maven {
            name = "Staging"
            url = uri(layout.buildDirectory.dir("staging-repo"))
        }
    }
}

dependencies {
    // The public API exposes Compose types (Dp, Color, TextStyle, CompositionLocal), so Compose is `api`. The
    // BOM is `api` too, so an app resolves at least the Compose this library was built against.
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui.unit)
    api(libs.androidx.compose.ui.graphics)
    api(libs.androidx.compose.ui.text)

    // Foundation draws every component, and the screen layouts' content slots are its scopes
    // (LazyListScope, BoxScope, ColumnScope: docs/spec/components.md §13), so it is `api` too.
    api(libs.androidx.compose.foundation)

    // Decision 9 in #1: Material 3 is an implementation detail, never `api` (docs/spec/build.md).
    implementation(libs.androidx.compose.material3)

    testImplementation(libs.junit)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.foundation)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    // testImplementation, not debugImplementation: the release unit tests need the compose test
    // rule's host activity in their merged manifest too.
    testImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
}
