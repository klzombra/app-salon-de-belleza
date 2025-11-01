package com.example.myapplicationarturocashfaster

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import org.json.JSONObject
import java.security.MessageDigest   // 🔐 Para encriptación SHA-256

class UserManagementActivity : AppCompatActivity() {

    // Views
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
    private lateinit var btnGoogle: Button

    // Estados
    private var currentMode: String = "view"
    private var currentUser: JSONObject? = null
    private var currentUserId: String? = null

    // Corrutina
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_management)

        initViews()
        setupListeners()
        testConnection()
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }

    /** --- INICIALIZAR --- **/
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
        btnGoogle = findViewById(R.id.btnGoogle)
    }

    private fun setupListeners() {
        btnCreate.setOnClickListener { switchMode("create") }
        btnEdit.setOnClickListener { switchMode("edit") }
        btnDelete.setOnClickListener { confirmDelete() }
        btnCancel.setOnClickListener { switchMode("view", true) }
        btnSave.setOnClickListener { saveUser() }
        btnSearch.setOnClickListener { searchUserByIdentification() }
        btnGoogle.setOnClickListener { abrirGoogle() }
    }

    /** --- ENCRIPTACIÓN --- **/
    private fun hashPassword(password: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(password.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    /** --- CONEXIÓN --- **/
    private fun testConnection() {
        scope.launch {
            val result = SupabaseManager.testConnection()
            val isConnected = result.first
            val message = result.second

            withContext(Dispatchers.Main) {
                if (isConnected) {
                    showSuccess("✅ $message")
                } else {
                    showErrorDetails("❌ $message")
                }
            }
        }
    }



    /** --- BÚSQUEDA --- **/
    private fun searchUserByIdentification() {
        val identification = searchIdentificationEditText.text.toString().trim()
        if (identification.isEmpty()) {
            showError("Por favor, ingresa una identificación")
            return
        }

        scope.launch {
            val (user, message) = SupabaseManager.searchUserByIdentification(identification)
            withContext(Dispatchers.Main) {
                if (user != null) {
                    currentUser = user
                    currentUserId = user.optString("id_usuarios")
                    populateForm(user)
                    showSuccess("✅ $message")
                } else {
                    showErrorDetails("❌ $message")
                    clearForm()
                }
            }
        }
    }

    /** --- MODO --- **/
    private fun switchMode(mode: String, cancel: Boolean = false) {
        currentMode = mode
        when (mode) {
            "create" -> {
                clearForm()
                showSuccess("Modo creación activado")
            }
            "edit" -> {
                if (currentUser == null) {
                    showError("Selecciona un usuario antes de editar")
                    return
                }
                populateForm(currentUser!!)
                showSuccess("Modo edición activado")
            }
            "view" -> {
                if (cancel) showSuccess("Acción cancelada")
                clearForm()
            }
        }
        clearErrorDetails()
    }

    /** --- GUARDAR / ELIMINAR --- **/
    private fun saveUser() {
        val nombres = usernameEditText.text.toString().trim()
        val identificacion = identificationEditText.text.toString().trim()
        val correo = emailEditText.text.toString().trim()
        val contrasena = passwordEditText.text.toString()

        val roles = listOf(
            normalUserRadio.isChecked,
            adminUserRadio.isChecked,
            superadminUserRadio.isChecked
        )

        // Validaciones
        if (nombres.isEmpty() || identificacion.isEmpty()) {
            showError("Completa los campos obligatorios")
            return
        }
        if (correo.isNotEmpty() && !isValidEmail(correo)) {
            showError("Correo inválido")
            return
        }
        if (roles.count { it } != 1) {
            showError("Debes seleccionar exactamente un rol")
            return
        }

        scope.launch {
            val result: Pair<Boolean, String> = when (currentMode) {
                "create" -> {
                    val userData = mapOf(
                        "nombres_y_apellidos" to nombres,
                        "identificacion" to identificacion,
                        "correo_electronico" to correo,
                        "contrasena" to hashPassword(contrasena), // 🔐 encriptada
                        "estado" to true,
                        "rol_usuario_normal" to roles[0],
                        "rol_usuario_administrador" to roles[1],
                        "rol_usuario_superadministrador" to roles[2]
                    )
                    SupabaseManager.createUser(userData)
                }
                "edit" -> {
                    if (currentUserId == null) return@launch
                    val userData = mutableMapOf(
                        "nombres_y_apellidos" to nombres,
                        "identificacion" to identificacion,
                        "correo_electronico" to correo,
                        "rol_usuario_normal" to roles[0],
                        "rol_usuario_administrador" to roles[1],
                        "rol_usuario_superadministrador" to roles[2]
                    )
                    if (contrasena.isNotBlank()) {
                        userData["contrasena"] = hashPassword(contrasena) // 🔐 solo si cambia
                    }
                    SupabaseManager.updateUserById(currentUserId!!, userData)
                }
                else -> Pair(false, "Modo no válido")
            }

            withContext(Dispatchers.Main) {
                if (result.first) {
                    showSuccess("✅ ${result.second}")
                    switchMode("view")
                } else {
                    showErrorDetails("❌ ${result.second}")
                }
            }
        }
    }

    private fun confirmDelete() {
        if (currentUserId == null) {
            showError("Selecciona un usuario antes de eliminar")
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Eliminar usuario")
            .setMessage("¿Seguro de eliminar este usuario?")
            .setPositiveButton("Sí") { _, _ -> deleteUser(currentUserId!!) }
            .setNegativeButton("No", null)
            .show()
    }

    private fun deleteUser(userId: String) {
        scope.launch {
            val result = SupabaseManager.deactivateUserById(userId)
            withContext(Dispatchers.Main) {
                if (result.first) {
                    showSuccess("✅ ${result.second}")
                    switchMode("view")
                    currentUser = null
                    currentUserId = null
                } else {
                    showErrorDetails("❌ ${result.second}")
                }
            }
        }
    }

    /** --- FORMULARIO --- **/
    private fun clearForm() {
        listOf(
            userIdEditText, identificationEditText, usernameEditText,
            emailEditText, passwordEditText, searchIdentificationEditText
        ).forEach { it.setText("") }

        normalUserRadio.isChecked = false
        adminUserRadio.isChecked = false
        superadminUserRadio.isChecked = false
    }

    private fun populateForm(user: JSONObject) {
        userIdEditText.setText(user.optString("id_usuarios"))
        identificationEditText.setText(user.optString("identificacion"))
        usernameEditText.setText(user.optString("nombres_y_apellidos"))
        emailEditText.setText(user.optString("correo_electronico"))
        passwordEditText.setText("") // 🚫 Nunca mostrar contraseña

        normalUserRadio.isChecked = user.optBoolean("rol_usuario_normal")
        adminUserRadio.isChecked = user.optBoolean("rol_usuario_administrador")
        superadminUserRadio.isChecked = user.optBoolean("rol_usuario_superadministrador")
    }

    /** --- UTILIDADES --- **/
    private fun isValidEmail(email: String): Boolean =
        email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"))

    private fun showSuccess(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun showError(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun showErrorDetails(error: String) {
        errorTextView.text = error
        errorTextView.visibility = TextView.VISIBLE
    }

    private fun clearErrorDetails() {
        errorTextView.text = ""
        errorTextView.visibility = TextView.GONE
    }

    /** --- ABRIR GOOGLE --- **/
    private fun abrirGoogle() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
        startActivity(intent)
    }
}
