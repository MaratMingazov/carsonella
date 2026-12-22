package maratmingazovr.ai.carsonella

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import maratmingazovr.ai.carsonella.chemistry.registry.AtomElement
import maratmingazovr.ai.carsonella.world.renderers.ElementColors
import maratmingazovr.ai.carsonella.world.renderers.onFillTextColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Фон главного меню: атомы на овалах вокруг титула. Это украшение, а не мир — ни физики, ни реакций:
// положение каждого атома — чистая функция времени и курсора, хранить и шагать нечего.

private const val TAU = (2 * PI).toFloat()
private val OUTLINE_COLOR = Color(0xFF333333)
private val LINK_COLOR = Color(0xFFCCCCCC)
// Фон приглушён и чуть размыт, чтобы внимание было на титуле и кнопках.
private const val BACKGROUND_ALPHA = 0.5f
private val BACKGROUND_BLUR = 2.5.dp

// Первый овал: внутри него остаётся место под титул и кнопки. На маленьком окне сжимается, но не
// меньше минимума — лучше увести атомы за край, чем положить их на текст.
private val INNER_RADIUS_X = 340.dp..400.dp
private val INNER_RADIUS_Y = 310.dp..360.dp
private val RING_GAP = 115.dp
private val ATOM_SPACING = 125.dp       // шаг атомов вдоль овала
private val LINK_DISTANCE = 185.dp      // дальше не соединяем
private val PUSH_RADIUS = 200.dp        // на каком расстоянии атом замечает курсор
private val PUSH_DISTANCE = 50.dp       // и насколько отодвигается

// [links] — сколько линий может держать атом: как валентность, поэтому сеть похожа на молекулы.
private enum class MenuAtomKind(val element: AtomElement, val radius: Dp, val links: Int, val share: Float) {
    CARBON(AtomElement.CARBON_12, 21.dp, 4, 0.36f),
    HYDROGEN(AtomElement.HYDROGEN, 14.dp, 1, 0.30f),
    OXYGEN(AtomElement.OXYGEN_16, 19.dp, 2, 0.19f),
    NITROGEN(AtomElement.NITROGEN_14, 20.dp, 3, 0.15f),
}

private class MenuAtom(
    val kind: MenuAtomKind,
    val home: Offset,          // центр кружочка, по которому атом ходит
    val orbit: Float,
    val phase: Float,
    val speed: Float,          // рад/с, знак — направление
) {
    fun positionAt(time: Float): Offset {
        val angle = phase + speed * time
        return home + Offset(cos(angle), sin(angle)) * orbit
    }
}

/** Где курсор. Последнее место помним и после ухода: иначе атомы не возвращались бы плавно, а прыгали. */
@Stable
class MenuPointer {
    var position by mutableStateOf(Offset.Zero)
    var present by mutableStateOf(false)
}

/** Вешается на весь экран меню: проход Initial видит курсор и над кнопками, событий не съедает. */
fun Modifier.trackMenuPointer(pointer: MenuPointer): Modifier = pointerInput(pointer) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull() ?: continue
            // Палец поднят — курсора больше нет; мышь остаётся на экране и без нажатия.
            val fingerUp = change.type == PointerType.Touch && !change.pressed
            pointer.position = change.position
            pointer.present = event.type != PointerEventType.Exit && !fingerUp
        }
    }
}

@Composable
fun MenuAtomsBackground(pointer: MenuPointer) {
    val textMeasurer = rememberTextMeasurer()
    val time = produceState(0f) {
        val start = withFrameNanos { it }
        while (true) { withFrameNanos { now -> value = (now - start) / 1_000_000_000f } }
    }
    val push = animateFloatAsState(if (pointer.present) 1f else 0f, tween(250))

    // Время, курсор и push читаются только при рисовании: каждый кадр перерисовывается этот слой,
    // а рекомпозиции и перерисовки кнопок нет. Расстановка и символы считаются раз на размер окна.
    Spacer(
        // Прозрачность — у слоя целиком, а не у каждого цвета: иначе сквозь атомы просвечивали бы линии.
        Modifier.fillMaxSize().graphicsLayer {
            alpha = BACKGROUND_ALPHA
            renderEffect = BlurEffect(BACKGROUND_BLUR.toPx(), BACKGROUND_BLUR.toPx())
        }.drawWithCache {
            val atoms = placeAtoms(size, density)
            val links = linkAtoms(atoms, LINK_DISTANCE.toPx())
            val symbols = MenuAtomKind.entries.associateWith { kind ->
                val style = TextStyle(color = onFillTextColor(ElementColors.fill(kind.element)), fontSize = (kind.radius * 0.95f).toSp())
                textMeasurer.measure(kind.element.bareSymbol, style)
            }
            val outline = Stroke(2.dp.toPx())
            val linkWidth = 2.dp.toPx()
            val pushRadius = PUSH_RADIUS.toPx()
            val pushDistance = PUSH_DISTANCE.toPx()
            val positions = Array(atoms.size) { Offset.Zero }

            onDrawBehind {
                atoms.forEachIndexed { i, atom ->
                    val base = atom.positionAt(time.value)
                    positions[i] = base + pushFrom(pointer.position, base, pushRadius) * (pushDistance * push.value)
                }
                links.forEach { (a, b) -> drawLine(LINK_COLOR, positions[a], positions[b], linkWidth, StrokeCap.Round) }
                atoms.forEachIndexed { i, atom ->
                    val center = positions[i]
                    val radius = atom.kind.radius.toPx()
                    drawCircle(ElementColors.fill(atom.kind.element), radius, center)
                    drawCircle(OUTLINE_COLOR, radius, center, style = outline)
                    val symbol = symbols.getValue(atom.kind)
                    drawText(symbol, topLeft = center - Offset(symbol.size.width / 2f, symbol.size.height / 2f))
                }
            }
        },
    )
}

// Направление «прочь от курсора» длиной 0..1: у самого курсора 1, на границе радиуса плавно сходит в 0.
private fun pushFrom(pointer: Offset, atom: Offset, radius: Float): Offset {
    val away = atom - pointer
    val distance = away.getDistance()
    if (distance >= radius || distance < 0.001f) return Offset.Zero
    return away / distance * sin((radius - distance) / radius * TAU / 4f)
}

// Овалы вокруг центра, пока не накроют углы окна. Зерно постоянное: рисунок не меняется между запусками.
private fun placeAtoms(size: Size, density: Float): List<MenuAtom> {
    if (size.minDimension <= 0f) return emptyList()
    fun Dp.px() = value * density
    val random = Random(7)
    val center = Offset(size.width / 2f, size.height / 2f)
    var radiusX = (size.width * 0.4f).coerceIn(INNER_RADIUS_X.start.px(), INNER_RADIUS_X.endInclusive.px())
    var radiusY = (size.height * 0.36f).coerceIn(INNER_RADIUS_Y.start.px(), INNER_RADIUS_Y.endInclusive.px())
    val margin = 70.dp.px()   // чуть за краем атомы нужны: к ним тянутся линии, и орбита может завести в кадр
    val atoms = mutableListOf<MenuAtom>()
    while (true) {
        val count = (TAU * (radiusX + radiusY) / 2f / ATOM_SPACING.px()).toInt()
        val shift = random.nextFloat() * TAU
        repeat(count) { i ->
            val angle = shift + TAU * i / count
            val kind = randomKind(random)
            val atom = MenuAtom(
                kind = kind,
                home = center + Offset(cos(angle) * radiusX, sin(angle) * radiusY),
                orbit = (6f + random.nextFloat() * 18f).dp.px(),
                phase = random.nextFloat() * TAU,
                speed = (0.15f + random.nextFloat() * 0.75f) * if (random.nextBoolean()) 1f else -1f,
            )
            if (atom.home.x in -margin..size.width + margin && atom.home.y in -margin..size.height + margin) atoms += atom
        }
        val cornerX = center.x / radiusX
        val cornerY = center.y / radiusY
        if (cornerX * cornerX + cornerY * cornerY < 1f) return atoms
        radiusX += RING_GAP.px()
        radiusY += RING_GAP.px()
    }
}

private fun randomKind(random: Random): MenuAtomKind {
    var roll = random.nextFloat()
    return MenuAtomKind.entries.firstOrNull { roll -= it.share; roll < 0f } ?: MenuAtomKind.CARBON
}

// Соединяем от ближайших пар к дальним, пока у обоих атомов есть свободные линии.
private fun linkAtoms(atoms: List<MenuAtom>, maxDistance: Float): List<Pair<Int, Int>> {
    val free = IntArray(atoms.size) { atoms[it].kind.links }
    return atoms.indices
        .flatMap { a -> (a + 1..atoms.lastIndex).map { b -> a to b } }
        .map { it to (atoms[it.first].home - atoms[it.second].home).getDistance() }
        .filter { (_, distance) -> distance < maxDistance }
        .sortedBy { (_, distance) -> distance }
        .map { (pair, _) -> pair }
        .filter { (a, b) -> (free[a] > 0 && free[b] > 0).also { if (it) { free[a]--; free[b]-- } } }
}
