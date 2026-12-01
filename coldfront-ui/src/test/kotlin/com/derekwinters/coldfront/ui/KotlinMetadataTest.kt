package com.derekwinters.coldfront.ui

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * BUILD-003 (docs/spec/build.md): the library's classes carry Kotlin metadata no newer than 2.0,
 * so the consuming apps' Kotlin 2.0.21 compiler can read them. Reads the `@Metadata` annotation the
 * compiler wrote on a class the library ships.
 */
class KotlinMetadataTest {

    @Test
    fun shippedClassesCarryKotlinTwoZeroMetadata() {
        val shipped = listOf(Spacing::class.java, Class.forName("com.derekwinters.coldfront.ui.SpacingKt"))
        shipped.forEach { type ->
            val metadata = type.getAnnotation(Metadata::class.java)
            val version = metadata.metadataVersion
            assertTrue(
                "${type.name} carries Kotlin metadata ${version.joinToString(".")}, newer than 2.0",
                version[0] < 2 || (version[0] == 2 && version[1] == 0),
            )
        }
    }
}
