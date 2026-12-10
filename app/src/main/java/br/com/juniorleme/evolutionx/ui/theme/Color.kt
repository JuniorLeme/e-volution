package br.com.juniorleme.evolutionx.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Especificação UI/UX v2.0, p. 3.

// Tema escuro
internal val DarkPrimary = Color(0xFFC6FF00)
internal val DarkOnPrimary = Color(0xFF192300)
internal val DarkPrimaryContainer = Color(0xFF2F3D00)
internal val DarkOnPrimaryContainer = Color(0xFFC6FF00)
internal val DarkBackground = Color(0xFF101114)
internal val DarkSurface = Color(0xFF191B20)
internal val DarkContainer = Color(0xFF262930)
internal val DarkContainerHighest = Color(0xFF2F333C)
internal val DarkOnSurface = Color(0xFFF4F5F7)
internal val DarkSecondary = Color(0xFFC2C7CF)
internal val DarkOutline = Color(0xFF717985)
internal val DarkOnSurfaceVariant = Color(0xFFB2B8C2)
internal val DarkError = Color(0xFFB42318)
internal val DarkErrorContainer = Color(0xFF3A1F1F)
internal val DarkOnErrorContainer = Color(0xFFF87171)

// Tema claro
internal val LightPrimary = Color(0xFF466500)
internal val LightOnPrimary = Color(0xFFFFFFFF)
internal val LightPrimaryContainer = Color(0xFFE7F7B1)
internal val LightOnPrimaryContainer = Color(0xFF1B2600)
internal val LightBackground = Color(0xFFF5F6F8)
internal val LightSurface = Color(0xFFFFFFFF)
internal val LightContainer = Color(0xFFE7E9ED)
internal val LightContainerHighest = Color(0xFFDDE0E6)
internal val LightOnSurface = Color(0xFF181B20)
internal val LightSecondary = Color(0xFF4D5561)
internal val LightOutline = Color(0xFF717985)
internal val LightOnSurfaceVariant = Color(0xFF4D5561)
internal val LightError = Color(0xFFB42318)
internal val LightErrorContainer = Color(0xFFFBE4E1)
internal val LightOnErrorContainer = Color(0xFF7A1A12)

/**
 * Cores semânticas separadas do esquema do Material. Estados sempre combinam
 * texto, símbolo e cor; a cor nunca é o único indicador.
 */
@Immutable
data class EvolutionColors(
    val evolution: Color,
    val stagnation: Color,
    val regression: Color,
    val information: Color,
    val record: Color,
)

internal val DarkEvolutionColors = EvolutionColors(
    evolution = Color(0xFF4ADE80),
    stagnation = Color(0xFFFBBF24),
    regression = Color(0xFFF87171),
    information = Color(0xFF60A5FA),
    record = Color(0xFFC4B5FD),
)

// Variantes escuras para contraste mínimo de 4,5:1 sobre superfícies claras.
internal val LightEvolutionColors = EvolutionColors(
    evolution = Color(0xFF15803D),
    stagnation = Color(0xFFB45309),
    regression = Color(0xFFB91C1C),
    information = Color(0xFF1D4ED8),
    record = Color(0xFF6D28D9),
)
