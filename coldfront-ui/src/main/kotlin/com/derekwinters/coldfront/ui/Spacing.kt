package com.derekwinters.coldfront.ui

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The 4dp-base spacing scale (TOK-001): `xs` 4, `sm` 8, `md` 12, `lg` 16, `xl` 20, `xxl` 24.
 * Padding and gaps come from these six steps; read them from [LocalSpacing], never from a literal.
 */
@Immutable
public data class Spacing(
    public val xs: Dp = 4.dp,
    public val sm: Dp = 8.dp,
    public val md: Dp = 12.dp,
    public val lg: Dp = 16.dp,
    public val xl: Dp = 20.dp,
    public val xxl: Dp = 24.dp,
) {
    public companion object {
        /** The default scale. */
        public val Default: Spacing = Spacing()
    }
}

/**
 * The spacing scale in composition (TOK-010, TOK-011): [Spacing.Default] unless a
 * `CompositionLocalProvider` above provides another.
 */
public val LocalSpacing: ProvidableCompositionLocal<Spacing> = staticCompositionLocalOf {
    Spacing.Default
}
