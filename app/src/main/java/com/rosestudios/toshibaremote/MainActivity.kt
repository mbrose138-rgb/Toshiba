package com.rosestudios.toshibaremote

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private var ir: ConsumerIrManager? = null
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ir = getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        prefs = getSharedPreferences("codes", MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(32))
        }

        root.addView(TextView(this).apply {
            text = "Toshiba CT-8069"
            textSize = 22f
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(2))
        })
        root.addView(TextView(this).apply {
            text = "Long-press any button to change or test its code"
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(8))
        })

        addRow(root, "power", "source", "timer")
        addRow(root, "netflix", "youtube", "fplay")
        addRow(root, "n1", "n2", "n3")
        addRow(root, "n4", "n5", "n6")
        addRow(root, "n7", "n8", "n9")
        addRow(root, "quick", "n0", "guide")
        addRow(root, "volup", "info", "chup")
        addRow(root, "voldn", "mute", "chdn")
        addRow(root, "menu", "options", "home")
        addRow(root, "search", "browser", null)

        root.addView(DPadView(this).apply {
            onPress = { id -> fire(id) }
            onLongPress = { id -> BY_ID[id]?.let { editCode(it) } }
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            topMargin = dp(12)
            bottomMargin = dp(12)
        })

        addRow(root, "back", "exit", "aspect")
        addRow(root, "red", "green", "yellow", "blue")
        addRow(root, "text", "subtitle", "d3")
        addRow(root, "rew", "play", "ff")
        addRow(root, "pause", "stop", null)

        root.addView(Button(this).apply {
            text = "IR address: " + hex(currentAddress())
            isAllCaps = false
            setOnClickListener { editAddress(this) }
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(24) })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    // ---------- layout helpers ----------

    private fun addRow(parent: LinearLayout, vararg ids: String?) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (id in ids) {
            val b = if (id == null) null else BY_ID[id]
            if (b == null) row.addView(View(this), weightParams())
            else row.addView(makeButton(b), weightParams())
        }
        parent.addView(row)
    }

    private fun makeButton(b: Btn): Button = Button(this).apply {
        text = b.label
        isAllCaps = false
        if (b.color != null) {
            setBackgroundColor(b.color)
            setTextColor(if (b.id == "yellow") 0xFF000000.toInt() else 0xFFFFFFFF.toInt())
        }
        setOnClickListener {
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            fire(b.id)
        }
        setOnLongClickListener {
            editCode(b)
            true
        }
    }

    private fun weightParams() =
        LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            setMargins(dp(2), dp(2), dp(2), dp(2))
        }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun hex(v: Int) = "0x" + String.format("%02X", v)

    // ---------- hardware keys / D-pad ----------

    private fun keyToId(keyCode: Int): String? = when (keyCode) {
        KeyEvent.KEYCODE_DPAD_UP -> "up"
        KeyEvent.KEYCODE_DPAD_DOWN -> "down"
        KeyEvent.KEYCODE_DPAD_LEFT -> "left"
        KeyEvent.KEYCODE_DPAD_RIGHT -> "right"
        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> "ok"
        KeyEvent.KEYCODE_MENU -> "menu"
        KeyEvent.KEYCODE_ESCAPE -> "exit"
        KeyEvent.KEYCODE_PAGE_UP -> "chup"
        KeyEvent.KEYCODE_PAGE_DOWN -> "chdn"
        in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> "n" + (keyCode - KeyEvent.KEYCODE_0)
        else -> null
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val id = keyToId(event.keyCode)
        if (id != null) {
            if (event.action == KeyEvent.ACTION_DOWN) fire(id)
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    // ---------- codes ----------

    private fun currentAddress(): Int = prefs.getInt("address", DEFAULT_ADDRESS)

    private fun currentCode(b: Btn): Int = prefs.getInt(b.id, b.code)

    private fun fire(id: String) {
        val b = BY_ID[id] ?: return
        send(currentAddress(), currentCode(b))
    }

    private fun parseHex(s: String, max: Int): Int? {
        val v = s.trim().removePrefix("0x").removePrefix("0X").toIntOrNull(16)
        return if (v != null && v in 0..max) v else null
    }

    private fun editCode(b: Btn) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT
            setText(String.format("%02X", currentCode(b)))
            setSelection(text.length)
        }
        var dlg: AlertDialog? = null
        fun step(delta: Int) {
            val v = ((parseHex(input.text.toString(), 0xFF) ?: 0) + delta) and 0xFF
            input.setText(String.format("%02X", v))
            input.setSelection(input.text.length)
            send(currentAddress(), v)
        }
        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(Button(context).apply { text = "-1"; setOnClickListener { step(-1) } }, weightParams())
            addView(Button(context).apply {
                text = "Send"
                setOnClickListener {
                    parseHex(input.text.toString(), 0xFF)?.let { send(currentAddress(), it) }
                }
            }, weightParams())
            addView(Button(context).apply { text = "+1"; setOnClickListener { step(1) } }, weightParams())
        }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(TextView(context).apply {
                text = "NEC command byte (hex). Use -1 / +1 to step through codes: each step is sent to the TV, so you can find the one that works, then Save."
                textSize = 12f
            })
            addView(input)
            addView(buttons)
            addView(Button(context).apply {
                text = "Auto-scan for this button"
                isAllCaps = false
                setOnClickListener {
                    dlg?.dismiss()
                    scanCode(b)
                }
            })
        }
        dlg = AlertDialog.Builder(this)
            .setTitle(b.label)
            .setView(body)
            .setPositiveButton("Save") { _, _ ->
                val v = parseHex(input.text.toString(), 0xFF)
                val owner = if (v != null) takenCodes(b.id)[v] else null
                if (v == null) Toast.makeText(this, "Enter a hex value 00-FF", Toast.LENGTH_SHORT).show()
                else if (owner != null) Toast.makeText(this, hex(v) + " is already used by " + owner.label, Toast.LENGTH_LONG).show()
                else prefs.edit().putInt(b.id, v).apply()
            }
            .setNeutralButton("Reset") { _, _ -> prefs.edit().remove(b.id).apply() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /** Codes already taken by another button: confirmed Toshiba basics plus anything the user saved. */
    private val knownIds = setOf(
        "power", "timer", "mute", "volup", "voldn", "chup", "chdn",
        "source", "home", "menu", "options", "netflix", "browser",
        "n0", "n1", "n2", "n3", "n4", "n5", "n6", "n7", "n8", "n9"
    )

    private fun takenCodes(except: String): Map<Int, Btn> {
        val m = HashMap<Int, Btn>()
        for (other in ALL_BUTTONS) {
            if (other.id == except) continue
            if (prefs.contains(other.id)) m[prefs.getInt(other.id, other.code)] = other
            else if (other.id in knownIds) m[other.code] = other
        }
        return m
    }

    private fun scanCode(b: Btn) {
        val taken = takenCodes(b.id)
        val codes = (0..255).filter { it !in taken }
        if (codes.isEmpty()) return
        val handler = Handler(Looper.getMainLooper())
        var running = true
        val startAt = codes.indexOfFirst { it >= currentCode(b) }
        var pos = (if (startAt < 0) 0 else startAt) - 1

        val status = TextView(this).apply {
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
        }
        val pauseBtn = Button(this).apply { text = "Pause"; isAllCaps = false }
        lateinit var tick: Runnable

        fun show() {
            val c = codes[pos.coerceIn(0, codes.size - 1)]
            status.text = b.label + "\nCode " + hex(c) + "  (" + (pos + 1) + " of " + codes.size + ")"
        }
        tick = Runnable {
            if (running) {
                if (pos < codes.size - 1) {
                    pos++
                    send(currentAddress(), codes[pos])
                    show()
                    handler.postDelayed(tick, 800)
                } else {
                    running = false
                    status.text = "Tried every remaining code. Nothing left."
                    pauseBtn.text = "Start over"
                }
            }
        }
        pauseBtn.setOnClickListener {
            if (running) {
                running = false
                handler.removeCallbacks(tick)
                pauseBtn.text = "Resume"
            } else {
                if (pos >= codes.size - 1) pos = -1
                running = true
                pauseBtn.text = "Pause"
                handler.post(tick)
            }
        }
        val backBtn = Button(this).apply {
            text = "Back"
            isAllCaps = false
            setOnClickListener {
                running = false
                handler.removeCallbacks(tick)
                pauseBtn.text = "Resume"
                pos = (pos - 1).coerceAtLeast(0)
                send(currentAddress(), codes[pos])
                show()
            }
        }
        val resendBtn = Button(this).apply {
            text = "Resend"
            isAllCaps = false
            setOnClickListener {
                if (pos >= 0) send(currentAddress(), codes[pos])
            }
        }

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(TextView(context).apply {
                text = "Watch the TV. The moment it reacts to " + b.label +
                    ", tap Pause, use Back/Resend to find the exact code, then Save. " +
                    "Codes used by other buttons are skipped. Other codes may open menus on the TV; press Exit on the TV remote if that happens."
                textSize = 12f
            })
            addView(status)
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(pauseBtn, weightParams())
                addView(backBtn, weightParams())
                addView(resendBtn, weightParams())
            })
        }
        val dialog = AlertDialog.Builder(this)
            .setTitle("Auto-scan: " + b.label)
            .setView(body)
            .setPositiveButton("Save this code", null)
            .setNegativeButton("Close", null)
            .create()
        dialog.setOnDismissListener {
            running = false
            handler.removeCallbacks(tick)
        }
        dialog.show()
        // override so tapping Save does not dismiss when nothing has been sent yet
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (pos < 0) {
                Toast.makeText(this, "Nothing sent yet", Toast.LENGTH_SHORT).show()
            } else {
                val c = codes[pos]
                prefs.edit().putInt(b.id, c).apply()
                Toast.makeText(this, b.label + " = " + hex(c) + " saved", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }
        handler.post(tick)
    }

    private fun editAddress(label: Button) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT
            setText(String.format("%02X", currentAddress()))
            setSelection(text.length)
        }
        val test = Button(this).apply {
            text = "Test with Power"
            setOnClickListener {
                val a = parseHex(input.text.toString(), 0xFFFF)
                if (a != null) send(a, currentCode(BY_ID.getValue("power")))
            }
        }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(TextView(context).apply {
                text = "NEC address (hex). 00-FF is standard NEC; 4 digits (e.g. 40BF) is extended. Default is Toshiba 40."
                textSize = 12f
            })
            addView(input)
            addView(test)
        }
        AlertDialog.Builder(this)
            .setTitle("IR address")
            .setView(body)
            .setPositiveButton("Save") { _, _ ->
                val a = parseHex(input.text.toString(), 0xFFFF)
                if (a != null) {
                    prefs.edit().putInt("address", a).apply()
                    label.text = "IR address: " + hex(a)
                } else Toast.makeText(this, "Enter a hex value", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Reset") { _, _ ->
                prefs.edit().remove("address").apply()
                label.text = "IR address: " + hex(DEFAULT_ADDRESS)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ---------- IR ----------

    private fun send(address: Int, command: Int) {
        val manager = ir
        if (manager == null || !manager.hasIrEmitter()) {
            Toast.makeText(this, "No IR blaster on this phone", Toast.LENGTH_SHORT).show()
            return
        }
        manager.transmit(38000, necPattern(address, command))
    }

    private fun necPattern(address: Int, command: Int): IntArray {
        val p = ArrayList<Int>()
        p.add(9000); p.add(4500)
        fun byte(v: Int) {
            for (i in 0..7) {
                p.add(560)
                p.add(if (((v shr i) and 1) == 1) 1690 else 560)
            }
        }
        if (address > 0xFF) {            // extended NEC: 16-bit address, low byte first
            byte(address and 0xFF)
            byte((address shr 8) and 0xFF)
        } else {                         // standard NEC: address + inverse
            byte(address)
            byte(address.inv() and 0xFF)
        }
        byte(command)
        byte(command.inv() and 0xFF)
        p.add(560)
        return p.toIntArray()
    }
}
