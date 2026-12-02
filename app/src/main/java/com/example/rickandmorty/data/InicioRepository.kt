package com.example.rickandmorty.data
import android.content.Context

class InicioRepository (
    private val dao: DAO,
    context: Context){
    private val prefs = context.getSharedPreferences("sesion_prefs", Context.MODE_PRIVATE)

    suspend fun registar(nombre: String, correo: String, contraseña: String): Result<UserEntity> {
        return try {
            val existente = dao.buscarUsuario(correo.trim())
            if (existente != null){
                return Result.failure(Exception("Este correo ya esta registrado"))
            }
            val nuevoUsuario = UserEntity(
                nombre = nombre.trim(),
                correo = correo.trim(),
                contraseña = contraseña
            )

            val idGenerado = dao.registrarUsuario(nuevoUsuario).toInt()
            Result.success(nuevoUsuario.copy(idUsuario = idGenerado))
        } catch (e: Exception){
            Result.failure(e)
        }
    }

    suspend fun iniciarS(correo: String, contraseña: String): Result<UserEntity>{
        return try {
            val usuario = dao.buscarUsuario(correo.trim())
                ?: return Result.failure(Exception("usuario no encontardo"))
            if (usuario.contraseña != contraseña){
                return Result.failure(Exception("Contraseña incorrecta"))
            }
            guardarSesion(usuario.idUsuario)
            Result.success(usuario)
        } catch (e: Exception){
            Result.failure(e)
        }
    }

    fun guardarSesion(userId: Int){
        prefs.edit().putInt("USER_ID", userId).apply()
    }

    fun obtenerUsuarioActivo():Int {
        return prefs.getInt("USER_ID", -1)
    }
    fun cerrarSesion(){
        prefs.edit().remove("USER_ID").apply()
    }


}