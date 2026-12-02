package com.example.rickandmorty.data
import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.ColumnInfo
import androidx.room3.PrimaryKey

@Entity(
    tableName = "usuario",
    indices = [Index(value = ["correo"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_usuario")
    val idUsuario: Int = 0,

    @ColumnInfo(name = "nombre")
    val nombre: String,

    @ColumnInfo(name = "correo")
    val correo: String,

    @ColumnInfo(name = "contraseña")
    val contraseña: String,
)
