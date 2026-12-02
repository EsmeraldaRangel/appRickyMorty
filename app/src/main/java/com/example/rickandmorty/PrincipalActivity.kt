package com.example.rickandmorty

import android.content.Intent
import android.database.sqlite.SQLiteConstraintException
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.room3.Room
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.rickandmorty.data.CharacterEntity
import com.example.rickandmorty.data.Database
import com.example.rickandmorty.data.InicioRepository
import com.example.rickandmorty.data.RetrofitClient
import kotlinx.coroutines.launch
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat

class PrincipalActivity : AppCompatActivity() {

    lateinit var Favs: Button
    lateinit var cerrarS: Button
    lateinit var buscar: EditText
    lateinit var btn_Buscar: Button
    lateinit var cargar: ProgressBar
    lateinit var error: TextView
    lateinit var contPersonajes: RecyclerView
    lateinit var btn_cargar: Button
    lateinit var adapter: cardAdapter
    lateinit var filtEstado: Spinner
    lateinit var filtEspecie: Spinner
    lateinit var swipeRefresh: SwipeRefreshLayout

    //---------------------------------------------------------------------------------------------------------------------

    private var stateActual: String? = null
    private var especieActual: String? = null
    private val listPersonajes = mutableListOf<CharacterEntity>()
    private var pagActual = 1
    private var totalPags = 1
    private var busqActual: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_principal)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        swipeRefresh = findViewById(R.id.swipe_refresh)
        swipeRefresh.setOnRefreshListener {
            cargarPersonajes(reiniciar = true)
        }

        Favs = findViewById(R.id.btn_fav)
        cerrarS = findViewById(R.id.btn_cerrarSesion)
        buscar = findViewById(R.id.barra_buscar)
        btn_Buscar = findViewById(R.id.btn_buscar)
        cargar = findViewById(R.id.carga)
        error = findViewById(R.id.errorB)
        contPersonajes = findViewById(R.id.cont_personajes)
        btn_cargar = findViewById(R.id.btn_cargarPers)
        filtEstado = findViewById(R.id.filt_estado)
        filtEspecie = findViewById(R.id.filt_especie)

        val opcionesEstado = listOf("Todos", "Vivo", "Muerto", "Desconocido")
        val opcionesEspecie = listOf("Todas", "Humano", "Alien", "Robot", "Humanoide")

        filtEstado.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opcionesEstado)
        filtEspecie.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opcionesEspecie)

        val listenerFiltro = object : AdapterView.OnItemSelectedListener {
            var primeraCarga = 0
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (primeraCarga < 2) {
                    primeraCarga++
                    return
                }
                stateActual = when (filtEstado.selectedItem.toString()) {
                    "Vivo" -> "alive"
                    "Muerto" -> "dead"
                    "Desconocido" -> "unknown"
                    else -> null
                }
                especieActual = when (filtEspecie.selectedItem.toString()) {
                    "Humano" -> "human"
                    "Alien" -> "alien"
                    "Robot" -> "robot"
                    "Humanoide" -> "humanoid"
                    else -> null
                }
                cargarPersonajes(reiniciar = true)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        filtEstado.onItemSelectedListener = listenerFiltro
        filtEspecie.onItemSelectedListener = listenerFiltro

        val db = Room.databaseBuilder(applicationContext, Database::class.java, "app_DB").build()
        val dao = db.DAO()
        val repo = InicioRepository(dao, this)
        val idUsuarioActual = repo.obtenerUsuarioActivo()

        adapter = cardAdapter(
            personajes = listPersonajes,
            onFavoritoClick = { personaje ->
                if (idUsuarioActual != -1) {
                    lifecycleScope.launch {
                        try {
                            dao.marcarFavorito(idUsuarioActual, personaje)
                            Toast.makeText(this@PrincipalActivity, "${personaje.nombre} agregado a favoritos", Toast.LENGTH_SHORT).show()
                        } catch (e: SQLiteConstraintException) {
                            Toast.makeText(this@PrincipalActivity, "${personaje.nombre} ya estaba en tus favoritos", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(this@PrincipalActivity, "No se encontró la sesión del usuario", Toast.LENGTH_SHORT).show()
                }
            },
            onCardClick = { personaje ->
                val intent = Intent(this, DetalleActivity::class.java)
                intent.putExtra("idPersonaje", personaje.idPersonaje)
                intent.putExtra("nombre", personaje.nombre)
                intent.putExtra("estado", personaje.estado)
                intent.putExtra("especie", personaje.especie)
                intent.putExtra("genero", personaje.genero)
                intent.putExtra("tipo", personaje.tipo)
                intent.putExtra("origen", personaje.origen)
                intent.putExtra("ubicacion", personaje.ubicacion)
                intent.putExtra("imagen", personaje.imagen)
                intent.putExtra("episodios", personaje.episodios)
                startActivity(intent)
            }
        )
        contPersonajes.adapter = adapter

        cargarPersonajes(reiniciar = true)

        btn_Buscar.setOnClickListener {
            val texto = buscar.text.toString().trim()
            busqActual = if (texto.isEmpty()) null else texto
            cargarPersonajes(reiniciar = true)
        }

        btn_cargar.setOnClickListener {
            if (pagActual < totalPags) {
                pagActual++
                cargarPersonajes(reiniciar = false)
            }
        }

        Favs.setOnClickListener {
                accesoHuella()

        }

        cerrarS.setOnClickListener {
            repo.cerrarSesion()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun cargarPersonajes(reiniciar: Boolean) {
        if (reiniciar) {
            pagActual = 1
            listPersonajes.clear()
            adapter.actualizarLista(listPersonajes)
        }

        cargar.visibility = View.VISIBLE
        error.visibility = View.GONE
        btn_cargar.isEnabled = false

        lifecycleScope.launch {
            try {
                val respuesta = RetrofitClient.api.getPersonajes(pagActual, busqActual, stateActual, especieActual)
                totalPags = respuesta.info.pages

                val nuevos = respuesta.results.map { it.toEntity() }
                listPersonajes.addAll(nuevos)
                adapter.actualizarLista(listPersonajes)

                btn_cargar.visibility = if (pagActual < totalPags) View.VISIBLE else View.GONE
            } catch (e: Exception) {
                if (listPersonajes.isEmpty()) {
                    error.text = "No se encontraron resultados"
                    error.visibility = View.VISIBLE
                } else {
                    Toast.makeText(this@PrincipalActivity, "Error al cargar más personajes", Toast.LENGTH_SHORT).show()
                }
                btn_cargar.visibility = View.GONE
            } finally {
                cargar.visibility = View.GONE
                swipeRefresh.isRefreshing = false
                btn_cargar.isEnabled = true
            }
        }
    }

    private fun accesoHuella() {
        val biometricManager = BiometricManager.from(this)
        val puedeUsarHuella = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )

        if (puedeUsarHuella != BiometricManager.BIOMETRIC_SUCCESS) {
            startActivity(Intent(this, FavoritosActivity::class.java))
            return
        }

        val ejecutor = ContextCompat.getMainExecutor(this)
        val biometricPrompt = BiometricPrompt(this, ejecutor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                startActivity(Intent(this@PrincipalActivity, FavoritosActivity::class.java))
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                Toast.makeText(this@PrincipalActivity, "Autenticación cancelada: $errString", Toast.LENGTH_SHORT).show()
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                Toast.makeText(this@PrincipalActivity, "Huella no reconocida, intenta de nuevo", Toast.LENGTH_SHORT).show()
            }
        })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Acceso a Favoritos")
            .setSubtitle("Confirma tu identidad para ver tus personajes guardados")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}