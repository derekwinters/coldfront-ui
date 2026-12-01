import kotlinx.kover.gradle.plugin.dsl.AggregationType
import kotlinx.kover.gradle.plugin.dsl.CoverageUnit
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

// The Android library every app depends on: Maven com.derekwinters.coldfront:coldfront-ui, Kotlin
// package com.derekwinters.coldfront.ui (docs/spec/build.md).
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kover)
    alias(libs.plugins.roborazzi)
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
