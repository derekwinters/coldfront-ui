package com.derekwinters.coldfront.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * What a [Banner] reports (COMP-252), each drawn as its own icon in a role that already exists:
 * [Info] in `accent`, [Success] in `success`, [Warning] in `warning` and [Error] in `destructive`.
 */
public enum class BannerTone {
    /** Something the user may act on: no trip under way. A filled circle holding an *i*. */
    Info,

    /** Something that went as asked: settings saved. A filled circle holding a check. */
    Success,

    /** Something that limits what works: notifications are off. A filled triangle holding an *!*. */
    Warning,

    /** Something that failed or is unavailable: offline, a save that failed. A filled circle holding an *!*. */
    Error,
}

/** A [Banner]'s one action (COMP-250): a `TextButton` of [label], calling [onClick]. */
public class BannerAction(
    public val label: String,
    public val onClick: () -> Unit,
)

/**
 * A screen's banner, which `ListLayout` and `FormLayout` draw under their header (COMP-124): a
 * [Banner] of [text], [tone] and [action].
 */
public class ScreenBanner(
    public val text: String,
    public val tone: BannerTone = BannerTone.Info,
    public val action: BannerAction? = null,
)

/**
 * A status the screen reports (COMP-250 to COMP-253, docs/spec/components.md §24): offline, a
 * permission that is off, a save that failed or succeeded. A row as wide as it is allowed on the
 * resting fill (`chip` on a screen, `bg` in a card or a dialog) with `radius.card` corners: the
 * [tone]'s icon in its role, [text] in `Body` and `fg`, wrapping, and [action], if any, as a
 * `TextButton` at the end.
 *
 * To a screen reader it is its text, a polite live region announced when it appears or changes;
 * the icon is decoration, so the text says what happened. It takes no tap; only its action does.
 * It never hides itself, and it is laid out where it is composed, never over other content.
 * Neither [text] nor the action's label may be blank.
 */
@Composable
public fun Banner(
    text: String,
    modifier: Modifier = Modifier,
    tone: BannerTone = BannerTone.Info,
    action: BannerAction? = null,
) {
    requireLabel(text, "the banner's text")
    if (action != null) requireLabel(action.label, "the banner's action label")
    val spacing = ColdfrontTheme.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SIZE_TOUCH_TARGET.dp)
            .clip(RoundedCornerShape(RADIUS_CARD.dp))
            .background(inputRestingFill())
            .padding(start = spacing.md, end = if (action == null) spacing.md else spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            imageVector = tone.icon,
            contentDescription = null,
            modifier = Modifier.size(SIZE_ICON.dp),
            colorFilter = ColorFilter.tint(tone.color()),
        )
        AppText(
            text = text,
            modifier = Modifier
                .weight(1f)
                .padding(start = spacing.md, top = spacing.md, bottom = spacing.md)
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
        if (action != null) TextButton(action.label, action.onClick)
    }
}

/** The role a [BannerTone]'s icon is drawn in (COMP-252). */
@Composable
private fun BannerTone.color(): Color {
    val colors = ColdfrontTheme.colors
    return when (this) {
        BannerTone.Info -> colors.accent
        BannerTone.Success -> colors.success
        BannerTone.Warning -> colors.warning
        BannerTone.Error -> colors.destructive
    }
}

private val BannerTone.icon: ImageVector
    get() = when (this) {
        BannerTone.Info -> InfoIcon
        BannerTone.Success -> SuccessIcon
        BannerTone.Warning -> WarningIcon
        BannerTone.Error -> ErrorIcon
    }

/*
 * The four tone icons (COMP-252), Material's filled info, check-circle, warning and error shapes
 * on its 24-unit grid. Each is filled even-odd, so the mark inside is a hole the banner's fill
 * shows through, and drawn black: the banner tints it.
 */
private const val CIRCLE = "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2z"

internal val InfoIcon: ImageVector = toneIcon("ColdfrontInfo", "${CIRCLE}M13,17h-2v-6h2v6zM13,9h-2V7h2v2z")

internal val SuccessIcon: ImageVector =
    toneIcon("ColdfrontSuccess", "${CIRCLE}M10,17l-5,-5 1.41,-1.41L10,14.17l7.59,-7.59L19,8l-9,9z")

internal val WarningIcon: ImageVector = toneIcon("ColdfrontWarning", "M1,21h22L12,2 1,21zM13,18h-2v-2h2v2zM13,14h-2v-4h2v4z")

internal val ErrorIcon: ImageVector = toneIcon("ColdfrontError", "${CIRCLE}M13,17h-2v-2h2v2zM13,13h-2V7h2v6z")

private fun toneIcon(name: String, pathData: String): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = SIZE_ICON.dp,
    defaultHeight = SIZE_ICON.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).addPath(
    pathData = addPathNodes(pathData),
    pathFillType = PathFillType.EvenOdd,
    fill = SolidColor(Color.Black),
).build()
