package com.mrandri.ioslab

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class MainActivity : AppCompatActivity() {

    private external fun inspectImage(path: String): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val kit = intent?.getStringExtra("kit") ?: "default"
        val kitDirPath = intent?.getStringExtra("kit_dir") ?: "/data/local/tmp/mrioslab"
        val kitDir = File(kitDirPath)

        Log.i(TAG, "KIT_REQ: kit=$kit dir=$kitDirPath exists=${kitDir.exists()} isDir=${kitDir.isDirectory}")

        val target = if (kitDir.isDirectory) {
            kitDir.listFiles()
                ?.filter { it.isFile && it.length() > 0 }
                ?.maxByOrNull { it.length() }
        } else {
            null
        }

        if (target == null) {
            val fallback = File("/data/local/tmp/mrioslab/ios_test.bin")
            Log.w(TAG, "KIT_EMPTY: no files in $kitDirPath, fallback=${fallback.absolutePath}")
            if (fallback.exists()) {
                val res = inspectImage(fallback.absolutePath)
                Log.i(TAG, "FALLBACK: $res")
            }
            return
        }

        Log.i(TAG, "KIT_TARGET: file=${target.name} size=${target.length()}")
        val res = inspectImage(target.absolutePath)
        Log.i(TAG, "KIT_RESULT: $res")
    }

    companion object {
        private const val TAG = "MrIOSLab"
        init {
            System.loadLibrary("mrioslab")
        }
    }
}
