package br.com.juniorleme.evolutionx.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Símbolo simplificado da marca: o "V" da evolução (especificação UI/UX v2.0, p. 28). */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Canvas(modifier = modifier.size(size).clearAndSetSemantics { }) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(0.06f * w, 0.12f * h)
            lineTo(0.30f * w, 0.12f * h)
            lineTo(0.50f * w, 0.64f * h)
            lineTo(0.70f * w, 0.12f * h)
            lineTo(0.94f * w, 0.12f * h)
            lineTo(0.62f * w, 0.92f * h)
            lineTo(0.38f * w, 0.92f * h)
            close()
        }
        drawPath(path = path, color = color)
    }
}

/** Nome da marca. Itálico é exclusivo da marca. */
@Composable
fun BrandWordmark(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    Text(
        text = "e-Volution",
        modifier = modifier,
        color = color,
        fontStyle = FontStyle.Italic,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
    )
}
