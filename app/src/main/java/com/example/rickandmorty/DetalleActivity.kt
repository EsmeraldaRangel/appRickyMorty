package com.example.rickandmorty

import android.database.sqlite.SQLiteConstraintException
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.room3.Room
import com.bumptech.glide.Glide
import com.example.rickandmorty.data.CharacterEntity
import com.example.rickandmorty.data.Database
import com.example.rickandmorty.data.InicioRepository
import kotlinx.coroutines.launch

class DetalleActivity : AppCompatActivity() {

    lateinit var btn_volver: Button
    lateinit var imgDetalle: ImageView
    lateinit var nombre: TextView
    lateinit var estado: TextView
    lateinit var especie: TextView
    lateinit var genero: TextView
    lateinit var origen: TextView
    lateinit var ubicacion: TextView
    lateinit var btn_FavDet: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btn_volver = findViewById(R.id.btn_volver)
        imgDetalle = findViewById(R.id.img_detalle)
        nombre = findViewById(R.id.nombre_detalle)
        estado = findViewById(R.id.estado_detalle)
        especie = findViewById(R.id.especie_detalle)
        genero = findViewById(R.id.genero_detalle)
        origen = findViewById(R.id.origen_detalle)
        ubicacion = findViewById(R.id.ubicacion_detalle)
        btn_FavDet = findViewById(R.id.btn_favdetalle)

        val idPersonaje = intent.getIntExtra("idPersonaje", 0)
        val nom = intent.getStringExtra("nombre") ?: "Desconocido"
        val est = intent.getStringExtra("estado") ?: "Desconocido"
        val esp = intent.getStringExtra("especie") ?: "Desconocida"
        val tip = intent.getStringExtra("tipo") ?: ""
        val gen = intent.getStringExtra("genero") ?: "Desconocido"
        val orig = intent.getStringExtra("origen") ?: "Desconocido"
        val ubic = intent.getStringExtra("ubicacion") ?: "Desconocida"
        val img = intent.getStringExtra("imagen") ?: ""
        val epis = intent.getStringExtra("episodios") ?: ""

        nombre.text = nom
        estado.text = "Estado: $est"
        especie.text = "Especie: $esp"
        genero.text = "Género: $gen"
        origen.text = "Origen: $orig"
        ubicacion.text = "Ubicación actual: $ubic"

        Glide.with(this)
            .load(img)
            .into(imgDetalle)

        val db = Room.databaseBuilder(applicationContext, Database::class.java, "app_DB").build()
        val dao = db.DAO()
        val repo = InicioRepository(dao, this)
        val idUsuarioActual = repo.obtenerUsuarioActivo()

        btn_FavDet.setOnClickListener {
            if (idUsuarioActual != -1 && idPersonaje != 0) {
                val personaje = CharacterEntity(
                    idPersonaje = idPersonaje,
                    nombre = nom,
                    estado = est,
                    especie = esp,
                    tipo = tip,
                    genero = gen,
                    origen = orig,
                    ubicacion = ubic,
                    imagen = img,
                    episodios = epis
                )
                lifecycleScope.launch {
                    try {
                        dao.marcarFavorito(idUsuarioActual, personaje)
                        Toast.makeText(this@DetalleActivity, "$nom agregado a favoritos", Toast.LENGTH_SHORT).show()
                    } catch (e: SQLiteConstraintException) {
                        Toast.makeText(this@DetalleActivity, "$nom ya estaba en tus favoritos", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        btn_volver.setOnClickListener {
            finish()
        }
    }
}