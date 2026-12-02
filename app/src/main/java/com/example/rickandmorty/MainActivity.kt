package com.example.rickandmorty

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.room3.Room
import com.example.rickandmorty.R
import com.example.rickandmorty.data.Database
import com.example.rickandmorty.data.InicioRepository



class MainActivity : AppCompatActivity() {

    lateinit var correo: EditText
    lateinit var contrasena : EditText
    lateinit var botonIniciar : Button

    lateinit var irRegistro : TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val db = Room.databaseBuilder(applicationContext, Database::class.java, "app_DB").build()
        val repo = InicioRepository(db.DAO(), applicationContext)
        val viewModel = ViewModelProvider(this, InicioViewModelFactory(repo))[inicioViewModel::class.java]

        if(viewModel.sesionActiva()){
            startActivity(Intent(this, PrincipalActivity::class.java))
            finish()
            return
        }


        correo = findViewById(R.id.correo)
        contrasena = findViewById(R.id.contraseña)
        botonIniciar = findViewById(R.id.boton_inicio)
        irRegistro = findViewById(R.id.registrar)

        botonIniciar.setOnClickListener {

            val ucorreo = correo.text.toString()
            val ucontraseña = contrasena.text.toString()
            viewModel.iniciar(ucorreo, ucontraseña)
        }

        irRegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        viewModel.exito.observe(this){
            startActivity(Intent(this, PrincipalActivity::class.java))
            finishAffinity()
        }

        viewModel.error.observe(this){
            mensaje -> Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
        }
    }
}