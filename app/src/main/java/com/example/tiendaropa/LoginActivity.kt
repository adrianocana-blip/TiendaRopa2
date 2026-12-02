package com.example.tiendaropa

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException

class LoginActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()

        // 1. Comprobar si ya hay una sesión activa antes de mostrar Login
        if (auth.currentUser != null) {
            irAPantallaPrincipal()
            return
        }

        setContentView(R.layout.activity_login)

        val etEmail = findViewById<EditText>(R.id.etEmailLogin)
        val etPassword = findViewById<EditText>(R.id.etPasswordLogin)
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)
        val progressBar = findViewById<ProgressBar>(R.id.progressBarLogin)
        val tvIrRegistro = findViewById<TextView>(R.id.tvIrRegistro)

        tvIrRegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        btnIniciarSesion.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // Validaciones en local
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Rellena el correo y la contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "El formato del correo no es válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Mostrar carga y desactivar botón
            progressBar.visibility = View.VISIBLE
            btnIniciarSesion.isEnabled = false

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    progressBar.visibility = View.GONE
                    btnIniciarSesion.isEnabled = true

                    if (task.isSuccessful) {
                        irAPantallaPrincipal()
                    } else {
                        mostrarErrorFirebase(task.exception)
                    }
                }
        }
    }

    private fun irAPantallaPrincipal() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun mostrarErrorFirebase(exception: Exception?) {
        val mensaje = when (exception) {
            is FirebaseNetworkException -> "No hay conexión a internet. Revisa tu red."
            is FirebaseTooManyRequestsException -> "Demasiados intentos fallidos. Inténtalo más tarde."
            is FirebaseAuthException -> {
                when (exception.errorCode) {
                    "ERROR_INVALID_CREDENTIAL",
                    "ERROR_WRONG_PASSWORD",
                    "ERROR_USER_NOT_FOUND" -> "Correo o contraseña incorrectos."
                    "ERROR_INVALID_EMAIL" -> "El formato del correo no es válido."
                    "ERROR_USER_DISABLED" -> "Esta cuenta ha sido deshabilitada."
                    else -> "Error al iniciar sesión: ${exception.errorCode}"
                }
            }
            else -> "Ha ocurrido un error inesperado al iniciar sesión."
        }
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}