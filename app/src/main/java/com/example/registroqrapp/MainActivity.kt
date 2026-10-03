package com.example.registroqrapp

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

class MainActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = FirebaseFirestore.getInstance()

        val btnEscanear = findViewById<Button>(R.id.btnEscanear)
        val tvEstado = findViewById<TextView>(R.id.tvEstado)

        // Inicializamos el escáner de Google
        val scanner = GmsBarcodeScanning.getClient(this)

        btnEscanear.setOnClickListener {
            // Sacamos el correo de la sesión actual
            val correoUsuario = FirebaseAuth.getInstance().currentUser?.email ?: "Desconocido"

            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    val valorQR = barcode.rawValue
                    tvEstado.text = getString(R.string.estado_guardando, correoUsuario)
                    guardarAsistencia(correoUsuario, valorQR, tvEstado)
                }
                .addOnFailureListener { e ->
                    tvEstado.text = getString(R.string.estado_error_escanear, e.message ?: "")
                }
        }
    }

    private fun guardarAsistencia(correo: String, valorQR: String?, tvEstado: TextView) {
        val registro = hashMapOf(
            "correo" to correo,
            "codigo_qr" to valorQR,
            "fecha_hora" to com.google.firebase.Timestamp.now(),
        )

        db.collection("asistencias").add(registro)
            .addOnSuccessListener {
                tvEstado.text = getString(R.string.estado_exito)
            }
            .addOnFailureListener { e ->
                tvEstado.text = getString(R.string.estado_error_firebase, e.message ?: "")
            }
    }
}