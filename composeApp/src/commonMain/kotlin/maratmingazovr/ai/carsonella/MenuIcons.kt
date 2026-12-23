package maratmingazovr.ai.carsonella

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp

private const val ICON_GRID = 24f        // рисунки заданы в клетке 24×24
private const val ICON_LINE = 2.2f       // тоньше рамки кнопки (3.5dp): на мелком рисунке та слиплась бы

/**
 * Иконка кнопки меню «от руки», как и рамка (см. handDrawnFrame): контуры нарочно чуть кривые.
 * [body] закрашивается цветом [fill] у выбранной кнопки, [details] — всегда только линии.
 */
enum class MenuIcon(val fill: Color, val body: Path, val details: Path = Path()) {
    STAR(
        fill = Color(0xFFFFDC73),
        body = Path().apply {
            moveTo(12.2f, 1.8f)
            lineTo(15.0f, 8.6f); lineTo(22.4f, 9.3f); lineTo(16.8f, 14.0f); lineTo(18.7f, 21.4f)
            lineTo(12.0f, 17.5f); lineTo(5.6f, 21.6f); lineTo(7.2f, 14.2f); lineTo(1.7f, 9.1f); lineTo(9.1f, 8.5f)
            close()
        },
    ),
    COFFEE(
        fill = Color(0xFFCFA57A),
        body = Path().apply {
            moveTo(3.2f, 9.6f)
            quadraticTo(10f, 9.0f, 16.8f, 9.4f)
            quadraticTo(17.0f, 15.5f, 15.4f, 19.2f)
            quadraticTo(14.4f, 21.6f, 12.0f, 21.7f)
            quadraticTo(9.5f, 22.0f, 7.8f, 21.6f)
            quadraticTo(5.6f, 21.3f, 4.7f, 19.0f)
            quadraticTo(3.2f, 15.0f, 3.2f, 9.6f)
            close()
        },
        details = Path().apply {
            moveTo(17.0f, 11.6f); cubicTo(23.4f, 10.4f, 23.0f, 18.0f, 16.2f, 17.2f)   // ручка
            moveTo(7.6f, 6.0f); cubicTo(5.9f, 4.4f, 9.2f, 3.4f, 7.7f, 1.6f)           // пар
            moveTo(12.4f, 6.1f); cubicTo(10.8f, 4.5f, 14.1f, 3.3f, 12.5f, 1.5f)
        },
    ),
}

/** [active] — насколько кнопка выбрана (0..1), читается при рисовании: анимация не вызывает рекомпозиций. */
@Composable
fun MenuIconImage(icon: MenuIcon, color: Color, active: () -> Float) {
    val stroke = Stroke(ICON_LINE, cap = StrokeCap.Round, join = StrokeJoin.Round)
    Spacer(
        Modifier.size(24.dp).drawBehind {
            scale(size.width / ICON_GRID, pivot = Offset.Zero) {
                drawPath(icon.body, icon.fill, alpha = active())
                drawPath(icon.body, color, style = stroke)
                drawPath(icon.details, color, style = stroke)
            }
        },
    )
}
