package com.example.myapplicationarturocashfaster

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

object SupabaseManager {
    private const val SUPABASE_URL = "https://ptquukigajsgnuvhefwe.supabase.co/"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InB0cXV1a2lnYWpzZ251dmhlZndlIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NDMyNjQzNTgsImV4cCI6MjA1ODg0MDM1OH0.r38AqnrfsPddbtxQTKR2brNZu3ZApraqc2_ujBJO_0s"

    private val client = OkHttpClient()
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    suspend fun testConnection(): Pair<Boolean, String> {
        return try {
            val request = Request.Builder()
                .url("$SUPABASE_URL/rest/v1/usuarios?select=count")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                Pair(true, "Conexión exitosa")
            } else {
                Pair(false, "Error ${response.code}: ${response.message}")
            }
        } catch (e: Exception) {
            Pair(false, "Error de conexión: ${e.message}")
        }
    }

    suspend fun searchUserByIdentification(identification: String): Pair<JSONObject?, String> {
        return try {
            val request = Request.Builder()
                .url("$SUPABASE_URL/rest/v1/usuarios?identificacion=eq.$identification&select=*")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val responseBody = response.body?.string()
                Log.d("SupabaseManager", "Respuesta búsqueda: $responseBody")

                if (!responseBody.isNullOrEmpty() && responseBody != "[]") {
                    try {
                        val jsonArray = JSONArray(responseBody)
                        if (jsonArray.length() > 0) {
                            Pair(jsonArray.getJSONObject(0), "Usuario encontrado")
                        } else {
                            Pair(null, "Usuario no encontrado (array vacío)")
                        }
                    } catch (e: Exception) {
                        Pair(null, "Error parseando JSON: ${e.message}")
                    }
                } else {
                    Pair(null, "Usuario no encontrado (respuesta vacía)")
                }
            } else {
                Pair(null, "Error ${response.code}: ${response.message}")
            }
        } catch (e: Exception) {
            Pair(null, "Error de red: ${e.message}")
        }
    }

    suspend fun createUser(userData: Map<String, Any>): Pair<Boolean, String> {
        return try {
            val jsonBody = JSONObject(userData).toString()
            val body = jsonBody.toRequestBody(JSON_MEDIA_TYPE)

            val request = Request.Builder()
                .url("$SUPABASE_URL/rest/v1/usuarios")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .post(body)
                .build()

            val response = client.newCall(request).execute()
            Log.d("SupabaseManager", "Create response: ${response.code} - ${response.message}")
            Log.d("SupabaseManager", "Request body: $jsonBody")

            if (response.isSuccessful) {
                Pair(true, "Usuario creado exitosamente")
            } else {
                val errorBody = response.body?.string() ?: "Sin detalles"
                Log.d("SupabaseManager", "Error response: $errorBody")
                Pair(false, "Error ${response.code}: $errorBody")
            }
        } catch (e: Exception) {
            Pair(false, "Error creando usuario: ${e.message}")
        }
    }

    suspend fun updateUser(userId: String, userData: Map<String, Any>): Pair<Boolean, String> {
        return try {
            val jsonBody = JSONObject(userData).toString()
            val body = jsonBody.toRequestBody(JSON_MEDIA_TYPE)

            val request = Request.Builder()
                .url("$SUPABASE_URL/rest/v1/usuarios?id_usuarios=eq.$userId")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .patch(body)
                .build()

            val response = client.newCall(request).execute()
            Log.d("SupabaseManager", "Update response: ${response.code} - ${response.message}")
            Log.d("SupabaseManager", "Request body: $jsonBody")

            if (response.isSuccessful) {
                Pair(true, "Usuario actualizado exitosamente")
            } else {
                val errorBody = response.body?.string() ?: "Sin detalles"
                Log.d("SupabaseManager", "Error response: $errorBody")
                Pair(false, "Error ${response.code}: $errorBody")
            }
        } catch (e: Exception) {
            Pair(false, "Error actualizando usuario: ${e.message}")
        }
    }

    suspend fun deactivateUser(userId: String): Pair<Boolean, String> {
        return try {
            val userData = mapOf("estado" to false)
            val jsonBody = JSONObject(userData).toString()
            val body = jsonBody.toRequestBody(JSON_MEDIA_TYPE)

            val request = Request.Builder()
                .url("$SUPABASE_URL/rest/v1/usuarios?id_usuarios=eq.$userId")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer $SUPABASE_KEY")
                .addHeader("Content-Type", "application/json")
                .addHeader("Prefer", "return=minimal")
                .patch(body)
                .build()

            val response = client.newCall(request).execute()
            Log.d("SupabaseManager", "Deactivate response: ${response.code} - ${response.message}")

            if (response.isSuccessful) {
                Pair(true, "Usuario desactivado exitosamente")
            } else {
                val errorBody = response.body?.string() ?: "Sin detalles"
                Log.d("SupabaseManager", "Error response: $errorBody")
                Pair(false, "Error ${response.code}: $errorBody")
            }
        } catch (e: Exception) {
            Pair(false, "Error desactivando usuario: ${e.message}")
        }
    }
}