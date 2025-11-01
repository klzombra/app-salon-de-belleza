package com.example.myapplicationarturocashfaster

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        val btnBackToHome = findViewById<Button>(R.id.btnBackToHome)

        val nombre = intent.getStringExtra("nombre") ?: "Usuario"
        val correo = intent.getStringExtra("correo") ?: "Correo no disponible"

        tvWelcome.text = "Bienvenido, $nombre 👋"
        tvEmail.text = correo

        // Botón para volver al home
        btnBackToHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("fromLogin", true)
            startActivity(intent)
            finish()
        }
    }
}