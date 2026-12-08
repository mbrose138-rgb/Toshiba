package com.rosestudios.toshibaremote

// Toshiba NEC address. Commands are the 8-bit NEC command byte.
// Power, Mute, digits, Vol and Ch are the well-known Toshiba codes.
// The rest are best-effort: long-press any button in the app to edit its code.
const val TOSHIBA_ADDRESS = 0x40

data class Btn(val id: String, val label: String, val code: Int)

data class Section(val title: String, val buttons: List<Btn>)

val SECTIONS: List<Section> = listOf(
    Section("Power & Source", listOf(
        Btn("power", "Power", 0x12),
        Btn("input", "Input", 0x0F),
        Btn("mute", "Mute", 0x10),
        Btn("sleep", "Sleep", 0x14)
    )),
    Section("Numbers", listOf(
        Btn("n1", "1", 0x01), Btn("n2", "2", 0x02), Btn("n3", "3", 0x03),
        Btn("n4", "4", 0x04), Btn("n5", "5", 0x05), Btn("n6", "6", 0x06),
        Btn("n7", "7", 0x07), Btn("n8", "8", 0x08), Btn("n9", "9", 0x09),
        Btn("dash", "-/--", 0x0A), Btn("n0", "0", 0x00), Btn("recall", "Recall", 0x44)
    )),
    Section("Volume & Channel", listOf(
        Btn("volup", "Vol +", 0x1A), Btn("voldn", "Vol -", 0x1E),
        Btn("chup", "Ch +", 0x1B), Btn("chdn", "Ch -", 0x1F)
    )),
    Section("Navigation", listOf(
        Btn("menu", "Menu", 0x4A), Btn("up", "Up", 0x4B), Btn("exit", "Exit", 0x5F),
        Btn("left", "Left", 0x4D), Btn("ok", "OK", 0x4F), Btn("right", "Right", 0x4E),
        Btn("back", "Back", 0x0E), Btn("down", "Down", 0x4C), Btn("info", "Info", 0x0B)
    )),
    Section("Guide & Display", listOf(
        Btn("guide", "Guide", 0x39), Btn("fav", "Fav", 0x38),
        Btn("aspect", "Aspect", 0x16), Btn("picture", "Picture", 0x1C),
        Btn("sound", "Sound", 0x13), Btn("freeze", "Freeze", 0x15)
    )),
    Section("Teletext", listOf(
        Btn("text", "Text", 0x18), Btn("hold", "Hold", 0x19), Btn("subtitle", "Subtitle", 0x17)
    )),
    Section("Colour Keys", listOf(
        Btn("red", "Red", 0x20), Btn("green", "Green", 0x21),
        Btn("yellow", "Yellow", 0x22), Btn("blue", "Blue", 0x23)
    )),
    Section("Media", listOf(
        Btn("play", "Play", 0x30), Btn("pause", "Pause", 0x31), Btn("stop", "Stop", 0x32),
        Btn("rew", "Rew", 0x33), Btn("ff", "FF", 0x34), Btn("rec", "Rec", 0x37),
        Btn("prev", "Prev", 0x35), Btn("next", "Next", 0x36)
    ))
)
