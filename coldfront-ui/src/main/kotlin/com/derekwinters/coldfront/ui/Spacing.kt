package com.derekwinters.coldfront.ui

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The 4dp-base spacing scale (TOK-001): `xs` 4, `sm` 8, `md` 12, `lg` 16, `xl` 20, `xxl` 24.
 * Padding and gaps come from these six steps; read them from [LocalSpacing], never from a literal.
 *
 * The defaults are the shared `spacing` tokens (TOK-031), generated into `GeneratedTokens.kt`
 * from `tokens/shared/spacing.json` (TOK-050): change the token, not these lines.
 */
@Immutable
public data class Spacing(
    public val xs: Dp = SPACING_XS.dp,
    public val sm: Dp = SPACING_SM.dp,
    public val md: Dp = SPACING_MD.dp,
    public val lg: Dp = SPACING_LG.dp,
    public val xl: Dp = SPACING_XL.dp,
    public val xxl: Dp = SPACING_XXL.dp,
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
