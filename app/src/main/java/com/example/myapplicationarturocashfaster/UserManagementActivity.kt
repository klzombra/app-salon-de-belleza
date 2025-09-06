package com.example.myapplicationarturocashfaster

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class UserManagementActivity : AppCompatActivity() {

    private lateinit var userIdEditText: EditText
    private lateinit var identificationEditText: EditText
    private lateinit var usernameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var searchIdentificationEditText: EditText
    private lateinit var btnSearch: Button
    private lateinit var errorTextView: TextView

    private lateinit var normalUserRadio: RadioButton
    private lateinit var adminUserRadio: RadioButton
    private lateinit var superadminUserRadio: RadioButton

    private lateinit var btnCreate: Button
    private lateinit var btnEdit: Button
    private lateinit var btnDelete: Button
    private lateinit var btnCancel: Button
    private lateinit var btnSave: Button

    private var currentMode: String = "view"
    private var currentUser: JSONObject? = null
    private var currentUserId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_management)

        initViews()
        setupListeners()
        testConnection()
    }

    private fun initViews() {
        userIdEditText = findViewById(R.id.editUserId)
        identificationEditText = findViewById(R.id.editIdentification)
        usernameEditText = findViewById(R.id.editUsername)
        emailEditText = findViewById(R.id.editEmail)
        passwordEditText = findViewById(R.id.editPassword)
        searchIdentificationEditText = findViewById(R.id.editSearchIdentification)
        btnSearch = findViewById(R.id.btnSearch)
        errorTextView = findViewById(R.id.errorTextView)

        normalUserRadio = findViewById(R.id.radioNormal)
        adminUserRadio = findViewById(R.id.radioAdmin)
        superadminUserRadio = findViewById(R.id.radioSuperadmin)

        btnCreate = findViewById(R.id.btnCreate)
        btnEdit = findViewById(R.id.btnEdit)
        btnDelete = findViewById(R.id.btnDelete)
        btnCancel = findViewById(R.id.btnCancel)
        btnSave = findViewById(R.id.btnSave)
    }

    private fun setupListeners() {
        btnCreate.setOnClickListener { setCreateMode() }
        btnEdit.setOnClickListener { setEditMode() }
        btnDelete.setOnClickListener { showDeleteConfirmation() }
        btnCancel.setOnClickListener { cancelAction() }
        btnSave.setOnClickListener { saveUser() }
        btnSearch.setOnClickListener { searchUserByIdentification() }
    }

    private fun testConnection() {
        CoroutineScope(Dispatchers.IO).launch {
            val (isConnected, message) = SupabaseManager.testConnection()
            withContext(Dispatchers.Main) {
                if (isConnected) {
                    showSuccess("✅ $message")
                } else {
                    showError("❌ $message")
                    showErrorDetails(message)
                }
            }
        }
    }

    private fun searchUserByIdentification() {
        val identification = searchIdentificationEditText.text.toString().trim()

        if (identification.isEmpty()) {
            showError("Por favor, ingresa una identificación para buscar")
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            val (user, message) = SupabaseManager.searchUserByIdentification(identification)
            withContext(Dispatchers.Main) {
                if (user != null) {
                    currentUser = user
                    currentUserId = user.optString("id_usuarios")
                    populateForm(user)
                    showSuccess("✅ $message")
                    clearErrorDetails()
                } else {
                    showError("❌ $message")
                    showErrorDetails(message)
                    clearForm()
                }
            }
        }
    }

    private fun setCreateMode() {
        currentMode = "create"
        clearForm()
        showSuccess("Modo creación de usuario activado")
        clearErrorDetails()
    }

    private fun setEditMode() {
        if (currentUser == null) {
            showError("Selecciona un usuario antes de editar")
            return
        }
        currentMode = "edit"
        populateForm(currentUser!!)
        showSuccess("Modo edición activado")
        clearErrorDetails()
    }

    private fun cancelAction() {
        currentMode = "view"
        clearForm()
        showSuccess("Acción cancelada")
        clearErrorDetails()
    }

    private fun showDeleteConfirmation() {
        if (currentUserId == null) {
            showError("Selecciona un usuario antes de eliminar")
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Eliminar usuario")
            .setMessage("¿Estás seguro de eliminar este usuario?")
            .setPositiveButton("Sí") { _, _ ->
                deleteUser(currentUserId!!)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun saveUser() {
        val nombresYApellidos = usernameEditText.text.toString()
        val identificacion = identificationEditText.text.toString()
        val correo = emailEditText.text.toString()
        val contrasena = passwordEditText.text.toString()

        // Manejar los roles según la estructura de la tabla
        val rolNormal = normalUserRadio.isChecked
        val rolAdmin = adminUserRadio.isChecked
        val rolSuperadmin = superadminUserRadio.isChecked

        if (nombresYApellidos.isBlank() || identificacion.isBlank() || contrasena.isBlank()) {
            showError("Por favor, completa todos los campos obligatorios")
            return
        }

        // Validar formato de email si se proporcionó
        if (correo.isNotBlank() && !isValidEmail(correo)) {
            showError("Por favor, ingresa un correo electrónico válido")
            return
        }

        // Validar que solo un rol esté seleccionado
        val rolesSeleccionados = listOf(rolNormal, rolAdmin, rolSuperadmin).count { it }
        if (rolesSeleccionados != 1) {
            showError("Debes seleccionar exactamente un rol")
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            var result: Pair<Boolean, String>

            if (currentMode == "create") {
                // Crear nuevo usuario con la estructura correcta
                val userData = mapOf(
                    "nombres_y_apellidos" to nombresYApellidos,
                    "identificacion" to identificacion,
                    "correo_electronico" to correo,
                    "contrasena" to contrasena,
                    "estado" to true,
                    "rol_usuario_normal" to rolNormal,
                    "rol_usuario_administrador" to rolAdmin,
                    "rol_usuario_superadministrador" to rolSuperadmin
                )

                result = SupabaseManager.createUser(userData)
            } else if (currentMode == "edit" && currentUserId != null) {
                // Actualizar usuario existente
                val userData = mutableMapOf(
                    "nombres_y_apellidos" to nombresYApellidos,
                    "identificacion" to identificacion,
                    "correo_electronico" to correo,
                    "rol_usuario_normal" to rolNormal,
                    "rol_usuario_administrador" to rolAdmin,
                    "rol_usuario_superadministrador" to rolSuperadmin
                )

                // Solo actualizar contraseña si se proporcionó una nueva
                if (contrasena.isNotBlank()) {
                    userData["contrasena"] = contrasena
                }

                result = SupabaseManager.updateUser(currentUserId!!, userData)
            } else {
                result = Pair(false, "Modo no válido")
            }

            withContext(Dispatchers.Main) {
                if (result.first) {
                    showSuccess("✅ ${result.second}")
                    clearForm()
                    currentMode = "view"
                    clearErrorDetails()
                } else {
                    showError("❌ ${result.second}")
                    showErrorDetails(result.second)
                }
            }
        }
    }

    private fun deleteUser(userId: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val result = SupabaseManager.deactivateUser(userId)
            withContext(Dispatchers.Main) {
                if (result.first) {
                    showSuccess("✅ ${result.second}")
                    clearForm()
                    currentUser = null
                    currentUserId = null
                    clearErrorDetails()
                } else {
                    showError("❌ ${result.second}")
                    showErrorDetails(result.second)
                }
            }
        }
    }

    private fun clearForm() {
        userIdEditText.setText("")
        identificationEditText.setText("")
        usernameEditText.setText("")
        emailEditText.setText("")
        passwordEditText.setText("")
        searchIdentificationEditText.setText("")
        normalUserRadio.isChecked = false
        adminUserRadio.isChecked = false
        superadminUserRadio.isChecked = false
    }

    private fun populateForm(user: JSONObject) {
        userIdEditText.setText(user.optString("id_usuarios"))
        identificationEditText.setText(user.optString("identificacion"))
        usernameEditText.setText(user.optString("nombres_y_apellidos"))
        emailEditText.setText(user.optString("correo_electronico"))
        passwordEditText.setText("") // Por seguridad, no mostramos la contraseña

        // Configurar los radios según los roles
        normalUserRadio.isChecked = user.optBoolean("rol_usuario_normal")
        adminUserRadio.isChecked = user.optBoolean("rol_usuario_administrador")
        superadminUserRadio.isChecked = user.optBoolean("rol_usuario_superadministrador")
    }

    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\$"
        return email.matches(emailRegex.toRegex())
    }

    private fun showSuccess(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showErrorDetails(error: String) {
        errorTextView.text = "Detalles del error:\n$error"
        errorTextView.visibility = TextView.VISIBLE
    }

    private fun clearErrorDetails() {
        errorTextView.text = ""
        errorTextView.visibility = TextView.GONE
    }
}