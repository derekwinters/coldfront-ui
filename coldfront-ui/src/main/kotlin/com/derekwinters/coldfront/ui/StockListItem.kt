package com.derekwinters.coldfront.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * A plain list row (COMP-110 and COMP-111, docs/spec/components.md): [headline] in `TextRole.Body`,
 * [supportingText] under it in `TextRole.Meta`, and [trailingContent] — a `Toggle`, a value — at
 * the end edge, in a row at least 56dp high (72dp with supporting text) with no fill of its own.
 * The two lines of text are one node to a screen reader; the trailing content keeps its own.
 *
 * Drawn with Compose Foundation, not Material's `ListItem`, so it reads the theme's roles directly.
 */
@Composable
public fun StockListItem(
    headline: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val spacing = ColdfrontTheme.spacing
    val minHeight = if (supportingText == null) SIZE_LIST_ITEM_ONE_LINE else SIZE_LIST_ITEM_TWO_LINE
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight.dp)
            .padding(horizontal = spacing.lg, vertical = spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
            AppText(headline, role = TextRole.Body)
            if (supportingText != null) {
                AppText(supportingText, role = TextRole.Meta)
            }
        }
        if (trailingContent != null) {
            Box(Modifier.padding(start = spacing.lg), contentAlignment = Alignment.Center) { trailingContent() }
        }
    }
}
