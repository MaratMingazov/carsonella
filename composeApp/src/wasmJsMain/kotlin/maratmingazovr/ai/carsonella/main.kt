package maratmingazovr.ai.carsonella

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import carsonella.composeapp.generated.resources.Res
import carsonella.composeapp.generated.resources.futura_handwritten
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont

@OptIn(ExperimentalComposeUiApi::class, ExperimentalResourceApi::class)
fun main() {
    // Не в body: Compose забирает контейнер целиком, а рядом живёт заставка из index.html.
    ComposeViewport(document.getElementById("game")!!) {
        App()

        // Шрифты в браузере грузятся после старта: до них меню пустое, и заставку убирать рано.
        val font by preloadFont(Res.font.futura_handwritten)
        LaunchedEffect(font != null) {
            if (font == null) return@LaunchedEffect
            repeat(2) { withFrameNanos { } }   // меню с этим шрифтом уже нарисовано
            hideSplash()
        }
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun hideSplash() {
    val splash = document.getElementById("splash") ?: return
    splash.classList.add("done")
    window.setTimeout({ splash.remove(); null }, 500)   // чуть дольше затухания в styles.css
}
