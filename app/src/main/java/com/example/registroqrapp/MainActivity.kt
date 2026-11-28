package com.example.registroqrapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tvUsuario = findViewById<TextView>(R.id.tvUsuario)
        val btnEscanear = findViewById<Button>(R.id.btnEscanear)
        val btnSimularQR = findViewById<Button>(R.id.btnSimularQR)
        val progressBar = findViewById<ProgressBar>(R.id.progressBarMain)
        val tvEstado = findViewById<TextView>(R.id.tvEstado)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // Mostrar el correo del usuario autenticado
        val currentUser = FirebaseAuth.getInstance().currentUser
        val correoUsuario = currentUser?.email ?: getString(R.string.usuario_desconocido)
        tvUsuario.text = getString(R.string.usuario_conectado, correoUsuario)

        // Inicializar el escáner de Google Play Services
        val scanner = GmsBarcodeScanning.getClient(this)

        // Observar el estado de asistencia desde el MainViewModel
        viewModel.estadoAsistencia.observe(this) { state ->
            when (state) {
                is AsistenciaState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    btnEscanear.isEnabled = false
                    btnSimularQR.isEnabled = false
                    tvEstado.text = getString(R.string.estado_validando_qr)
                    tvEstado.setTextColor(ContextCompat.getColor(this, R.color.blue_info))
                }
                is AsistenciaState.Success -> {
                    progressBar.visibility = View.GONE
                    btnEscanear.isEnabled = true
                    btnSimularQR.isEnabled = true
                    tvEstado.text = state.mensaje
                    tvEstado.setTextColor(ContextCompat.getColor(this, R.color.green_success))
                }
                is AsistenciaState.Error -> {
                    progressBar.visibility = View.GONE
                    btnEscanear.isEnabled = true
                    btnSimularQR.isEnabled = true
                    tvEstado.text = state.mensaje
                    tvEstado.setTextColor(ContextCompat.getColor(this, R.color.red_error))
                }
            }
        }

        // Botón para ESCANEAR QR con cámara real
        btnEscanear.setOnClickListener {
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    val valorQR = barcode.rawValue.orEmpty()
                    viewModel.procesarAsistencia(correoUsuario, valorQR)
                }
                .addOnFailureListener { e ->
                    viewModel.emitirErrorScanner(e.localizedMessage.orEmpty())
                }
        }

        // Botón para SIMULAR LECTURA DE QR (Prueba directa contra Firestore)
        btnSimularQR.setOnClickListener {
            viewModel.simularRegistroAsistencia(correoUsuario)
        }

        // Botón para CERRAR SESIÓN
        btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
