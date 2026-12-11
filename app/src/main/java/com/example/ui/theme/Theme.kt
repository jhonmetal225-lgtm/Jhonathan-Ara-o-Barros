package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.LiturgicalColor

private fun buildLightColorScheme(liturgicalColor: LiturgicalColor): ColorScheme {
    return when (liturgicalColor) {
        LiturgicalColor.GREEN -> lightColorScheme(
            primary = LiturgicalGreenPrimary,
            onPrimary = Color.White,
            primaryContainer = LiturgicalGreenContainer,
            onPrimaryContainer = Color(0xFF0D2E1B),
            secondary = GoldSecondary,
            onSecondary = OnGold,
            secondaryContainer = GoldContainer,
            onSecondaryContainer = OnGoldContainer,
            tertiary = BurgundyPrimary,
            onTertiary = Color.White,
            tertiaryContainer = BurgundyContainer,
            onTertiaryContainer = OnBurgundyContainer,
            background = LiturgicalGreenBgLight,
            onBackground = InkOnSurface,
            surface = Color.White,
            onSurface = InkOnSurface,
            surfaceVariant = LiturgicalGreenSurfaceVariant,
            onSurfaceVariant = InkMuted,
            outline = Color(0xFFC5D3C9)
        )
        LiturgicalColor.WHITE -> lightColorScheme(
            primary = LiturgicalWhitePrimary,
            onPrimary = Color.White,
            primaryContainer = LiturgicalWhiteContainer,
            onPrimaryContainer = Color(0xFF332200),
            secondary = BurgundyPrimary,
            onSecondary = Color.White,
            secondaryContainer = BurgundyContainer,
            onSecondaryContainer = OnBurgundyContainer,
            tertiary = LiturgicalGreenPrimary,
            onTertiary = Color.White,
            tertiaryContainer = LiturgicalGreenContainer,
            onTertiaryContainer = Color(0xFF0D2E1B),
            background = LiturgicalWhiteBgLight,
            onBackground = Color(0xFF1F1B13),
            surface = Color.White,
            onSurface = Color(0xFF1F1B13),
            surfaceVariant = LiturgicalWhiteSurfaceVariant,
            onSurfaceVariant = Color(0xFF60594B),
            outline = Color(0xFFD8D0BE)
        )
        LiturgicalColor.PURPLE -> lightColorScheme(
            primary = LiturgicalPurplePrimary,
            onPrimary = Color.White,
            primaryContainer = LiturgicalPurpleContainer,
            onPrimaryContainer = Color(0xFF280B3B),
            secondary = GoldSecondary,
            onSecondary = OnGold,
            secondaryContainer = GoldContainer,
            onSecondaryContainer = OnGoldContainer,
            tertiary = LiturgicalGreenPrimary,
            onTertiary = Color.White,
            tertiaryContainer = LiturgicalGreenContainer,
            onTertiaryContainer = Color(0xFF0D2E1B),
            background = LiturgicalPurpleBgLight,
            onBackground = Color(0xFF1E1824),
            surface = Color.White,
            onSurface = Color(0xFF1E1824),
            surfaceVariant = LiturgicalPurpleSurfaceVariant,
            onSurfaceVariant = Color(0xFF5B5166),
            outline = Color(0xFFD2C7DF)
        )
        LiturgicalColor.RED -> lightColorScheme(
            primary = LiturgicalRedPrimary,
            onPrimary = Color.White,
            primaryContainer = LiturgicalRedContainer,
            onPrimaryContainer = Color(0xFF3C070D),
            secondary = GoldSecondary,
            onSecondary = OnGold,
            secondaryContainer = GoldContainer,
            onSecondaryContainer = OnGoldContainer,
            tertiary = LiturgicalGreenPrimary,
            onTertiary = Color.White,
            tertiaryContainer = LiturgicalGreenContainer,
            onTertiaryContainer = Color(0xFF0D2E1B),
            background = LiturgicalRedBgLight,
            onBackground = Color(0xFF221719),
            surface = Color.White,
            onSurface = Color(0xFF221719),
            surfaceVariant = LiturgicalRedSurfaceVariant,
            onSurfaceVariant = Color(0xFF625053),
            outline = Color(0xFFDEC7CA)
        )
        LiturgicalColor.ROSE -> lightColorScheme(
            primary = LiturgicalRosePrimary,
            onPrimary = Color.White,
            primaryContainer = LiturgicalRoseContainer,
            onPrimaryContainer = Color(0xFF3C0C20),
            secondary = GoldSecondary,
            onSecondary = OnGold,
            secondaryContainer = GoldContainer,
            onSecondaryContainer = OnGoldContainer,
            tertiary = LiturgicalPurplePrimary,
            onTertiary = Color.White,
            tertiaryContainer = LiturgicalPurpleContainer,
            onTertiaryContainer = Color(0xFF280B3B),
            background = LiturgicalRoseBgLight,
            onBackground = Color(0xFF22171D),
            surface = Color.White,
            onSurface = Color(0xFF22171D),
            surfaceVariant = LiturgicalRoseSurfaceVariant,
            onSurfaceVariant = Color(0xFF635058),
            outline = Color(0xFFDFC7D2)
        )
    }
}

private fun buildDarkColorScheme(liturgicalColor: LiturgicalColor): ColorScheme {
    return when (liturgicalColor) {
        LiturgicalColor.GREEN -> darkColorScheme(
            primary = Color(0xFF8FD9AE),
            onPrimary = Color(0xFF0B321E),
            primaryContainer = Color(0xFF1D4D33),
            onPrimaryContainer = Color(0xFFD5EEDD),
            secondary = DarkGoldSecondary,
            onSecondary = DarkOnGold,
            secondaryContainer = DarkGoldContainer,
            onSecondaryContainer = DarkOnGoldContainer,
            tertiary = DarkBurgundyPrimary,
            onTertiary = DarkOnBurgundy,
            tertiaryContainer = DarkBurgundyContainer,
            onTertiaryContainer = DarkOnBurgundyContainer,
            background = LiturgicalGreenBgDark,
            onBackground = AbbeyOnSurface,
            surface = LiturgicalGreenSurfaceDark,
            onSurface = AbbeyOnSurface,
            surfaceVariant = Color(0xFF22352A),
            onSurfaceVariant = AbbeyMuted,
            outline = Color(0xFF3B5144)
        )
        LiturgicalColor.WHITE -> darkColorScheme(
            primary = DarkGoldSecondary,
            onPrimary = DarkOnGold,
            primaryContainer = DarkGoldContainer,
            onPrimaryContainer = DarkOnGoldContainer,
            secondary = DarkBurgundyPrimary,
            onSecondary = DarkOnBurgundy,
            secondaryContainer = DarkBurgundyContainer,
            onSecondaryContainer = DarkOnBurgundyContainer,
            tertiary = DarkOliveTertiary,
            onTertiary = DarkOnOlive,
            tertiaryContainer = DarkOliveContainer,
            onTertiaryContainer = DarkOnOliveContainer,
            background = LiturgicalWhiteBgDark,
            onBackground = AbbeyOnSurface,
            surface = LiturgicalWhiteSurfaceDark,
            onSurface = AbbeyOnSurface,
            surfaceVariant = Color(0xFF302B22),
            onSurfaceVariant = AbbeyMuted,
            outline = Color(0xFF4D4538)
        )
        LiturgicalColor.PURPLE -> darkColorScheme(
            primary = Color(0xFFD6B5F2),
            onPrimary = Color(0xFF31134A),
            primaryContainer = Color(0xFF4A2568),
            onPrimaryContainer = Color(0xFFECDDF7),
            secondary = DarkGoldSecondary,
            onSecondary = DarkOnGold,
            secondaryContainer = DarkGoldContainer,
            onSecondaryContainer = DarkOnGoldContainer,
            tertiary = DarkOliveTertiary,
            onTertiary = DarkOnOlive,
            tertiaryContainer = DarkOliveContainer,
            onTertiaryContainer = DarkOnOliveContainer,
            background = LiturgicalPurpleBgDark,
            onBackground = AbbeyOnSurface,
            surface = LiturgicalPurpleSurfaceDark,
            onSurface = AbbeyOnSurface,
            surfaceVariant = Color(0xFF2E233B),
            onSurfaceVariant = AbbeyMuted,
            outline = Color(0xFF4A3C5B)
        )
        LiturgicalColor.RED -> darkColorScheme(
            primary = DarkBurgundyPrimary,
            onPrimary = DarkOnBurgundy,
            primaryContainer = DarkBurgundyContainer,
            onPrimaryContainer = DarkOnBurgundyContainer,
            secondary = DarkGoldSecondary,
            onSecondary = DarkOnGold,
            secondaryContainer = DarkGoldContainer,
            onSecondaryContainer = DarkOnGoldContainer,
            tertiary = DarkOliveTertiary,
            onTertiary = DarkOnOlive,
            tertiaryContainer = DarkOliveContainer,
            onTertiaryContainer = DarkOnOliveContainer,
            background = LiturgicalRedBgDark,
            onBackground = AbbeyOnSurface,
            surface = LiturgicalRedSurfaceDark,
            onSurface = AbbeyOnSurface,
            surfaceVariant = Color(0xFF372226),
            onSurfaceVariant = AbbeyMuted,
            outline = Color(0xFF55393E)
        )
        LiturgicalColor.ROSE -> darkColorScheme(
            primary = Color(0xFFF4B2CD),
            onPrimary = Color(0xFF471228),
            primaryContainer = Color(0xFF66223E),
            onPrimaryContainer = Color(0xFFFCE3ED),
            secondary = DarkGoldSecondary,
            onSecondary = DarkOnGold,
            secondaryContainer = DarkGoldContainer,
            onSecondaryContainer = DarkOnGoldContainer,
            tertiary = Color(0xFFD6B5F2),
            onTertiary = Color(0xFF31134A),
            tertiaryContainer = Color(0xFF4A2568),
            onTertiaryContainer = Color(0xFFECDDF7),
            background = LiturgicalRoseBgDark,
            onBackground = AbbeyOnSurface,
            surface = LiturgicalRoseSurfaceDark,
            onSurface = AbbeyOnSurface,
            surfaceVariant = Color(0xFF37222C),
            onSurfaceVariant = AbbeyMuted,
            outline = Color(0xFF563946)
        )
    }
}

val VigiliaShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VigiliaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    liturgicalColor: LiturgicalColor = LiturgicalColor.GREEN,
    content: @Composable () -> Unit
) {
    val targetScheme = if (darkTheme) {
        buildDarkColorScheme(liturgicalColor)
    } else {
        buildLightColorScheme(liturgicalColor)
    }

    val animatedBackground by animateColorAsState(
        targetValue = targetScheme.background,
        animationSpec = tween(420),
        label = "vigilia_bg_color"
    )
    val animatedPrimary by animateColorAsState(
        targetValue = targetScheme.primary,
        animationSpec = tween(420),
        label = "vigilia_primary_color"
    )

    val colorScheme = targetScheme.copy(
        background = animatedBackground,
        primary = animatedPrimary
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VigiliaTypography,
        shapes = VigiliaShapes,
        content = content
    )
}

