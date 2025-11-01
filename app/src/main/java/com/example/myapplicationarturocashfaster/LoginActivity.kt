package com.example.myapplicationarturocashfaster

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import at.favre.lib.crypto.bcrypt.BCrypt
import kotlinx.coroutines.launch
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegister: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegister = findViewById(R.id.tvRegister)

        btnLogin.setOnClickListener { loginUser() }

        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun loginUser() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                // 🔥 PRIMERO: Probar búsqueda por correo electrónico
                var (user, message) = SupabaseManager.searchUserByEmail(email)

                // 🔥 SEGUNDO: Si no encuentra, probar búsqueda por identificación (por si usaste el mismo valor)
                if (user == null) {
                    Log.d("LoginDebug", "No se encontró por email, probando por identificación...")
                    val (userById, msgById) = SupabaseManager.searchUserByIdentification(email)
                    user = userById
                    message = msgById
                }

                Log.d("LoginDebug", "Resultado búsqueda - user: ${user != null}, message: $message")

                if (user != null) {
                    // Obtener la contraseña encriptada
                    val passwordHashFromDB = user.optString("contrasena")

                    // Buscar estado en diferentes campos posibles
                    val estado = when {
                        user.has("estado") -> user.optBoolean("estado", true)
                        user.has("active") -> user.optBoolean("active", true)
                        user.has("p_estado") -> user.optBoolean("p_estado", true)
                        user.has("activo") -> user.optBoolean("activo", true)
                        else -> true
                    }

                    Log.d("LoginDebug", "Hash contraseña DB: '$passwordHashFromDB', Estado: $estado")

                    if (!estado) {
                        Toast.makeText(this@LoginActivity, "Cuenta desactivada", Toast.LENGTH_LONG).show()
                        return@launch
                    }

                    // 🔥 VERIFICAR CONTRASEÑA CON BCRYPT
                    val isPasswordCorrect = verifyPassword(password, passwordHashFromDB)

                    if (isPasswordCorrect) {
                        Toast.makeText(this@LoginActivity, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show()

                        // Obtener nombre de diferentes campos posibles
                        val nombre = when {
                            user.has("nombre") -> user.optString("nombre")
                            user.has("nombres_y_apellidos") -> user.optString("nombres_y_apellidos")
                            user.has("p_nombres_y_apellidos") -> user.optString("p_nombres_y_apellidos")
                            user.has("nombres") -> user.optString("nombres")
                            user.has("nombres_apellidos") -> user.optString("nombres_apellidos")
                            else -> "Usuario"
                        }

                        val correo = when {
                            user.has("correo") -> user.optString("correo")
                            user.has("correo_electronico") -> user.optString("correo_electronico")
                            user.has("p_correo_electronico") -> user.optString("p_correo_electronico")
                            user.has("email") -> user.optString("email")
                            else -> email
                        }

                        val intent = Intent(this@LoginActivity, ProfileActivity::class.java)
                        intent.putExtra("nombre", nombre)
                        intent.putExtra("correo", correo)
                        startActivity(intent)
                        finish()
                    } else {
                        Log.d("LoginDebug", "Contraseña incorrecta (bcrypt verification failed)")
                        Toast.makeText(this@LoginActivity, "Contraseña incorrecta", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.d("LoginDebug", "Usuario no encontrado. Mensaje: $message")
                    Toast.makeText(this@LoginActivity, "Usuario no encontrado", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                Log.d("LoginDebug", "Error en login: ${e.message}")
                e.printStackTrace()
                Toast.makeText(this@LoginActivity, "Error al iniciar sesión: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // 🔥 FUNCIÓN PARA VERIFICAR CONTRASEÑA BCRYPT
    private fun verifyPassword(password: String, hash: String): Boolean {
        return try {
            val result = BCrypt.verifyer().verify(password.toCharArray(), hash)
            Log.d("LoginDebug", "BCrypt verification result: ${result.verified}")
            result.verified
        } catch (e: Exception) {
            Log.d("LoginDebug", "Error en BCrypt verification: ${e.message}")
            false
        }
    }
}