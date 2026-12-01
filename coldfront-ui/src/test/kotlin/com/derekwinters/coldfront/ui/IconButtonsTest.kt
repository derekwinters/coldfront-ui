package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * `StatusIconButton`, `TransportIconButton` and `FabIconButton` (docs/spec/components.md, COMP-010
 * to COMP-013 and COMP-020 to COMP-024), inside a theme of [TestColors] (COMP-024). [SquareIcon]
 * fills its 24dp box, so the pixel at a button's centre is its icon's tint.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconButtonsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column(Modifier.background(colors.bg).padding(16.dp)) { content() }
            }
        }
    }

    private fun button(description: String) = composeRule.onNode(hasContentDescription(description) and hasClickAction())

    /** Asserts the button is drawn [drawn] across, in [fill] around an icon tinted [tint]. */
    private fun assertDrawn(description: String, drawn: Dp, fill: Color, tint: Color) {
        val image = button(description).captureToImage()
        assertEquals("$description drawn width", drawn.value, image.drawnWidthPx(colors.bg) / density, 1.5f)
        assertColorNear("$description icon", tint, image.centre())
        // Halfway between the icon's edge (12dp from the centre) and the drawn edge.
        val x = image.width / density / 2 - (12 + drawn.value / 2) / 2
        assertColorNear("$description fill", fill, image.pixelAt(x.dp, (image.height / density / 2).dp, density))
    }

    // COMP-010
    @Test
    fun statusIconButtonIsAChipCircleOfItsSizeWithAnFgIcon() {
        show { StatusIconButton(SquareIcon, "Settings", onClick = {}) }
        assertDrawn("Settings", 38.dp, colors.chip, colors.fg)
        // A circle: the touch target's corner is not drawn.
        val image = button("Settings").captureToImage()
        assertColorNear("corner", colors.bg, image.pixelAt(1.dp, 1.dp, density))
    }

    // COMP-011
    @Test
    fun transportIconButtonIsAChipCircleOfItsSizeWithAnFgIcon() {
        show { TransportIconButton(SquareIcon, "Pause", onClick = {}) }
        assertDrawn("Pause", 50.dp, colors.chip, colors.fg)
        val image = button("Pause").captureToImage()
        assertColorNear("corner", colors.bg, image.pixelAt(1.dp, 1.dp, density))
    }

    // COMP-012: a rounded square, so 3dp in from its corner along the diagonal is still outside it
    // (the 16dp radius), and the middle of its left edge is filled.
    @Test
    fun fabIconButtonIsAnAccentSquareOfItsSizeWithAnOnAccentIcon() {
        show { FabIconButton(SquareIcon, "New preset", onClick = {}) }
        assertDrawn("New preset", 56.dp, colors.accent, colors.onAccent)
        val image = button("New preset").captureToImage()
        assertColorNear("rounded corner", colors.bg, image.pixelAt(2.dp, 2.dp, density))
        assertColorNear("square edge", colors.accent, image.pixelAt(1.dp, 28.dp, density))
    }

    // COMP-013
    @Test
    fun contentDescriptionLabelsTheClickableNode() {
        show {
            StatusIconButton(SquareIcon, "Settings", onClick = {})
            TransportIconButton(SquareIcon, "Resume", onClick = {})
            FabIconButton(SquareIcon, "Add drink", onClick = {})
        }
        for (description in listOf("Settings", "Resume", "Add drink")) {
            val node = button(description).fetchSemanticsNode()
            assertEquals(listOf(description), node.config[SemanticsProperties.ContentDescription])
        }
    }

    /** Composing [control] fails with an IllegalArgumentException that names contentDescription. */
    private fun assertBlankFails(control: @Composable () -> Unit) {
        val thrown = runCatching { composeRule.setContent { ColdfrontTheme(colors = colors) { control() } } }
            .exceptionOrNull()
        val cause = generateSequence(thrown) { it.cause }.firstOrNull { it is IllegalArgumentException }
        assertTrue("expected an IllegalArgumentException, got $thrown", cause != null)
        assertTrue(cause!!.message.orEmpty(), cause.message.orEmpty().contains("contentDescription"))
    }

    // COMP-013
    @Test
    fun aBlankContentDescriptionFailsForStatus() = assertBlankFails { StatusIconButton(SquareIcon, " ", onClick = {}) }

    // COMP-013
    @Test
    fun aBlankContentDescriptionFailsForTransport() = assertBlankFails { TransportIconButton(SquareIcon, "", onClick = {}) }

    // COMP-013
    @Test
    fun aBlankContentDescriptionFailsForFab() = assertBlankFails { FabIconButton(SquareIcon, "\t", onClick = {}) }

    // COMP-020
    @Test
    fun aClickCallsOnClickOnce() {
        val clicks = mutableListOf<String>()
        show {
            StatusIconButton(SquareIcon, "Settings", onClick = { clicks += "status" })
            TransportIconButton(SquareIcon, "Pause", onClick = { clicks += "transport" })
            FabIconButton(SquareIcon, "Add", onClick = { clicks += "fab" })
        }
        listOf("Settings", "Pause", "Add").forEach { button(it).performClick() }
        assertEquals(listOf("status", "transport", "fab"), clicks)
    }

    // COMP-020
    @Test
    fun aDisabledIconButtonIgnoresClicks() {
        var clicks = 0
        show {
            StatusIconButton(SquareIcon, "Settings", onClick = { clicks++ }, enabled = false)
            TransportIconButton(SquareIcon, "Pause", onClick = { clicks++ }, enabled = false)
            FabIconButton(SquareIcon, "Add", onClick = { clicks++ }, enabled = false)
        }
        listOf("Settings", "Pause", "Add").forEach { button(it).performClick() }
        assertEquals(0, clicks)
    }

    // COMP-021
    @Test
    fun eachIconButtonIsOneButtonNodeWithItsEnabledState() {
        show {
            StatusIconButton(SquareIcon, "Settings", onClick = {})
            TransportIconButton(SquareIcon, "Pause", onClick = {}, enabled = false)
            FabIconButton(SquareIcon, "Add", onClick = {})
        }
        for (description in listOf("Settings", "Pause", "Add")) {
            assertEquals(description, Role.Button, button(description).fetchSemanticsNode().config[SemanticsProperties.Role])
        }
        button("Settings").assertIsEnabled()
        button("Pause").assertIsNotEnabled()
        button("Add").assertIsEnabled()
    }

    // COMP-022
    @Test
    fun everyIconButtonHasTheMinimumTouchTarget() {
        show {
            StatusIconButton(SquareIcon, "Settings", onClick = {})
            TransportIconButton(SquareIcon, "Pause", onClick = {})
            FabIconButton(SquareIcon, "Add", onClick = {}, enabled = false)
        }
        for (description in listOf("Settings", "Pause", "Add")) button(description).assertTouchTargetAtLeast(48.dp)
    }

    // COMP-022: the status button is drawn 38dp across in a 48dp target; its corner, outside the
    // circle, still takes the click.
    @Test
    fun aClickOutsideTheDrawnCircleStillCounts() {
        var clicks = 0
        show { StatusIconButton(SquareIcon, "Settings", onClick = { clicks++ }) }
        button("Settings").performTouchInput { click(Offset(1.dp.toPx(), 1.dp.toPx())) }
        assertEquals(1, clicks)
    }

    // COMP-023
    @Test
    fun aDisabledIconButtonDrawsFillAndIconAtTheDisabledOpacity() {
        show {
            StatusIconButton(SquareIcon, "Settings", onClick = {}, enabled = false)
            TransportIconButton(SquareIcon, "Pause", onClick = {}, enabled = false)
            FabIconButton(SquareIcon, "Add", onClick = {}, enabled = false)
        }
        val chip = disabled(colors.chip, colors.bg)
        val accent = disabled(colors.accent, colors.bg)
        assertDrawnDisabled("Settings", chip, disabled(colors.fg, chip))
        assertDrawnDisabled("Pause", chip, disabled(colors.fg, chip))
        assertDrawnDisabled("Add", accent, disabled(colors.onAccent, accent))
    }

    private fun assertDrawnDisabled(description: String, fill: Color, tint: Color) {
        val image = button(description).captureToImage()
        assertColorNear("$description icon", tint, image.centre())
        val x = image.width / density / 2 - 16
        assertColorNear("$description fill", fill, image.pixelAt(x.dp, (image.height / density / 2).dp, density))
    }
}
