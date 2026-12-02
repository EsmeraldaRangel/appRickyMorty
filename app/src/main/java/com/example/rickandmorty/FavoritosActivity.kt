package com.example.rickandmorty

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.room3.Room
import com.example.rickandmorty.data.Database
import com.example.rickandmorty.data.InicioRepository
import com.example.rickandmorty.data.UserCharCrossRef
import kotlinx.coroutines.launch

class FavoritosActivity : AppCompatActivity() {

    lateinit var btnVolver: Button
    lateinit var sinFavoritos: TextView
    lateinit var contFavoritos: RecyclerView
    lateinit var adapter: cardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_favoritos)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        btnVolver = findViewById(R.id.btn_volver)
        sinFavoritos = findViewById(R.id.sinFavoritos)
        contFavoritos = findViewById(R.id.cont_favoritos)

        val db = Room.databaseBuilder(applicationContext, Database::class.java, "app_DB").build()
        val dao = db.DAO()
        val repo = InicioRepository(dao, this)
        val idUsuarioActual = repo.obtenerUsuarioActivo()

        adapter = cardAdapter(
            personajes = emptyList(),
            onFavoritoClick = { personaje ->
                lifecycleScope.launch {
                    val relacion = UserCharCrossRef(
                        idUsuario = idUsuarioActual,
                        idPersonaje = personaje.idPersonaje
                    )
                    dao.eliminarFavorito(relacion)
                    Toast.makeText(this@FavoritosActivity, "${personaje.nombre} eliminado de favoritos", Toast.LENGTH_SHORT).show()
                }
            },
            onCardClick = { personaje ->
                val intent = Intent(this, DetalleActivity::class.java)
                intent.putExtra("idPersonaje", personaje.idPersonaje)
                intent.putExtra("nombre", personaje.nombre)
                intent.putExtra("estado", personaje.estado)
                intent.putExtra("especie", personaje.especie)
                intent.putExtra("genero", personaje.genero)
                intent.putExtra("origen", personaje.origen)
                intent.putExtra("ubicacion", personaje.ubicacion)
                intent.putExtra("imagen", personaje.imagen)
                intent.putExtra("episodios", personaje.episodios)
                startActivity(intent)
            }
        )
        contFavoritos.adapter = adapter

        if (idUsuarioActual != -1) {
            lifecycleScope.launch {
                dao.obtenerUsuario_Favoritos(idUsuarioActual).collect { datosFavoritos ->
                    val lista = datosFavoritos?.personajesFavoritos ?: emptyList()
                    adapter.actualizarLista(lista)
                    sinFavoritos.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }
}