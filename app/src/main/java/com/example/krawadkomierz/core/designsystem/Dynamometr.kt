package com.example.krawadkomierz.core.designsystem

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private const val MANUFACTURER_ID = 0x0100
private const val PACKET_TIMEOUT_MS = 1000L
private const val MIN_PACKET_LENGTH = 12

sealed interface DynamometerError {
    val message: String

    data object BluetoothUnsupported : DynamometerError {
        override val message = "Urządzenie nie obsługuje Bluetooth"
    }

    data object BluetoothDisabled : DynamometerError {
        override val message = "Włącz Bluetooth, aby połączyć z siłomierzem"
    }

    data object LocationDisabled : DynamometerError {
        override val message = "Włącz lokalizację (wymagane do skanowania BLE)"
    }

    data object PermissionDenied : DynamometerError {
        override val message = "Brak uprawnień do skanowania Bluetooth"
    }

    data class ScanFailed(val errorCode: Int) : DynamometerError {
        override val message = "Błąd skanowania BLE (kod: $errorCode)"
    }
}

class Dynamometer(private val context: Context) {

    var latestKg by mutableFloatStateOf(0f)
        private set

    var error by mutableStateOf<DynamometerError?>(null)
        private set

    private var lastPacketTime = 0L
    private var scanner: BluetoothLeScanner? = null

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val data = result.scanRecord?.getManufacturerSpecificData(MANUFACTURER_ID) ?: return
            if (data.size < MIN_PACKET_LENGTH) return

            val rawForce = data[10].toUnsignedInt() * 256 + data[11].toUnsignedInt()
            latestKg = rawForce / 100f
            lastPacketTime = System.currentTimeMillis()
            error = null
        }

        override fun onScanFailed(errorCode: Int) {
            scanner = null
            error = DynamometerError.ScanFailed(errorCode)
        }
    }

    fun isActive(): Boolean =
        error == null && (System.currentTimeMillis() - lastPacketTime < PACKET_TIMEOUT_MS)

    fun onPermissionResult(granted: Boolean) {
        if (granted) {
            start()
        } else {
            error = DynamometerError.PermissionDenied
        }
    }

    fun start() {
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
        if (adapter == null) {
            error = DynamometerError.BluetoothUnsupported
            return
        }

        if (!adapter.isEnabled) {
            error = DynamometerError.BluetoothDisabled
            return
        }

        if (!hasRequiredPermissions()) {
            error = DynamometerError.PermissionDenied
            return
        }

        if (!isLocationEnabledIfRequired()) {
            error = DynamometerError.LocationDisabled
            return
        }

        val bluetoothScanner = adapter.bluetoothLeScanner
        if (bluetoothScanner == null) {
            error = DynamometerError.BluetoothDisabled
            return
        }

        val filter = ScanFilter.Builder()
            .setManufacturerData(MANUFACTURER_ID, ByteArray(0))
            .build()

        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        try {
            stop()
            bluetoothScanner.startScan(listOf(filter), settings, scanCallback)
            scanner = bluetoothScanner
            error = null
        } catch (_: SecurityException) {
            error = DynamometerError.PermissionDenied
        } catch (_: IllegalStateException) {
            error = DynamometerError.BluetoothDisabled
        }
    }

    fun stop() {
        try {
            scanner?.stopScan(scanCallback)
        } catch (_: SecurityException) {
        } catch (_: IllegalStateException) {
        } finally {
            scanner = null
        }
    }

    fun onBluetoothStateChanged(state: Int) {
        when (state) {
            BluetoothAdapter.STATE_ON -> start()
            BluetoothAdapter.STATE_OFF, BluetoothAdapter.STATE_TURNING_OFF -> {
                stop()
                error = DynamometerError.BluetoothDisabled
            }
        }
    }

    private fun hasRequiredPermissions(): Boolean =
        ContextCompat.checkSelfPermission(context, requiredBluetoothPermission()) ==
                PackageManager.PERMISSION_GRANTED

    private fun isLocationEnabledIfRequired(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return true
        val locationManager = context.getSystemService(LocationManager::class.java) ?: return false
        return LocationManagerCompat.isLocationEnabled(locationManager)
    }

    private fun Byte.toUnsignedInt(): Int = toInt() and 0xFF
}

fun requiredBluetoothPermission(): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Manifest.permission.BLUETOOTH_SCAN
    } else {
        Manifest.permission.ACCESS_FINE_LOCATION
    }

@Composable
fun rememberDynamometer(): Dynamometer {
    val context = LocalContext.current
    val dynamometer = remember { Dynamometer(context.applicationContext) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        dynamometer.onPermissionResult(granted)
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(requiredBluetoothPermission())
    }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                    val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    dynamometer.onBluetoothStateChanged(state)
                }
            }
        }

        val filter = IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        onDispose {
            context.unregisterReceiver(receiver)
            dynamometer.stop()
        }
    }

    return dynamometer
}

@Composable
fun DynamometerStatus(dynamometer: Dynamometer) {
    var connected by remember { mutableStateOf(false) }

    LaunchedEffect(dynamometer) {
        while (true) {
            connected = dynamometer.isActive()
            delay(500.milliseconds)
        }
    }

    val currentError = dynamometer.error
    when {
        currentError != null -> Text(
            text = currentError.message,
            color = MaterialTheme.colorScheme.error
        )
        connected -> Text(text = "Siłomierz: WH-C06")
        else -> Text(text = "Szukam siłomierza…")
    }
}