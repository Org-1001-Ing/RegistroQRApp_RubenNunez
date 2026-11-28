package com.example.registroqrapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si ya hay sesión activa, redirigir a MainActivity inmediatamente
        if (viewModel.haySesionActiva()) {
            irAPantallaPrincipal()
            return
        }

        setContentView(R.layout.activity_login)

        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegistro = findViewById<Button>(R.id.btnRegistro)
        val progressBar = findViewById<ProgressBar>(R.id.progressBarLogin)

        // Observar los estados del LoginViewModel
        viewModel.authState.observe(this) { state ->
            when (state) {
                is AuthState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    btnLogin.isEnabled = false
                    btnRegistro.isEnabled = false
                }
                is AuthState.Success -> {
                    progressBar.visibility = View.GONE
                    btnLogin.isEnabled = true
                    btnRegistro.isEnabled = true
                    irAPantallaPrincipal()
                }
                is AuthState.Error -> {
                    progressBar.visibility = View.GONE
                    btnLogin.isEnabled = true
                    btnRegistro.isEnabled = true
                    Toast.makeText(this, state.mensaje, Toast.LENGTH_LONG).show()
                }
            }
        }

        // Botón para INICIAR SESIÓN
        btnLogin.setOnClickListener {
            val email = etEmail.text?.toString().orEmpty()
            val password = etPassword.text?.toString().orEmpty()
            viewModel.iniciarSesion(email, password)
        }

        // Botón para REGISTRAR usuario
        btnRegistro.setOnClickListener {
            val email = etEmail.text?.toString().orEmpty()
            val password = etPassword.text?.toString().orEmpty()
            viewModel.registrarUsuario(email, password)
        }
    }

    private fun irAPantallaPrincipal() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
