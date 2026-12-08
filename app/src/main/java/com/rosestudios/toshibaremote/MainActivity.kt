package com.rosestudios.toshibaremote

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.HapticFeedbackConstants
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
            setPadding(dp(12), dp(12), dp(12), dp(24))
        }

        root.addView(TextView(this).apply {
            text = "Toshiba CT-8069"
            textSize = 22f
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(4))
        })
        root.addView(TextView(this).apply {
            text = "Point your phone's IR blaster at the TV. Long-press a button to edit its code."
            textSize = 12f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(8))
        })

        for (section in SECTIONS) {
            root.addView(TextView(this).apply {
                text = section.title
                textSize = 15f
                setPadding(dp(4), dp(16), 0, dp(4))
            })
            section.buttons.chunked(3).forEach { rowButtons ->
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                for (i in 0 until 3) {
                    val b = rowButtons.getOrNull(i)
                    if (b == null) {
                        row.addView(View(this), weightParams())
                    } else {
                        row.addView(makeButton(b), weightParams())
                    }
                }
                root.addView(row)
            }
        }

        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun makeButton(b: Btn): Button = Button(this).apply {
        text = b.label
        isAllCaps = false
        setOnClickListener {
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            send(currentCode(b))
        }
        setOnLongClickListener {
            editCode(b)
            true
        }
    }

    private fun currentCode(b: Btn): Int = prefs.getInt(b.id, b.code)

    private fun editCode(b: Btn) {
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT
            setText(String.format("%02X", currentCode(b)))
            setSelection(text.length)
        }
        AlertDialog.Builder(this)
            .setTitle("${b.label} - NEC command (hex)")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val v = input.text.toString().trim().removePrefix("0x").toIntOrNull(16)
                if (v != null && v in 0..255) prefs.edit().putInt(b.id, v).apply()
                else Toast.makeText(this, "Enter a hex value 00-FF", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Reset") { _, _ -> prefs.edit().remove(b.id).apply() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun send(command: Int) {
        val manager = ir
        if (manager == null || !manager.hasIrEmitter()) {
            Toast.makeText(this, "No IR blaster on this phone", Toast.LENGTH_SHORT).show()
            return
        }
        manager.transmit(38000, necPattern(TOSHIBA_ADDRESS, command))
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
        byte(address)
        byte(address.inv() and 0xFF)
        byte(command)
        byte(command.inv() and 0xFF)
        p.add(560)
        return p.toIntArray()
    }

    private fun weightParams() =
        LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
