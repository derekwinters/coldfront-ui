package com.derekwinters.coldfront.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Equal-width chips for choosing one ([multiSelect] false: radio buttons in a selectable group) or
 * several ([multiSelect] true: checkboxes) of a few short [options], [columns] to a row (COMP-070 to
 * COMP-074, docs/spec/components.md). A chip for which [isSelected] is true has an `accent` fill and
 * an `onAccent` `BodyStrong` label; the others a `chip` fill (`bg` in a dialog, COMP-136) and an `fg` `Body` label. A tap reports
 * the chip's index to [onToggle]; the caller owns the selection. [descriptions], when given, replace
 * each chip's label for accessibility ("Monday" for "M").
 */
@Composable
public fun ChoiceChips(
    options: List<String>,
    isSelected: (Int) -> Boolean,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    multiSelect: Boolean = false,
    columns: Int = options.size,
    descriptions: List<String>? = null,
    enabled: Boolean = true,
) {
    require(options.isNotEmpty()) { "choice chips need at least one of the options" }
    require(columns >= 1) { "choice chips need at least one column: columns is $columns" }
    require(descriptions == null || descriptions.size == options.size) {
        "choice chips' descriptions must be one per option: ${descriptions?.size} for ${options.size}"
    }
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.then(if (multiSelect) Modifier else Modifier.selectableGroup()),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        options.indices.chunked(columns).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                row.forEach { index ->
                    Chip(
                        label = options[index],
                        description = descriptions?.get(index),
                        selected = isSelected(index),
                        multiSelect = multiSelect,
                        enabled = enabled,
                        onClick = { onToggle(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
                // A short last row keeps the full rows' chip width.
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** One chip: drawn as tall as its 48dp target, the whole of which takes the tap (COMP-070). */
@Composable
private fun Chip(
    label: String,
    description: String?,
    selected: Boolean,
    multiSelect: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    val ink = if (selected) colors.onAccent else colors.fg
    ControlFrame(
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(RADIUS_CHIP.dp),
        fill = if (selected) colors.accent else inputRestingFill(),
        dashedOutline = null,
        ink = ink,
        drawn = Modifier.fillMaxWidth().defaultMinSize(minHeight = SIZE_TOUCH_TARGET.dp),
        action = { interactions ->
            val labelled = if (description == null) Modifier else Modifier.semantics { contentDescription = description }
            labelled.then(
                if (multiSelect) {
                    Modifier.toggleable(
                        value = selected,
                        interactionSource = interactions,
                        indication = null,
                        enabled = enabled,
                        role = Role.Checkbox,
                        onValueChange = { onClick() },
                    )
                } else {
                    Modifier.selectable(
                        selected = selected,
                        interactionSource = interactions,
                        indication = null,
                        enabled = enabled,
                        role = Role.RadioButton,
                        onClick = onClick,
                    )
                },
            )
        },
    ) {
        AppText(
            text = label,
            modifier = Modifier
                .padding(horizontal = spacing.xs, vertical = spacing.sm)
                .then(if (description == null) Modifier else Modifier.clearAndSetSemantics {}),
            role = if (selected) TextRole.BodyStrong else TextRole.Body,
            color = ink.forState(enabled),
            textAlign = TextAlign.Center,
        )
    }
}
