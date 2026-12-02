package com.example.rickandmorty
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rickandmorty.data.InicioRepository
import kotlinx.coroutines.launch

class inicioViewModel(private val repo: InicioRepository) : ViewModel(){
    val exito = MutableLiveData<Boolean>()
    val error = MutableLiveData<String>()

    fun sesionActiva(): Boolean {
        return repo.obtenerUsuarioActivo() != -1
    }

    fun registrar(nombre: String, correo: String,contraseña: String){
        if (nombre.isBlank() || correo.isBlank() || contraseña.isBlank()){
            error.value = "Llena todos los campos"
            return
        }
        viewModelScope.launch {
            repo.registar(nombre, correo, contraseña).onSuccess { exito.value = true }.onFailure { error.value = it.message ?: "Error al registar"}
        }
    }

    fun iniciar(correo: String, contraseña : String) {
        if(correo.isBlank() || contraseña.isBlank()){
            error.value = "Llena todos los campos"
            return
        }
        viewModelScope.launch {
            repo.iniciarS(correo, contraseña).onSuccess { exito.value = true }.onFailure { error.value = it.message ?: "Error al iniciar sesion"}
        }
    }

}

class InicioViewModelFactory(private val repo: InicioRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(inicioViewModel::class.java)){
            @Suppress("UNCHECKED_CAST")
            return inicioViewModel(repo) as T
        }
        throw IllegalArgumentException("ViewModel desconocido")
    }
}