package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/**
 * The library's one overlay (COMP-130 to COMP-135, docs/spec/components.md): a modal dialog in a
 * window of its own, [title] over a body — exactly one of [text], a sentence, or [content], the
 * caller's own composable — over its actions: [cancelText], if given, then [confirmText] at the end
 * edge, a `PrimaryButton`, or a `DestructiveButton` when [isConfirmDestructive], disabled while
 * [confirmEnabled] is false.
 *
 * It never closes itself. The affirmative calls [onConfirm]; cancel calls [onCancel], or
 * [onDismissRequest] without one; the back gesture and a tap outside call [onDismissRequest]. The
 * dialog is shown for as long as the caller composes it.
 */
@Composable
public fun AlertDialog(
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    content: (@Composable () -> Unit)? = null,
    cancelText: String? = null,
    onCancel: (() -> Unit)? = null,
    isConfirmDestructive: Boolean = false,
    confirmEnabled: Boolean = true,
) {
    require((text == null) != (content == null)) { "an AlertDialog takes exactly one of text and content" }
    requireLabel(title, "a dialog's title")
    requireLabel(confirmText, "a dialog's affirmative text")
    if (cancelText != null) requireLabel(cancelText, "a dialog's cancel text")
    Dialog(onDismissRequest = onDismissRequest) {
        DialogPanel(
            title = title,
            confirmText = confirmText,
            onConfirm = onConfirm,
            onCancel = onCancel ?: onDismissRequest,
            modifier = modifier,
            text = text,
            content = content,
            cancelText = cancelText,
            isConfirmDestructive = isConfirmDestructive,
            confirmEnabled = confirmEnabled,
        )
    }
}

/**
 * What [AlertDialog]'s window holds (COMP-130 to COMP-132): a `chip` panel with `radius.dialog`
 * corners, padded `spacing.xxl`, `size.dialog.min-width` to `max-width` wide, the body taking the
 * height the title and the actions leave; an input in [content] rests on `bg` (COMP-136). Drawn in place by the feedback screenshots.
 */
@Composable
internal fun DialogPanel(
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    content: (@Composable () -> Unit)? = null,
    cancelText: String? = null,
    isConfirmDestructive: Boolean = false,
    confirmEnabled: Boolean = true,
) {
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier
            .widthIn(min = SIZE_DIALOG_MIN_WIDTH.dp, max = SIZE_DIALOG_MAX_WIDTH.dp)
            .clip(RoundedCornerShape(RADIUS_DIALOG.dp))
            .background(colors.chip)
            .padding(spacing.xxl),
    ) {
        AppText(text = title, modifier = Modifier.semantics { heading() }, role = TextRole.Title)
        Box(Modifier.weight(1f, fill = false).padding(top = spacing.lg, bottom = spacing.xxl)) {
            if (content != null) {
                CompositionLocalProvider(LocalOnChipSurface provides true, content = content)
            } else {
                AppText(text = text.orEmpty(), color = colors.dim)
            }
        }
        Row(
            modifier = Modifier.align(Alignment.End),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (cancelText != null) {
                LabelledButton(cancelText, onCancel, Modifier, enabled = true, fill = colors.chip, ink = colors.dim, dashedOutline = null)
            }
            if (isConfirmDestructive) {
                DestructiveButton(confirmText, onConfirm, enabled = confirmEnabled)
            } else {
                PrimaryButton(confirmText, onConfirm, enabled = confirmEnabled)
            }
        }
    }
}
