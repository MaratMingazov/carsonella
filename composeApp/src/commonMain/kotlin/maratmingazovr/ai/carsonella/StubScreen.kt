package maratmingazovr.ai.carsonella

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val GITHUB_URL = "https://github.com/MaratMingazov/carsonella"
private const val KOFI_URL = "https://ko-fi.com/maratmingazov"

/** «Об игре»: заголовка нет — игрок только что сам нажал эту кнопку, поэтому сразу текст. */
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    MenuLayout(
        title = "",
        header = { AboutText() },
        entries = listOf(
            MenuEntry(text(UiString.ABOUT_STAR), onClick = { uriHandler.openUri(GITHUB_URL) }, icon = MenuIcon.STAR),
            MenuEntry(text(UiString.ABOUT_COFFEE), onClick = { uriHandler.openUri(KOFI_URL) }, icon = MenuIcon.COFFEE),
            MenuEntry(text(UiString.MENU_BACK), onBack),
        ),
        onBack = onBack,
        horizontal = true,
        centered = true,
        scrollable = true,
    )
}

@Composable
private fun AboutText() {
    val about = text(UiString.ABOUT_TEXT)
    BoxWithConstraints {
        val narrow = maxWidth < 480.dp   // телефон
        Text(
            about,
            fontFamily = handwrittenFamily(about),
            fontSize = if (narrow) 17.sp else 21.sp,
            lineHeight = if (narrow) 24.sp else 31.sp,
            color = Color(0xFF333333), textAlign = TextAlign.Center,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 24.dp).widthIn(max = 600.dp),
        )
    }
}

/**
 * Выбор языка. Языки подписаны на самих себе ([Lang.ownName]) — так их найдёт и тот, кто текущего языка
 * не знает; текущий выключен, потому что выбирать его нечего.
 */
@Composable
fun LanguageScreen(current: Lang, onPick: (Lang) -> Unit, onBack: () -> Unit) {
    val entries = Lang.entries.map { lang ->
        MenuEntry(lang.ownName, onClick = { onPick(lang) }, enabled = lang != current)
    } + MenuEntry(text(UiString.MENU_BACK), onBack)
    MenuLayout(title = text(UiString.LANGUAGE_TITLE), entries = entries, onBack = onBack)
}