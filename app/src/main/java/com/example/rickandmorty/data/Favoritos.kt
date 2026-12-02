package com.example.rickandmorty.data
    import androidx.room3.Embedded
    import androidx.room3.Junction
    import androidx.room3.Relation


data class Favoritos(
    @Embedded val usuario : UserEntity,
    @Relation(
        parentColumns = ["id_usuario"],
        entityColumns = ["id_personaje"],
        associateBy = Junction(UserCharCrossRef::class)
    )
    val personajesFavoritos: List<CharacterEntity>
)
