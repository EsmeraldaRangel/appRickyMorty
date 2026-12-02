package com.example.rickandmorty.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class Api(
    val info: PagInf,
    val results: List<PersonajeApi>
)

data class PagInf(
    val pages: Int,
    val next: String?
)

data class LugarApi(
    val name: String
)

data class PersonajeApi(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val origin: LugarApi,
    val location: LugarApi,
    val image: String,
    val episode: List<String>
) {
    fun toEntity(): CharacterEntity {
        return CharacterEntity(
            idPersonaje = id,
            nombre = name,
            estado = status,
            especie = species,
            tipo = type,
            genero = gender,
            origen = origin.name,
            ubicacion = location.name,
            imagen = image,
            episodios = episode.joinToString(",")
        )
    }
}

interface RickAndMortyService {
    @GET("character")
    suspend fun getPersonajes(
        @Query("page") page: Int = 1,
        @Query("name") name: String? = null,
        @Query("status") status: String? = null,
    @Query("species") species: String? = null
    ): Api
}

object RetrofitClient {
    private const val URL = "https://rickandmortyapi.com/api/"

    val api: RickAndMortyService by lazy {
        Retrofit.Builder()
            .baseUrl(URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RickAndMortyService::class.java)
    }
}