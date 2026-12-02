package com.example.rickandmorty.data
import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.IdentityHashMap

@Dao
interface DAO {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun registrarUsuario(usuario: UserEntity): Long

    @Query("SELECT * FROM usuario WHERE correo = :correo LIMIT 1")
    suspend fun buscarUsuario(correo: String): UserEntity?


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insetarPersonaje(personaje: CharacterEntity)


    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertarFavorito(crossRef: UserCharCrossRef)

    @Delete
    suspend fun eliminarFavorito(crossRef: UserCharCrossRef)

    @Transaction
    suspend fun marcarFavorito(idUsuario: Int, personaje: CharacterEntity){
        insetarPersonaje(personaje)
        insertarFavorito(
            UserCharCrossRef(
                idUsuario = idUsuario,
                idPersonaje = personaje.idPersonaje
            )
        )
    }
    @Transaction
    @Query("SELECT * FROM usuario WHERE id_usuario = :idUsuario")
    fun obtenerUsuario_Favoritos(idUsuario: Int): Flow<Favoritos?>

    @Query("SELECT EXISTS(SELECT 1 FROM usuario_personaje WHERE id_usuario = :idUsuario AND id_personaje = :idPersonaje)")
    fun esPersonajeFavorito(idUsuario: Int, idPersonaje: Int): Flow<Boolean>

}