package maratmingazovr.ai.carsonella

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType.Companion.KeyDown
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import carsonella.composeapp.generated.resources.Res
import carsonella.composeapp.generated.resources.futura_handwritten
import carsonella.composeapp.generated.resources.jost
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import org.jetbrains.compose.resources.Font


private val TITLE_GRAY = Color(0xFFC8C8C8)
private val FRAME_BLACK = Color(0xFF333333)
private val SUBTITLE_GRAY = Color(0xFF8A8A8A)
private val DISABLED_GRAY = Color(0xFFBDBDBD)

private const val NOTHING_SELECTED = -1

// Шрифт меню — Jost (OFL, licenses/Jost-OFL.txt): геометрический гротеск в духе референса, с
// кириллицей и подстрочными цифрами. Файл переменный, поэтому вес 300 задаётся variationSettings —
// без них Skia взяла бы дефолтный инстанс 400 и текст вышел бы жирнее задуманного.
// Внутрь игры шрифт не идёт: в нём нет → и ≡, а ими пишется консоль реакций.
@Composable
internal fun menuFontFamily(): FontFamily =
    FontFamily(Font(Res.font.jost, FontWeight.Light, variationSettings = FontVariation.Settings(FontVariation.weight(300))))

@Composable
internal fun menuTitleStyle(): TextStyle {
    val family = menuFontFamily()
    return remember(family) { TextStyle(fontFamily = family, fontSize = 72.sp, fontWeight = FontWeight.Light, letterSpacing = 0.15.em, color = TITLE_GRAY) }
}

// Рукописный шрифт титула и кнопок — Futura Handwritten (licenses/FuturaHandwritten.txt). Кириллицы в
// нём нет, поэтому русские подписи остаются на Jost.
@Composable
internal fun handwrittenFamily(text: String): FontFamily =
    if (text.any { it in '\u0400'..'\u04FF' }) menuFontFamily() else FontFamily(Font(Res.font.futura_handwritten))

/** Пункт меню: подпись + действие. Выключенный виден, но серый и не выбирается ни мышью, ни стрелками. */
data class MenuEntry(
    val label: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
    val icon: MenuIcon? = null,
)

@Composable
fun MenuScreen(
    onStart: () -> Unit,
    onSandbox: () -> Unit,
    onMap: () -> Unit,
    onMolecules: () -> Unit,
    onLanguage: () -> Unit,
    onAbout: () -> Unit,
) {
    val entries = listOf(
        MenuEntry(text(UiString.MENU_PLAY), onStart),
        // Временно скрыты, код экранов на месте: чтобы вернуть пункт, достаточно раскомментировать.
        // MenuEntry(text(UiString.MENU_SANDBOX), onSandbox),
        // MenuEntry(text(UiString.MENU_MAP), onMap),
        // MenuEntry(text(UiString.MENU_MOLECULES), onMolecules),
        // MenuEntry(text(UiString.MENU_LANGUAGE), onLanguage),
        MenuEntry(text(UiString.MENU_ABOUT), onAbout),
    )
    val pointer = remember { MenuPointer() }
    MenuLayout(
        title = "",
        header = { GameTitle() },
        entries = entries,
        modifier = Modifier.trackMenuPointer(pointer),
        horizontal = true,
        centered = true,   // атомы стоят вокруг центра окна — титул и кнопки должны быть там же
        background = { MenuAtomsBackground(pointer) },
    )
}

/** Титул игры в три строки, крупная — средняя. Размер от окна: на низком титул с кнопками должен влезть внутрь атомов. */
@Composable
private fun GameTitle() {
    BoxWithConstraints(contentAlignment = Alignment.TopCenter) {
        val big = minOf(maxWidth * 0.1f, maxHeight * 0.115f).coerceIn(40.dp, 96.dp)
        val small = big * 0.75f
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            GameTitleLine("THE", small)
            GameTitleLine("EVOLUTION", big)
            GameTitleLine("OF COMPLEXITY", small)
            Spacer(Modifier.height(big * 0.25f))
            val subtitle = text(UiString.MENU_SUBTITLE)
            Text(subtitle, fontFamily = handwrittenFamily(subtitle), fontSize = 18.sp, color = SUBTITLE_GRAY, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun GameTitleLine(text: String, size: Dp) {
    val fontSize = with(LocalDensity.current) { size.toSp() }
    Text(text, fontFamily = handwrittenFamily(text), fontSize = fontSize, lineHeight = fontSize * 0.95f, color = FRAME_BLACK, maxLines = 1, softWrap = false)
}

/**
 * Общая раскладка «титул + вертикальный список пунктов» — её же переиспользуют экраны-заглушки.
 * Выделение ведут и клавиши (стрелки/Enter), и мышь (наведение выделяет, уход снимает, клик активирует).
 * Пока игрок ничего не тронул, не выделено ничего.
 */
@Composable
fun MenuLayout(
    title: String,
    entries: List<MenuEntry>,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
    horizontal: Boolean = false,   // пункты в ряд, а не столбиком
    scrollable: Boolean = false,   // для длинного текста: на низком экране кнопки не должны пропасть за краем
    background: @Composable () -> Unit = {},
    header: (@Composable () -> Unit)? = null,   // свой титул вместо строки [title]
    content: @Composable () -> Unit = {},
) {
    var selected by remember(entries.map { it.enabled }) { mutableStateOf(NOTHING_SELECTED) }
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    // Шаг стрелкой: идём в сторону step, перепрыгивая выключенные пункты; упёрлись в край — остаёмся.
    // Если ничего не выделено, ↓ начинает с первого пункта, ↑ — с последнего.
    fun move(step: Int) {
        var i = if (selected == NOTHING_SELECTED && step < 0) entries.lastIndex else selected + step
        while (i in entries.indices) {
            if (entries[i].enabled) { selected = i; return }
            i += step
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(Color.White)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { e ->
                if (e.type != KeyDown) return@onPreviewKeyEvent false
                when (e.key) {
                    Key.DirectionUp, Key.DirectionLeft -> { move(-1); true }
                    Key.DirectionDown, Key.DirectionRight -> { move(+1); true }
                    Key.Enter, Key.NumPadEnter, Key.Spacebar -> {
                        entries.getOrNull(selected)?.takeIf { it.enabled }?.onClick?.invoke(); true
                    }
                    Key.Escape -> { onBack?.invoke(); onBack != null }
                    else -> false
                }
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        background()
        Column(
            Modifier.fillMaxSize()
                .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .padding(top = if (centered) 0.dp else 100.dp),
            verticalArrangement = if (centered) Arrangement.Center else Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (header != null) header() else Text(title.uppercase(), style = menuTitleStyle(), textAlign = TextAlign.Center)
            Spacer(Modifier.height(if (header != null) 44.dp else 60.dp))
            content()
            val items = @Composable {
                entries.forEachIndexed { index, entry ->
                    MenuItem(
                        entry = entry,
                        selected = index == selected,
                        onHover = { hovered ->
                            if (hovered && entry.enabled) selected = index
                            else if (!hovered && selected == index) selected = NOTHING_SELECTED
                        },
                    )
                }
            }
            // Шаг между кнопками оставляет место под лучики. На узком экране ряд переносится.
            if (horizontal) FlowRow(
                horizontalArrangement = Arrangement.spacedBy(48.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(36.dp),
            ) { items() }
            else Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(36.dp),
            ) { items() }
        }
    }
}

/**
 * Кнопка меню «от руки»: неровная рамка, а у выбранной — ещё и чёрточки-лучики вокруг. Выбор чуть
 * увеличивает кнопку, нажатие сжимает.
 */
@Composable
private fun MenuItem(entry: MenuEntry, selected: Boolean, onHover: (Boolean) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()
    LaunchedEffect(hovered) { onHover(hovered) }

    val active = selected && entry.enabled
    val scale by animateFloatAsState(if (pressed) 0.95f else if (active) 1.04f else 1f, tween(100))
    val rays by animateFloatAsState(if (active) 1f else 0f, tween(160))
    val color = if (entry.enabled) FRAME_BLACK else DISABLED_GRAY

    Row(
        modifier = Modifier
            .hoverable(interaction, enabled = entry.enabled)
            .clickable(enabled = entry.enabled, interactionSource = interaction, indication = null) { entry.onClick() }
            // Масштаб — после hoverable/clickable: область наведения не должна меняться вместе с кнопкой.
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .handDrawnFrame(seed = entry.label.hashCode(), color = color, rays = { rays })
            .widthIn(min = 150.dp)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        entry.icon?.let { MenuIconImage(it, color, active = { rays }) }
        Text(
            text = entry.label,
            style = TextStyle(fontFamily = handwrittenFamily(entry.label), fontSize = 22.sp, color = if (entry.enabled) Color.Black else DISABLED_GRAY),
            textAlign = TextAlign.Center,
        )
    }
}

// Неровности случайны, но от [seed]: у каждой кнопки свой рисунок, и между кадрами он не дрожит.
// Лучики рисуются за границами элемента — место под них оставляет шаг между кнопками.
private fun Modifier.handDrawnFrame(seed: Int, color: Color, rays: () -> Float): Modifier = drawWithCache {
    val random = Random(seed)
    val frame = wobblyFrame(size, corner = 14.dp.toPx(), wobble = 2.5.dp.toPx(), random)
    val lines = frameRays(size, gap = 11.dp.toPx(), length = 11.dp.toPx(), random)
    val frameStroke = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val rayWidth = 3.dp.toPx()
    onDrawBehind {
        drawPath(frame, color, style = frameStroke)
        val progress = rays()
        if (progress > 0f) lines.forEach { (from, to) ->
            drawLine(color, from, from + (to - from) * progress, rayWidth, StrokeCap.Round, alpha = progress)
        }
    }
}

// Скруглённый прямоугольник, у которого чуть сдвинуты углы и слегка прогнуты стороны.
private fun wobblyFrame(size: Size, corner: Float, wobble: Float, random: Random): Path {
    fun jitter() = (random.nextFloat() * 2f - 1f) * wobble
    val corners = listOf(Offset(0f, 0f), Offset(size.width, 0f), Offset(size.width, size.height), Offset(0f, size.height))
        .map { it + Offset(jitter(), jitter()) }
    return Path().apply {
        corners.indices.forEach { i ->
            val a = corners[i]
            val b = corners[(i + 1) % 4]
            val c = corners[(i + 2) % 4]
            val start = a + (b - a) * (corner / (b - a).getDistance())
            val end = b + (a - b) * (corner / (b - a).getDistance())
            val next = b + (c - b) * (corner / (c - b).getDistance())
            val middle = (start + end) / 2f + Offset(jitter(), jitter())
            if (i == 0) moveTo(start.x, start.y)
            quadraticTo(middle.x, middle.y, end.x, end.y)
            quadraticTo(b.x, b.y, next.x, next.y)
        }
        close()
    }
}

// Чёрточки по периметру: над и под рамкой веером (крайние смотрят по диагонали), по бокам — по две.
private fun frameRays(size: Size, gap: Float, length: Float, random: Random): List<Pair<Offset, Offset>> {
    fun ray(edge: Offset, angle: Float): Pair<Offset, Offset> {
        val a = angle + (random.nextFloat() - 0.5f) * 0.25f
        val direction = Offset(cos(a), sin(a))
        val from = edge + direction * gap
        return from to from + direction * (length * (0.8f + random.nextFloat() * 0.5f))
    }
    val up = -PI.toFloat() / 2f
    val perSide = 7
    return buildList {
        repeat(perSide) { i ->
            val t = i / (perSide - 1f)
            val tilt = (t - 0.5f) * 2f
            val fan = tilt * tilt * tilt * 0.9f   // середина почти прямая, наклон нарастает к углам
            add(ray(Offset(size.width * t, 0f), up + fan))
            add(ray(Offset(size.width * t, size.height), -up - fan))
        }
        listOf(0.34f to -0.12f, 0.68f to 0.12f).forEach { (y, tilt) ->
            add(ray(Offset(size.width, size.height * y), tilt))
            add(ray(Offset(0f, size.height * y), PI.toFloat() - tilt))
        }
    }
}
