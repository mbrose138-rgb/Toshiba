package com.rosestudios.toshibaremote

import android.graphics.Color

// Toshiba CT-8069 (Vestel RC48122) button set.
// Default protocol: NEC, Toshiba address 0x40. Both the address and every
// button's command byte can be changed inside the app (long-press a button).
// Confirmed on the real TV: Power 12, Vol+ 1A, Vol- 1E, Source 14, Home 34,
// Menu 5B, Options 63, Netflix 2B, Browser 25. Digits, Mute, P+/P-, Timer are
// standard Toshiba. Everything else is a starting guess: use auto-scan.
const val DEFAULT_ADDRESS = 0x40

data class Btn(val id: String, val label: String, val code: Int, val color: Int? = null)

val ALL_BUTTONS: List<Btn> = listOf(
    Btn("power", "Power", 0x12, Color.parseColor("#B71C1C")),
    Btn("source", "Source", 0x14),
    Btn("timer", "Timer", 0x15),
    Btn("mute", "Mute", 0x10),

    Btn("netflix", "NETFLIX", 0x2B, Color.parseColor("#E50914")),
    Btn("youtube", "YouTube", 0x71, Color.parseColor("#C4302B")),
    Btn("fplay", "Freeview Play", 0x72, Color.parseColor("#2E7D32")),
    Btn("home", "Home", 0x34),
    Btn("quick", "Quick", 0x74),
    Btn("search", "Search", 0x75),
    Btn("guide", "Guide", 0x39),

    Btn("n1", "1", 0x01), Btn("n2", "2", 0x02), Btn("n3", "3", 0x03),
    Btn("n4", "4", 0x04), Btn("n5", "5", 0x05), Btn("n6", "6", 0x06),
    Btn("n7", "7", 0x07), Btn("n8", "8", 0x08), Btn("n9", "9", 0x09),
    Btn("n0", "0", 0x00),

    Btn("volup", "Vol +", 0x1A), Btn("voldn", "Vol -", 0x1E),
    Btn("chup", "P +", 0x1B), Btn("chdn", "P -", 0x1F),
    Btn("info", "i+", 0x0B),

    Btn("menu", "Menu", 0x5B),
    Btn("options", "Options", 0x63),
    Btn("browser", "Browser", 0x25),
    Btn("back", "Back", 0x0E),
    Btn("exit", "Exit", 0x5F),
    Btn("up", "Up", 0x4B), Btn("down", "Down", 0x4C),
    Btn("left", "Left", 0x4D), Btn("right", "Right", 0x4E),
    Btn("ok", "OK", 0x4F),
    Btn("aspect", "[<>]", 0x16),

    Btn("red", "Red", 0x20, Color.parseColor("#C62828")),
    Btn("green", "Green", 0x21, Color.parseColor("#2E7D32")),
    Btn("yellow", "Yellow", 0x22, Color.parseColor("#F9A825")),
    Btn("blue", "Blue", 0x23, Color.parseColor("#1565C0")),

    Btn("text", "Text", 0x18),
    Btn("subtitle", "Subtitle", 0x17),
    Btn("d3", "3D", 0x76),

    Btn("rew", "<<", 0x33), Btn("play", "Play", 0x30), Btn("ff", ">>", 0x36),
    Btn("pause", "Pause", 0x31), Btn("stop", "Stop", 0x32)
)

val BY_ID: Map<String, Btn> = ALL_BUTTONS.associateBy { it.id }
