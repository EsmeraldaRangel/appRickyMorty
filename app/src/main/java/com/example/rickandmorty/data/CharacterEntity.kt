package com.example.rickandmorty.data
import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(
    tableName = "personaje"
)

data class CharacterEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_personaje")
    val idPersonaje: Int,

    @ColumnInfo(name = "nombre")
    val nombre: String,

    @ColumnInfo(name = "estado")
    val estado: String,

    @ColumnInfo(name = "especie")
    val especie: String,

    @ColumnInfo(name = "tipo")
    val tipo: String,

    @ColumnInfo(name = "genero")
    val genero: String,

    @ColumnInfo(name = "origen")
    val origen: String,

    @ColumnInfo(name = "ubicacion")
    val ubicacion: String,

    @ColumnInfo(name = "imagen")
    val imagen: String,

    @ColumnInfo(name = "episodios")
    val episodios: String,

)
