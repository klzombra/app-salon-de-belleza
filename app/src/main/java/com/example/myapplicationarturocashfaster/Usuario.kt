package com.example.myapplicationarturocashfaster

data class Usuario(
    val id_usuario: Long,
    val identificacion: Long,
    val nombre_usuario: String,
    val email: String,   // 👈 esta es la columna extra
    val clave_encriptada: String,
    val usuario_normal: Int,
    val usuario_administrador: Int,
    val usuario_superadministrador: Int,
)

