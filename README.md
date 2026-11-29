# Registro de Asistencia por QR (`RegistroQRApp`)

Aplicación móvil nativa para Android desarrollada en **Kotlin** que permite a los empleados de **Papelería Central** registrar su hora de entrada escaneando un código QR diario, almacenando la asistencia en tiempo real en **Cloud Firestore**.

---

## Características principales

- **Autenticación segura:** Registro e inicio de sesión con correo y contraseña mediante **Firebase Authentication**, con sesión persistente y cierre de sesión seguro.
- **Escaneo rápido de QR:** Integración con **Google ML Kit Code Scanner** (sin necesidad de solicitar permisos manuales de cámara).
- **Validación en la nube:** Verifica automáticamente que el código escaneado coincida con el código vigente del día (`codigos_diarios/actual`) en Firestore.
- **Hora confiable del servidor:** Registra la fecha y hora exacta utilizando `FieldValue.serverTimestamp()` para evitar alteraciones desde el dispositivo.
- **Arquitectura MVVM:** Separación de lógica de negocio e interfaz mediante `ViewModel` y `LiveData` (`LoginViewModel` y `MainViewModel`).
- **Interfaz Material Design:** Retroalimentación visual con estados de carga (`ProgressBar`), colores de estado (éxito/error) y visualización del usuario autenticado.

---

## Tecnologías utilizadas

| Categoría | Tecnología |
| :--- | :--- |
| **Lenguaje** | Kotlin |
| **IDE y Compilación** | Android Studio, Gradle (Kotlin DSL) |
| **Interfaz** | XML, Material Components |
| **Arquitectura** | MVVM (Android Architecture Components: `ViewModel`, `LiveData`) |
| **Backend (BaaS)** | Firebase Authentication, Cloud Firestore |
| **Escáner QR** | Google Play Services – ML Kit Code Scanner (`play-services-code-scanner`) |

---

## Estructura de datos en Firestore

- **`codigos_diarios/actual`**
  - `codigo` (`String`): Código QR vigente del día (ej. `PAPELERIA-HOY-2026`).
- **`asistencias/{autoId}`**
  - `correo` (`String`): Correo electrónico del empleado autenticado.
  - `codigo_qr` (`String`): Valor del código QR escaneado.
  - `fecha_hora` (`Timestamp`): Fecha y hora generada por el servidor de Firebase.

---

## Instalación y configuración

1. **Clonar el repositorio:**
   ```bash
   git clone [https://github.com/ElRunti/RegistroQRApp.git](https://github.com/ElRunti/RegistroQRApp.git)
