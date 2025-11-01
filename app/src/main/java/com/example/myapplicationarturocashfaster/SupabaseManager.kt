package com.example.myapplicationarturocashfaster

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object SupabaseManager {
    // 🔑 Cambia por tu URL y tu ANON KEY de Supabase
    private const val SUPABASE_URL = "https://ktblfajajszguadbfflt.supabase.co"
    private const val SUPABASE_KEY =
        "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imt0YmxmYWphanN6Z3VhZGJmZmx0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjA3Njk5ODksImV4cCI6MjA3NjM0NTk4OX0.VfEItuzhnOrMGOzKBzEns9RkexVyMp3hWGgkjD74UVU"

    private val client = OkHttpClient.Builder()
        .callTimeout(30, TimeUnit.SECONDS)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val JSON = "application/json; charset=utf-8".toMediaType()

    // 🔍 Buscar usuario por identificación
    suspend fun searchUserByIdentification(identificacion: String): Pair<JSONObject?, String> =
        withContext(Dispatchers.IO) {
            try {
                val url =
                    "$SUPABASE_URL/rest/v1/usuarios?identificacion=eq.$identificacion&select=*&limit=1"
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .addHeader("apikey", SUPABASE_KEY)
                    .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                    .build()

                client.newCall(request).execute().use { resp ->
                    val body = resp.body?.string()
                    if (resp.isSuccessful) {
                        if (!body.isNullOrEmpty() && body != "[]") {
                            val arr = JSONArray(body)
                            if (arr.length() > 0) {
                                return@withContext Pair(arr.getJSONObject(0), "Usuario encontrado")
                            }
                        }
                        return@withContext Pair(null, "Usuario no encontrado")
                    } else {
                        return@withContext Pair(null, "Error ${resp.code}: ${body ?: resp.message}")
                    }
                }
            } catch (e: Exception) {
                return@withContext Pair(null, "Error de red: ${e.message}")
            }
        }

    // 🧑 Crear usuario (RPC registrar_usuario)
    suspend fun createUser(userData: Map<String, Any>): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            try {
                val jsonBody = JSONObject(userData).toString()
                val body = jsonBody.toRequestBody(JSON)

                val request = Request.Builder()
                    .url("$SUPABASE_URL/rest/v1/rpc/registrar_usuario")
                    .post(body)
                    .addHeader("apikey", SUPABASE_KEY)
                    .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                    .addHeader("Content-Type", "application/json")
                    .build()

                client.newCall(request).execute().use { resp ->
                    val respBody = resp.body?.string()
                    if (resp.isSuccessful) {
                        return@withContext Pair(true, "Usuario creado exitosamente")
                    } else {
                        Log.d("SupabaseManager", "Create response: ${resp.code} - ${respBody}")
                        if (respBody?.contains("duplicate key") == true || respBody?.contains("unique") == true) {
                            return@withContext Pair(false, "Ya existe un usuario con esa identificación o correo")
                        }
                        if (resp.code == 429) {
                            return@withContext Pair(false, "Demasiadas solicitudes, intenta más tarde (429)")
                        }
                        return@withContext Pair(false, "Error ${resp.code}: ${respBody ?: resp.message}")
                    }
                }
            } catch (e: Exception) {
                return@withContext Pair(false, "Error creando usuario: ${e.message}")
            }
        }

    // ✏️ Actualizar usuario
    suspend fun updateUserById(idUsuario: String, userData: Map<String, Any>): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            try {
                val jsonBody = JSONObject(userData).toString()
                val body = jsonBody.toRequestBody(JSON)
                val url = "$SUPABASE_URL/rest/v1/usuarios?id_usuarios=eq.$idUsuario"

                val request = Request.Builder()
                    .url(url)
                    .patch(body)
                    .addHeader("apikey", SUPABASE_KEY)
                    .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "return=minimal")
                    .build()

                client.newCall(request).execute().use { resp ->
                    val respBody = resp.body?.string()
                    if (resp.isSuccessful) {
                        return@withContext Pair(true, "Usuario actualizado correctamente")
                    } else {
                        return@withContext Pair(false, "Error ${resp.code}: ${respBody ?: resp.message}")
                    }
                }
            } catch (e: Exception) {
                return@withContext Pair(false, "Error actualizando usuario: ${e.message}")
            }
        }

    // 🚫 Desactivar usuario
    suspend fun deactivateUserById(idUsuario: String): Pair<Boolean, String> =
        withContext(Dispatchers.IO) {
            try {
                val body = JSONObject(mapOf("estado" to false)).toString().toRequestBody(JSON)
                val url = "$SUPABASE_URL/rest/v1/usuarios?id_usuarios=eq.$idUsuario"
                val request = Request.Builder()
                    .url(url)
                    .patch(body)
                    .addHeader("apikey", SUPABASE_KEY)
                    .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Prefer", "return=minimal")
                    .build()

                client.newCall(request).execute().use { resp ->
                    val respBody = resp.body?.string()
                    if (resp.isSuccessful) {
                        return@withContext Pair(true, "Usuario desactivado correctamente")
                    } else {
                        return@withContext Pair(false, "Error ${resp.code}: ${respBody ?: resp.message}")
                    }
                }
            } catch (e: Exception) {
                return@withContext Pair(false, "Error desactivando usuario: ${e.message}")
            }
        }

    // 🧩 ✅ Test de conexión con Supabase
    suspend fun testConnection(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            val url = "$SUPABASE_URL/rest/v1/usuarios?select=id_usuarios&limit=1"
            val request = Request.Builder()
                .url(url)
                .get()
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                .build()

            client.newCall(request).execute().use { resp ->
                val body = resp.body?.string()
                Log.d("SupabaseManager", "TestConnection -> Code: ${resp.code}, Body: $body")

                if (resp.isSuccessful) {
                    Pair(true, "Conexión exitosa con Supabase ✅")
                } else {
                    Pair(false, "Error ${resp.code}: ${body ?: resp.message}")
                }
            }
        } catch (e: Exception) {
            Pair(false, "Error de conexión: ${e.message}")
        }
    }

    // 🧩 Buscar usuario por correo electrónico (para login)
    suspend fun searchUserByEmail(correo: String): Pair<JSONObject?, String> =
        withContext(Dispatchers.IO) {
            try {
                // 🔥 PROBAR DIFERENTES CAMPOS DE CORREO
                val camposCorreo = listOf(
                    "correo_electronico",
                    "correo",
                    "email",
                    "p_correo_electronico"
                )

                for (campo in camposCorreo) {
                    try {
                        val url = "$SUPABASE_URL/rest/v1/usuarios?$campo=eq.$correo&select=*&limit=1"
                        val request = Request.Builder()
                            .url(url)
                            .get()
                            .addHeader("apikey", SUPABASE_KEY)
                            .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                            .build()

                        client.newCall(request).execute().use { resp ->
                            val body = resp.body?.string()
                            Log.d("SupabaseManager", "Búsqueda por $campo: ${resp.code} - $body")

                            if (resp.isSuccessful && !body.isNullOrEmpty() && body != "[]") {
                                val arr = JSONArray(body)
                                if (arr.length() > 0) {
                                    Log.d("SupabaseManager", "✅ Usuario encontrado por campo: $campo")
                                    return@withContext Pair(arr.getJSONObject(0), "Usuario encontrado por $campo")
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.d("SupabaseManager", "Error buscando por $campo: ${e.message}")
                    }
                }

                Pair(null, "Usuario no encontrado en ningún campo de correo")

            } catch (e: Exception) {
                Log.d("SupabaseManager", "Error general en searchUserByEmail: ${e.message}")
                Pair(null, "Error de red: ${e.message}")
            }
        }

    // 🧩 DEBUG: Verificar estructura de la tabla usuarios
    suspend fun debugTableStructure(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            val url = "$SUPABASE_URL/rest/v1/usuarios?select=*&limit=1"
            val request = Request.Builder()
                .url(url)
                .get()
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                .build()

            client.newCall(request).execute().use { resp ->
                val body = resp.body?.string()
                if (resp.isSuccessful && !body.isNullOrEmpty() && body != "[]") {
                    val arr = JSONArray(body)
                    if (arr.length() > 0) {
                        val user = arr.getJSONObject(0)
                        val keys = user.keys()
                        val campos = StringBuilder("Campos en la tabla usuarios:\n")
                        while (keys.hasNext()) {
                            val key = keys.next()
                            val value = user.get(key)
                            campos.append("$key: $value\n")
                        }
                        Log.d("SupabaseManager", "Estructura tabla: ${campos.toString()}")
                        return@withContext Pair(true, campos.toString())
                    }
                }
                return@withContext Pair(false, "No se pudo obtener la estructura de la tabla")
            }
        } catch (e: Exception) {
            return@withContext Pair(false, "Error: ${e.message}")
        }
    }
}