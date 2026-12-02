package com.example.rickandmorty

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.room3.Room
import com.example.rickandmorty.data.Database
import com.example.rickandmorty.data.InicioRepository

class RegistroActivity : AppCompatActivity() {

    lateinit var correo: EditText
    lateinit var contrasena : EditText
    lateinit var nombre : EditText
    lateinit var btn_registrar : Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val db = Room.databaseBuilder(applicationContext, Database::class.java, "app_DB").build()
        val repo = InicioRepository(db.DAO(), applicationContext)
        val viewModel = ViewModelProvider(this, InicioViewModelFactory(repo))[inicioViewModel::class.java]

        nombre = findViewById(R.id.nombre)
        correo = findViewById(R.id.correo)
        contrasena = findViewById(R.id.contraseña)
        btn_registrar = findViewById(R.id.registrar)

        btn_registrar.setOnClickListener {

            val nom = nombre.text.toString()
            val corr = correo.text.toString()
            val cont = contrasena.text.toString()
            viewModel.registrar(nom,corr,cont)
        }

        viewModel.exito.observe(this){
            Toast.makeText(this, "Cuenta creada", Toast.LENGTH_SHORT).show()
            finish()

        }

        viewModel.error.observe(this){
            mensaje -> Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
        }
    }


}