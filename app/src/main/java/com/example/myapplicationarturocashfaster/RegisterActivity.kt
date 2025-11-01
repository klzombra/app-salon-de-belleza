package com.example.myapplicationarturocashfaster

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class RegisterActivity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etCorreo: EditText
    private lateinit var etIdentificacion: EditText
    private lateinit var etContrasena: EditText
    private lateinit var spRol: Spinner
    private lateinit var btnRegistrar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        etNombre = findViewById(R.id.etNombres)
        etCorreo = findViewById(R.id.etCorreo)
        etIdentificacion = findViewById(R.id.etIdentificacion)
        etContrasena = findViewById(R.id.etContrasena)
        spRol = findViewById(R.id.spRol)
        btnRegistrar = findViewById(R.id.btnRegistrar)

        val roles = listOf("Usuario normal", "Administrador", "Superadministrador")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spRol.adapter = adapter

        btnRegistrar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val id = etIdentificacion.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()
            val rolSeleccionado = spRol.selectedItem.toString()

            if (nombre.isEmpty() || correo.isEmpty() || id.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Definir roles booleanos según selección
            val rolNormal = rolSeleccionado == "Usuario normal"
            val rolAdmin = rolSeleccionado == "Administrador"
            val rolSuperadmin = rolSeleccionado == "Superadministrador"

            // Preparar body para la función RPC (los nombres deben coincidir con tu función SQL)
            val userData = mapOf(
                "p_nombres_y_apellidos" to nombre,
                "p_identificacion" to id,
                "p_contrasena" to contrasena, // la función SQL hará crypt()
                "p_correo_electronico" to correo,
                "p_rol_normal" to rolNormal,
                "p_rol_admin" to rolAdmin,
                "p_rol_superadmin" to rolSuperadmin
            )

            // Ejecutar en IO
            CoroutineScope(Dispatchers.IO).launch {
                // doble-check: no existe ya la identificación
                val (found, fmsg) = SupabaseManager.searchUserByIdentification(id)
                if (found != null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@RegisterActivity, "Ya existe un usuario con esa identificación", Toast.LENGTH_LONG).show()
                    }
                    return@launch
                }

                val (success, message) = SupabaseManager.createUser(userData)
                withContext(Dispatchers.Main) {
                    if (success) {
                        Toast.makeText(this@RegisterActivity, "Usuario registrado: $message", Toast.LENGTH_LONG).show()
                        etNombre.text.clear()
                        etCorreo.text.clear()
                        etIdentificacion.text.clear()
                        etContrasena.text.clear()
                        spRol.setSelection(0)
                    } else {
                        Toast.makeText(this@RegisterActivity, "Error al crear usuario: $message", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }
}
