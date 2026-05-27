package com.android.employeeapp


import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.android.employeeapp.navigation.AppNavGraph
import com.android.employeeapp.ui.theme.EmployeeAppTheme
import com.android.employeeapp.util.SecurityUtils

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // FLAG_SECURE: Mencegah screen capture, screenshot, hardware video-mirroring, & recording
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        enableEdgeToEdge()
        setContent {
            EmployeeAppTheme {
                // Deteksi Keamanan Integrity Root Device
                val isRooted = remember { SecurityUtils.isDeviceRooted() }
                var userAcknowledged by remember { mutableStateOf(!isRooted) }

                if (!userAcknowledged) {
                    AlertDialog(
                        onDismissRequest = { /* Diisolasi, user wajib memilih aksi tombol */ },
                        title = { Text("Peringatan Keamanan") },
                        text = {
                            Text(
                                "Device ini terdeteksi telah di-root atau dimodifikasi.\n\n" +
                                        "Keamanan data sensitif (termasuk data gaji karyawan) tidak dapat dijamin.\n\n" +
                                        "Sangat disarankan untuk tidak menggunakan aplikasi ini di device yang di-root."
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = { userAcknowledged = true }) {
                                Text("Lanjutkan (Risiko Sendiri)", color = MaterialTheme.colorScheme.error)
                            }
                        },
                        dismissButton = {
                            Button(onClick = { finish() }) {
                                Text("Keluar dari Aplikasi")
                            }
                        }
                    )
                } else {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        AppNavGraph()
                    }
                }
            }
        }
    }
}