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
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestore

class RegistroActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val etNombre = findViewById<EditText>(R.id.etNombreRegistro)
        val etEmail = findViewById<EditText>(R.id.etEmailRegistro)
        val etPassword = findViewById<EditText>(R.id.etPasswordRegistro)
        val etRepetirPassword = findViewById<EditText>(R.id.etRepetirPasswordRegistro)
        val btnCrearCuenta = findViewById<Button>(R.id.btnCrearCuenta)
        val progressBar = findViewById<ProgressBar>(R.id.progressBarRegistro)
        val tvVolverLogin = findViewById<TextView>(R.id.tvVolverLogin)

        tvVolverLogin.setOnClickListener {
            finish()
        }

        btnCrearCuenta.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val repetirPassword = etRepetirPassword.text.toString().trim()

            // 1. Validaciones locales
            if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || repetirPassword.isEmpty()) {
                Toast.makeText(this, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "El formato del correo no es válido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != repetirPassword) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 2. Mostrar carga y desactivar botón
            progressBar.visibility = View.VISIBLE
            btnCrearCuenta.isEnabled = false

            // 3. Crear usuario en Firebase Authentication
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        val uid = auth.currentUser?.uid
                        if (uid != null) {
                            guardarPerfilFirestore(uid, nombre, email, progressBar, btnCrearCuenta)
                        } else {
                            progressBar.visibility = View.GONE
                            btnCrearCuenta.isEnabled = true
                            Toast.makeText(this, "No se pudo obtener el ID del usuario", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        progressBar.visibility = View.GONE
                        btnCrearCuenta.isEnabled = true
                        mostrarErrorRegistro(task.exception)
                    }
                }
        }
    }

    private fun guardarPerfilFirestore(
        uid: String,
        nombre: String,
        email: String,
        progressBar: ProgressBar,
        btnCrearCuenta: Button
    ) {
        val datosUsuario = hashMapOf(
            "nombre" to nombre,
            "email" to email,
            "fechaRegistro" to Timestamp.now()
        )

        db.collection("usuarios").document(uid)
            .set(datosUsuario)
            .addOnSuccessListener {
                progressBar.visibility = View.GONE
                btnCrearCuenta.isEnabled = true

                // Entrar a MainActivity borrando el historial para no volver atrás
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener {
                progressBar.visibility = View.GONE
                btnCrearCuenta.isEnabled = true
                Toast.makeText(
                    this,
                    "Cuenta creada, pero hubo un error al guardar el perfil en la nube.",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun mostrarErrorRegistro(exception: Exception?) {
        val mensaje = when (exception) {
            is FirebaseNetworkException -> "No hay conexión a internet. Revisa tu red."
            is FirebaseAuthException -> {
                when (exception.errorCode) {
                    "ERROR_EMAIL_ALREADY_IN_USE" -> "Ese correo ya está registrado."
                    "ERROR_WEAK_PASSWORD" -> "La contraseña es demasiado débil (mínimo 6 caracteres)."
                    "ERROR_INVALID_EMAIL" -> "El formato del correo no es válido."
                    else -> "Error al registrar: ${exception.errorCode}"
                }
            }
            else -> "Ha ocurrido un error inesperado al crear la cuenta."
        }
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}