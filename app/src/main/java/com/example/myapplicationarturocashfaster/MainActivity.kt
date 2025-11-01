package com.example.myapplicationarturocashfaster

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
    }

    // Métodos para los botones del header
    fun onLoginClick(view: View) {
        startActivity(Intent(this, LoginActivity::class.java))
    }

    fun onRegisterClick(view: View) {
        startActivity(Intent(this, RegisterActivity::class.java))
    }

    // Métodos para las acciones principales
    fun onBookAppointment(view: View) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:+573001234567")
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No se puede realizar la llamada", Toast.LENGTH_SHORT).show()
        }
    }

    fun onViewLocation(view: View) {
        val uri = Uri.parse("geo:0,0?q=Salón+de+Belleza+Belleza+Express")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No se puede abrir el mapa", Toast.LENGTH_SHORT).show()
        }
    }

    // Método para cuando se hace click en un servicio
    fun onServiceClick(view: View) {
        Toast.makeText(this, "Próximamente podrás agendar este servicio", Toast.LENGTH_SHORT).show()
    }
}