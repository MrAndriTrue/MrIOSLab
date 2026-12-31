package com.mrandri.ioslab

import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {
    private lateinit var logView: TextView
    private lateinit var scrollView: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        scrollView = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#090B0E"))
            isFillViewport = true
        }

        logView = TextView(this).apply {
            setTextColor(Color.parseColor("#DCE7FF"))
            typeface = Typeface.MONOSPACE
            textSize = 13f
            setLineSpacing(6f, 1.0f)
            setPadding(24, 48, 24, 48)
        }

        scrollView.addView(logView)
        setContentView(scrollView)

        logLine("[00:00] MrIOSLab skeleton boot")
        logLine("[00:01] target: joyeuse / android 16 / kernel 4.14.356")

        val img = File("/data/local/tmp/mrioslab/ios_test.bin")
        if (img.exists()) {
            val status = NativeBridge.inspectImage(img.absolutePath)
            logLine("[00:02] $status")
        } else {
            logLine("[00:02] no image at /data/local/tmp/mrioslab/ios_test.bin")
            logLine("[00:03] ready for adb push")
        }
    }

    private fun logLine(line: String) {
        logView.append("$line\n")
        scrollView.post { scrollView.fullScroll(ScrollView.FOCUS_DOWN) }
    }
}

object NativeBridge {
    init {
        System.loadLibrary("ioslab_bridge")
    }
    external fun inspectImage(path: String): String
}
