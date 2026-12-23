package maratmingazovr.ai.carsonella

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Каталог строк интерфейса: константа — ключ, параметры — переводы. Оба языка на одной строке, поэтому
 * пропуск или расхождение видно глазом, а новый язык компилятор потребует у каждой константы.
 *
 * Не XML и не compose-resources: там локаль подменить снаружи нельзя, см. [Lang].
 *
 * Сюда идут только константные строки. Множественные числа и подстановки — отдельными функциями ниже:
 * им нужен код на каждый язык, а не колонка в конструкторе.
 */
enum class UiString(val en: String, val ru: String) {
    MENU_SUBTITLE("build the world, atom by atom", "построй мир, атом за атомом"),
    MENU_PLAY("play", "играть"),
    MENU_SANDBOX("lab", "лаба"),
    MENU_MAP("map", "карта"),
    MENU_MOLECULES("molecules", "молекулы"),
    MENU_LANGUAGE("language", "язык"),
    MENU_ABOUT("about", "об игре"),
    MENU_BACK("back", "назад"),
    MAP_DEV_MODE("dev mode", "отладка"),
    MENU_CLOSE("close", "закрыть"),

    MAP_TITLE("map", "карта"),

    WELCOME_TITLE("Welcome to Carsonella", "Добро пожаловать в Carsonella"),
    WELCOME_START("start", "начать"),

    REWARD_NEXT("next", "дальше"),

    CHAPTER_DONE_TITLE("well done", "молодец"),
    CHAPTER_DONE_TEXT("chapter one levels are complete", "уровни первой главы пройдены"),

    INFO_IONIZATION("ionization, eV", "ионизация, эВ"),
    INFO_BONDS("bonds, eV", "связи, эВ"),
    INFO_ELECTRONEGATIVITY("electronegativity", "электроотрицательность"),

    // Неразрывные пробелы — чтобы «one atom at a time» не рвалось посередине строки.
    ABOUT_TEXT(
        "Hi! I'm Marat. Thanks for stopping by.\n\n" +
            "Everything around us is made of a few simple things. Particles become atoms, atoms become molecules, " +
            "and somehow molecules become life. I find that amazing, so I'm making this game to explore " +
            "how it happens, one\u00A0atom\u00A0at\u00A0a\u00A0time.\n\n" +
            "I do it to learn, and to share what I learn. The game is free, with no ads and nothing\u00A0to\u00A0buy.\n\n" +
            "If you enjoy it, you can support me with a star on GitHub or buy me a\u00A0coffee. It\u00A0would make me really\u00A0happy!",
        "Привет! Я Марат. Спасибо, что заглянули.\n\n" +
            "Всё вокруг нас сделано из нескольких простых вещей. Частицы становятся атомами, атомы молекулами, " +
            "а молекулы каким-то образом становятся жизнью. Меня это восхищает, поэтому я делаю эту игру: " +
            "хочу разобраться, как это происходит, атом\u00A0за\u00A0атомом.\n\n" +
            "Я делаю её, чтобы учиться и делиться тем, что узнал. Игра бесплатная, без рекламы и\u00A0покупок.\n\n" +
            "Если вам понравится, вы можете поддержать меня звёздочкой на GitHub или угостить кофе. Мне будет очень\u00A0приятно!",
    ),
    ABOUT_STAR("star on github", "звёздочка на github"),
    ABOUT_COFFEE("buy me a coffee", "угостить кофе"),
    LANGUAGE_TITLE("language", "язык"),
    ;

    fun of(lang: Lang): String = when (lang) {
        Lang.EN -> en
        Lang.RU -> ru
    }
}

/** Выбранный язык. Кладёт в композицию [App], меняет экран языка. */
val LocalLang = staticCompositionLocalOf { Lang.EN }

/** Строка текущего языка — короткая запись для разметки: `Text(t(MENU_PLAY))`. */
@Composable
@ReadOnlyComposable
fun text(string: UiString): String = string.of(LocalLang.current)

@Composable
@ReadOnlyComposable
fun text(text: TranslatedText): String = text.of(LocalLang.current)