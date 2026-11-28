package com.example.registroqrapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

sealed class AsistenciaState {
    object Loading : AsistenciaState()
    data class Success(val mensaje: String) : AsistenciaState()
    data class Error(val mensaje: String) : AsistenciaState()
}

class MainViewModel(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) : ViewModel() {

    private val _estadoAsistencia = MutableLiveData<AsistenciaState>()
    val estadoAsistencia: LiveData<AsistenciaState> get() = _estadoAsistencia

    fun procesarAsistencia(correo: String, valorQR: String) {
        if (valorQR.isBlank()) {
            _estadoAsistencia.value = AsistenciaState.Error("Código QR inválido o expirado")
            return
        }

        _estadoAsistencia.value = AsistenciaState.Loading

        // Consultar el documento codigos_diarios/actual en Cloud Firestore
        db.collection("codigos_diarios").document("actual")
            .get()
            .addOnSuccessListener { documentSnapshot ->
                if (!documentSnapshot.exists()) {
                    _estadoAsistencia.value = AsistenciaState.Error("Código QR inválido o expirado")
                    return@addOnSuccessListener
                }

                val codigoEsperado = documentSnapshot.getString("codigo")
                if ((codigoEsperado == null) || (codigoEsperado != valorQR)) {
                    _estadoAsistencia.value = AsistenciaState.Error("Código QR inválido o expirado")
                    return@addOnSuccessListener
                }

                // Si coinciden, guardar en la colección asistencias con la hora del servidor
                val registro = hashMapOf(
                    "correo" to correo,
                    "codigo_qr" to valorQR,
                    "fecha_hora" to FieldValue.serverTimestamp(),
                )

                db.collection("asistencias")
                    .add(registro)
                    .addOnSuccessListener {
                        _estadoAsistencia.value = AsistenciaState.Success("¡Asistencia registrada con éxito!")
                    }
                    .addOnFailureListener { e ->
                        val mensajeError = e.localizedMessage ?: "Error al registrar asistencia"
                        _estadoAsistencia.value = AsistenciaState.Error("Error de Firebase: $mensajeError")
                    }
            }
            .addOnFailureListener { e ->
                val mensajeError = e.localizedMessage ?: "Error al verificar código"
                _estadoAsistencia.value = AsistenciaState.Error("Error de Firebase: $mensajeError")
            }
    }

    /**
     * Función de prueba / simulación:
     * 1. Asegura que el documento 'codigos_diarios/actual' tenga el código de prueba ("QR-TEST-2026").
     * 2. Registra directamente una asistencia en la colección 'asistencias' con fecha_hora del servidor.
     */
    fun simularRegistroAsistencia(correo: String, codigoPrueba: String = "QR-TEST-2026") {
        _estadoAsistencia.value = AsistenciaState.Loading

        // Paso 1: Configurar el código diario actual para que exista en Firestore
        val datosCodigo = hashMapOf("codigo" to codigoPrueba)
        db.collection("codigos_diarios").document("actual")
            .set(datosCodigo)
            .addOnSuccessListener {
                // Paso 2: Registrar la asistencia simulada
                val registro = hashMapOf(
                    "correo" to correo,
                    "codigo_qr" to codigoPrueba,
                    "fecha_hora" to FieldValue.serverTimestamp(),
                )

                db.collection("asistencias")
                    .add(registro)
                    .addOnSuccessListener { docRef ->
                        _estadoAsistencia.value = AsistenciaState.Success(
                            "¡Simulación exitosa!\nGuardado en 'asistencias' con ID:\n${docRef.id}"
                        )
                    }
                    .addOnFailureListener { e ->
                        val mensajeError = e.localizedMessage ?: "Error al registrar asistencia simulada"
                        _estadoAsistencia.value = AsistenciaState.Error("Error de Firebase: $mensajeError")
                    }
            }
            .addOnFailureListener { e ->
                val mensajeError = e.localizedMessage ?: "Error al configurar código diario"
                _estadoAsistencia.value = AsistenciaState.Error("Error de Firebase: $mensajeError")
            }
    }

    fun emitirErrorScanner(mensaje: String) {
        _estadoAsistencia.value = AsistenciaState.Error("Error al escanear: $mensaje")
    }
}
