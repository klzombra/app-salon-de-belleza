package com.example.myapplicationarturocashfaster

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class ServicesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_services)

        val btnCortes = findViewById<Button>(R.id.btnCortes)
        val btnManicure = findViewById<Button>(R.id.btnManicure)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        btnCortes.setOnClickListener {
            val intent = Intent(this, CortesActivity::class.java)
            startActivity(intent)
        }

        btnManicure.setOnClickListener {
            val intent = Intent(this, ManicureActivity::class.java)
            startActivity(intent)
        }

        btnVolver.setOnClickListener {
            finish() // Regresa al MainActivity
        }
    }
}