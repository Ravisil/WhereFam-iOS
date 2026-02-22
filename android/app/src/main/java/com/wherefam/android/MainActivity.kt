package com.wherefam.android

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private var worker: Worker? = null
    private var ipcViewModel: IPCViewModel? = null
    private var locationManager: LocationManager? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            locationManager?.startUpdatingLocation()
        } else {
            Log.e("MainActivity", "Location permission denied")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize components
        try {
            worker = Worker(this)
            ipcViewModel = IPCViewModel()

            // Start Worker
            worker?.start()

            // Connect IPC
            if (worker?.ipc != null) {
                ipcViewModel?.configure(worker!!.ipc)
                lifecycleScope.launch {
                    ipcViewModel?.readFromIPC()
                }
            } else {
                Log.e("MainActivity", "Worker IPC not initialized")
            }

            // Initialize LocationManager
            locationManager = LocationManager(this, lifecycleScope) { lat, lon ->
                lifecycleScope.launch {
                    val message = mapOf(
                        "action" to "locationUpdate",
                        "data" to mapOf(
                            "latitude" to lat,
                            "longitude" to lon,
                            "timestamp" to System.currentTimeMillis()
                        )
                    )
                    ipcViewModel?.writeToIPC(message)
                }
            }

            // Check permissions and start location updates
            checkPermissions()

        } catch (e: Exception) {
            Log.e("MainActivity", "Error in onCreate", e)
        }
    }

    private fun checkPermissions() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            locationManager?.startUpdatingLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        locationManager?.stopUpdatingLocation()
        worker?.terminate()
    }
}
