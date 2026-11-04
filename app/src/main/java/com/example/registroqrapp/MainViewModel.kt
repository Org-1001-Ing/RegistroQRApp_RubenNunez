package com.example.registroqrapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

class MainViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    // Pair<Mensaje, esExito>
    private val _estadoAsistencia = MutableLiveData<Pair<String, Boolean>>()
    val estadoAsistencia: LiveData<Pair<String, Boolean>> get() = _estadoAsistencia

    fun procesarAsistencia(correo: String, valorQR: String) {
        // Validar que el código QR empiece con "APEX-"
        if (!valorQR.startsWith("APEX-")) {
            _estadoAsistencia.value = Pair("Código QR no válido. Debe iniciar con APEX-", false)
            return
        }

        // Mensaje de carga antes de guardar en Firestore
        _estadoAsistencia.value = Pair("Guardando asistencia para:\n$correo", true)

        val registro = hashMapOf(
            "correo" to correo,
            "codigo_qr" to valorQR,
            "fecha_hora" to Timestamp.now(),
        )

        db.collection("asistencias").add(registro)
            .addOnSuccessListener {
                _estadoAsistencia.value = Pair("¡Asistencia registrada con éxito!", true)
            }
            .addOnFailureListener { e ->
                _estadoAsistencia.value = Pair("Error de Firebase: ${e.message}", false)
            }
    }

    fun emitirErrorScanner(mensaje: String) {
        _estadoAsistencia.value = Pair("Error al escanear: $mensaje", false)
    }
}