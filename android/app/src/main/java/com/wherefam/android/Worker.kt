package com.wherefam.android

import android.content.Context
import android.util.Log
import java.io.BufferedReader
import java.io.InputStreamReader
import to.holepunch.bare.kit.Worklet
import to.holepunch.bare.kit.IPC

class Worker(private val context: Context) {
    private var worklet: Worklet? = null
    var ipc: IPC? = null

    fun start() {
        Log.d("Worker", "Starting worker...")
        try {
            val options = Worklet.Options().memoryLimit(32 * 1024 * 1024)
            worklet = Worklet(options)

            // Load bundle from assets
            val source = loadAsset("app.bundle")
            if (source.isEmpty()) {
                 Log.e("Worker", "Failed to load app.bundle")
                 return
            }

            // Start worklet
            worklet?.start("/app.js", source.toByteArray(Charsets.UTF_8), emptyArray())

            // Initialize IPC
            if (worklet != null) {
                ipc = IPC(worklet)
            }

            Log.d("Worker", "Worker started successfully")
        } catch (e: Exception) {
            Log.e("Worker", "Error starting worker", e)
        }
    }

    fun terminate() {
        Log.d("Worker", "Terminating worker...")
        worklet?.terminate()
        worklet = null
        ipc = null
    }

    private fun loadAsset(fileName: String): String {
        return try {
            val inputStream = context.assets.open(fileName)
            val reader = BufferedReader(InputStreamReader(inputStream))
            val sb = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                sb.append(line).append("\n")
            }
            reader.close()
            sb.toString()
        } catch (e: Exception) {
            Log.e("Worker", "Error loading asset $fileName", e)
            ""
        }
    }
}
