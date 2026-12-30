package com.example.proyectobaserecicler.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectobaserecicler.domain.models.User
import com.example.proyectobaserecicler.domain.usecases.GetUserUseCase
import com.example.proyectobaserecicler.domain.usecases.LogoutUseCase
import kotlinx.coroutines.launch

/*
ViewModel de MainActivity: se ocupa de la SESIÓN (los hoteles tienen su propio ViewModel).
1.- user: el usuario que se pinta en la cabecera del Drawer.
2.- sessionClosed: pasa a true cuando no hay sesión, y entonces MainActivity vuelve al login. Ocurre
    en dos casos: el usuario cierra la sesión, o entramos en MainActivity sin que hubiera ninguna.
 */
class MainViewModel(
    private val getUserUseCase: GetUserUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _user = MutableLiveData<User>()
    val user: LiveData<User> = _user

    private val _sessionClosed = MutableLiveData(false)
    val sessionClosed: LiveData<Boolean> = _sessionClosed

    init {
        viewModelScope.launch {
            val savedUser = getUserUseCase()  //suspende → IO → vuelve a Main
            if (savedUser != null) {
                _user.value = savedUser
            } else {
                _sessionClosed.value = true
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()               //primero borramos los datos...
            _sessionClosed.value = true   //...y después avisamos. Al revés, el login aún encontraría la sesión.
        }
    }
}
