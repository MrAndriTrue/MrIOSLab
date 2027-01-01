package com.mrandri.ioslab

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {

    private external fun inspectImage(path: String): String

    private lateinit var dirInput: EditText
    private lateinit var statusView: TextView
    private lateinit var logView: TextView
    private lateinit var logScroll: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0D1015"))
            setPadding(28, 36, 28, 28)
        }

        val title = TextView(this).apply {
            text = "MrIOSLab // Host & Kit Console"
            setTextColor(Color.parseColor("#E6EDF3"))
            textSize = 18f
            typeface = Typeface.MONOSPACE
        }

        statusView = TextView(this).apply {
            text = "STATE: IDLE | ABI: arm64-v8a"
            setTextColor(Color.parseColor("#7EE787"))
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setPadding(0, 8, 0, 14)
        }

        dirInput = EditText(this).apply {
            setText("/data/local/tmp/mrioslab/hosted7")
            setTextColor(Color.parseColor("#E6EDF3"))
            setBackgroundColor(Color.parseColor("#161B22"))
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setPadding(20, 16, 20, 16)
        }

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 14, 0, 14)
        }

        val btnHosted7 = Button(this).apply {
            text = "hosted7"
            setOnClickListener {
                dirInput.setText("/data/local/tmp/mrioslab/hosted7")
                runProbe("hosted7", dirInput.text.toString().trim())
            }
        }
        val btnHosted16 = Button(this).apply {
            text = "hosted16"
            setOnClickListener {
                dirInput.setText("/data/local/tmp/mrioslab/hosted16")
                runProbe("hosted16", dirInput.text.toString().trim())
            }
        }
        val btnClear = Button(this).apply {
            text = "Clear"
            setOnClickListener { logView.text = "" }
        }

        actions.addView(btnHosted7)
        actions.addView(btnHosted16)
        actions.addView(btnClear)

        val viewport = TextView(this).apply {
            text = "[ VIEWPORT ]\nNo active guest framebuffer\nAttach kit binaries to kit_dir"
            setTextColor(Color.parseColor("#8B949E"))
            setBackgroundColor(Color.parseColor("#11161D"))
            textSize = 13f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
            setPadding(20, 48, 20, 48)
        }

        logView = TextView(this).apply {
            setTextColor(Color.parseColor("#C9D1D9"))
            textSize = 12f
            typeface = Typeface.MONOSPACE
        }

        logScroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#090C10"))
            setPadding(18, 18, 18, 18)
            addView(logView)
        }

        root.addView(title)
        root.addView(statusView)
        root.addView(dirInput)
        root.addView(actions)
        root.addView(viewport)
        root.addView(logScroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))

        setContentView(root)
    }

    private fun handleIntent(intent: Intent?) {
        val kit = intent?.getStringExtra("kit") ?: "hosted7"
        val kitDirPath = intent?.getStringExtra("kit_dir") ?: "/data/local/tmp/mrioslab/hosted7"
        dirInput.setText(kitDirPath)
        runProbe(kit, kitDirPath)
    }

    private fun runProbe(kit: String, kitDirPath: String) {
        val kitDir = File(kitDirPath)
        appendLog("KIT_REQ: kit=$kit dir=$kitDirPath exists=${kitDir.exists()} isDir=${kitDir.isDirectory}")

        val target = if (kitDir.isDirectory) {
            kitDir.listFiles()?.filter { it.isFile && it.length() > 0 }?.maxByOrNull { it.length() }
        } else null

        if (target == null) {
            val fallback = File("/data/local/tmp/mrioslab/ios_test.bin")
            statusView.text = "STATE: KIT_EMPTY (FALLBACK)"
            appendLog("KIT_EMPTY: no files in $kitDirPath")
            if (fallback.exists()) {
                val res = inspectImage(fallback.absolutePath)
                appendLog("FALLBACK: $res")
            }
            return
        }

        statusView.text = "STATE: PROBED (${target.name})"
        appendLog("KIT_TARGET: file=${target.name} size=${target.length()}")
        val res = inspectImage(target.absolutePath)
        appendLog("KIT_RESULT: $res")
    }

    private fun appendLog(line: String) {
        Log.i(TAG, line)
        logView.append("$line\n")
        logScroll.post { logScroll.fullScroll(ScrollView.FOCUS_DOWN) }
    }

    companion object {
        private const val TAG = "MrIOSLab"
        init {
            System.loadLibrary("mrioslab")
        }
    }
}
