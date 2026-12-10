package br.com.juniorleme.evolutionx.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Formas da marca (especificação UI/UX v2.0, p. 29–30). */
object EvolutionShapes {
    /** Cards de destaque: chanfro de 16 dp. */
    val Hero = CutCornerShape(16.dp)

    /** Cards comuns. */
    val Card = RoundedCornerShape(12.dp)

    /** Campos de formulário. */
    val Field = RoundedCornerShape(8.dp)

    /** Bottom sheets. */
    val Sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
}

internal val MaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
