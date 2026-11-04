package com.example.registroqrapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.toColorInt
import com.google.firebase.auth.FirebaseAuth
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnEscanear = findViewById<Button>(R.id.btnEscanear)
        val tvEstado = findViewById<TextView>(R.id.tvEstado)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // Inicializamos el escáner de Google
        val scanner = GmsBarcodeScanning.getClient(this)

        // Observamos el LiveData del ViewModel
        viewModel.estadoAsistencia.observe(this) { (mensaje, esExito) ->
            tvEstado.text = mensaje
            if (mensaje.startsWith("Guardando")) {
                tvEstado.setTextColor("#1976D2".toColorInt()) // Azul para estado de carga/info
            } else if (esExito) {
                tvEstado.setTextColor("#388E3C".toColorInt()) // Verde para éxito
            } else {
                tvEstado.setTextColor("#D32F2F".toColorInt()) // Rojo para error
            }
        }

        // Botón para ESCANEAR
        btnEscanear.setOnClickListener {
            val correoUsuario = FirebaseAuth.getInstance().currentUser?.email ?: "Desconocido"

            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    val valorQR = barcode.rawValue ?: ""
                    viewModel.procesarAsistencia(correoUsuario, valorQR)
                }
                .addOnFailureListener { e ->
                    viewModel.emitirErrorScanner(e.message ?: "")
                }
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