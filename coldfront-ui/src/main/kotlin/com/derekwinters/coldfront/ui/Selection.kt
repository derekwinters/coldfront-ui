package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * A checkbox on its own (COMP-170 to COMP-172, docs/spec/components.md): a `size.checkbox` box with
 * `radius.checkbox` corners, filled `accent` with an `onAccent` check when [checked], the resting
 * fill (`chip`, `bg` in a dialog, COMP-136) inside a `dim` outline when not. A tap reports
 * `!checked` to [onCheckedChange]; the checkbox draws [checked] and nothing else.
 * [contentDescription] is what a screen reader says, with the checked state; it must not be blank.
 * A checkbox beside its own label is a [CheckboxRow].
 */
@Composable
public fun Checkbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    requireLabel(contentDescription, "a checkbox's contentDescription")
    val interactions = remember { MutableInteractionSource() }
    val label = contentDescription
    Box(
        modifier = modifier
            .sizeIn(minWidth = SIZE_TOUCH_TARGET.dp, minHeight = SIZE_TOUCH_TARGET.dp)
            .semantics { this.contentDescription = label }
            .toggleable(
                value = checked,
                interactionSource = interactions,
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            ),
        contentAlignment = Alignment.Center,
    ) {
        CheckboxBox(checked, enabled, interactions)
    }
}

/**
 * A checkbox and its [label] (COMP-173 and COMP-174): a row as wide as it is allowed, the box of
 * [Checkbox] in a `size.touch-target` square at the start, then [label] in `TextRole.Body` and
 * `fg`. A tap anywhere on the row reports `!checked` to [onCheckedChange]; the row draws
 * [checked] and nothing else. It is one checkbox to a screen reader, named by [label], which must
 * not be blank.
 */
@Composable
public fun CheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    requireLabel(label, "a checkbox row's label")
    val interactions = remember { MutableInteractionSource() }
    LabelledRow(
        label = label,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                interactionSource = interactions,
                indication = null,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            ),
    ) {
        CheckboxBox(checked, enabled, interactions)
    }
}

/**
 * A choice of one of [options] (COMP-175 to COMP-177): radio buttons, each beside its label, laid
 * out [columns] to a row in equal widths, the whole as wide as it is allowed. The option at
 * [selectedIndex] is an `accent` circle with an `onAccent` dot; the others the resting fill
 * (`chip`, `bg` in a dialog, COMP-136) inside a `dim` outline; `null` selects none. A tap anywhere
 * on an option reports its index to [onSelect], the selected option's included; the caller owns
 * the selection. It is a selectable group of radio buttons to a screen reader, each named by its
 * label.
 */
@Composable
public fun RadioGroup(
    options: List<String>,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 1,
    enabled: Boolean = true,
) {
    require(options.isNotEmpty()) { "a radio group needs at least one of the options" }
    options.forEach { requireLabel(it, "a radio group's option") }
    require(columns >= 1) { "a radio group needs at least one column: columns is $columns" }
    require(selectedIndex == null || selectedIndex in options.indices) {
        "a radio group's selectedIndex must be one of the options' indices or null: $selectedIndex for ${options.size}"
    }
    Column(modifier = modifier.fillMaxWidth().selectableGroup()) {
        options.indices.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { index ->
                    RadioOption(
                        label = options[index],
                        selected = index == selectedIndex,
                        enabled = enabled,
                        onClick = { onSelect(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
                // A short last row keeps the full rows' option width.
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun RadioOption(label: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val interactions = remember { MutableInteractionSource() }
    LabelledRow(
        label = label,
        enabled = enabled,
        modifier = modifier.selectable(
            selected = selected,
            interactionSource = interactions,
            indication = null,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onClick,
        ),
    ) {
        val colors = ColdfrontTheme.colors
        SelectionMark(
            shape = CircleShape,
            size = SIZE_RADIO_BUTTON_DIAMETER,
            on = selected,
            enabled = enabled,
            interactions = interactions,
        ) {
            if (selected) {
                drawCircle(colors.onAccent.forState(enabled), radius = SIZE_RADIO_BUTTON_DOT.dp.toPx() / 2)
            }
        }
    }
}

/**
 * The row a [CheckboxRow] and a [RadioGroup] option share (COMP-173, COMP-175): at least
 * `size.touch-target` high, [mark] centred in a `size.touch-target` square at the start, then
 * [label] in `TextRole.Body` and `fg`, less `spacing.sm` at the end. [modifier] carries the action.
 */
@Composable
private fun LabelledRow(label: String, enabled: Boolean, modifier: Modifier, mark: @Composable () -> Unit) {
    Row(
        modifier = modifier.heightIn(min = SIZE_TOUCH_TARGET.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(SIZE_TOUCH_TARGET.dp), contentAlignment = Alignment.Center) { mark() }
        AppText(
            text = label,
            modifier = Modifier.weight(1f).padding(end = ColdfrontTheme.spacing.sm),
            role = TextRole.Body,
            color = ColdfrontTheme.colors.fg.forState(enabled),
        )
    }
}

/** The checkbox's box (COMP-170), with its check when [checked]. */
@Composable
private fun CheckboxBox(checked: Boolean, enabled: Boolean, interactions: MutableInteractionSource) {
    val colors = ColdfrontTheme.colors
    SelectionMark(
        shape = RoundedCornerShape(RADIUS_CHECKBOX.dp),
        size = SIZE_CHECKBOX,
        on = checked,
        enabled = enabled,
        interactions = interactions,
    ) {
        if (checked) drawCheck(colors.onAccent.forState(enabled))
    }
}

/**
 * The check (COMP-170), in [color], across the whole of this draw scope: from 22% across and 52%
 * down to 42% across and 72% down, and on to 78% across and 32% down, a `border.selection.width`
 * stroke with round ends and join. A checked menu item draws the same check (COMP-205).
 */
internal fun DrawScope.drawCheck(color: Color) {
    val w = size.width
    val h = size.height
    val check = Path().apply {
        moveTo(w * 0.22f, h * 0.52f)
        lineTo(w * 0.42f, h * 0.72f)
        lineTo(w * 0.78f, h * 0.32f)
    }
    drawPath(
        check,
        color,
        style = Stroke(
            width = BORDER_SELECTION_WIDTH.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}

/**
 * A checkbox's box or a radio button's circle: [shape], [size] dp across, `accent` with [onMark]
 * drawn over it when [on], the resting fill inside a `dim` outline `border.selection.width` wide
 * when not; the ripple for [interactions] in `onAccent` or `fg`.
 */
@Composable
private fun SelectionMark(
    shape: Shape,
    size: Int,
    on: Boolean,
    enabled: Boolean,
    interactions: MutableInteractionSource,
    onMark: DrawScope.() -> Unit,
) {
    val colors = ColdfrontTheme.colors
    val fill = if (on) colors.accent else inputRestingFill()
    val outline = if (on) Modifier else Modifier.border(BORDER_SELECTION_WIDTH.dp, colors.dim.forState(enabled), shape)
    Box(
        Modifier
            .size(size.dp)
            .clip(shape)
            .background(fill.forState(enabled))
            .then(outline)
            .drawWithContent {
                drawContent()
                onMark()
            }
            .indication(interactions, ripple(color = if (on) colors.onAccent else colors.fg)),
    )
}
