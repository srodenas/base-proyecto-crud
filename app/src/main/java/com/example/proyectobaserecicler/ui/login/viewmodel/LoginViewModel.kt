package com.example.proyectobaserecicler.ui.login.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectobaserecicler.domain.usecases.GetUserUseCase
import com.example.proyectobaserecicler.domain.usecases.LoginUseCase
import kotlinx.coroutines.launch

/*
ViewModel de la pantalla de login. Sigue el mismo patrón que HotelesViewModel (LiveData privados con
_ y públicos de sólo lectura, y corrutinas con viewModelScope).
No sabe nada de Activities: sólo publica el estado LoggedIn, y es la vista quien navega.
 */
class LoginViewModel(
    private val getUserUseCase: GetUserUseCase,
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    //Por defecto, el estado de la pantalla será de comprobando la sesión.
    private val _state = MutableLiveData<LoginState>(LoginState.CheckingSession)
    val state: LiveData<LoginState> = _state

    //Mensaje que la vista mostrará en un Toast. Cuando se muestra, se vuelve a poner a null.
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    init {
        //Si ya había una sesión abierta, entramos directamente. Si no, mostramos el formulario.
        viewModelScope.launch {
            _state.value = if (getUserUseCase() != null)
                                LoginState.LoggedIn   //Ya tiene una sesión abierta
                            else
                                LoginState.Form         //No tiene sesión y debe loguearse
        }
    }

    /*
    Valida los datos. La contraseña sólo pasa por aquí: no la guardamos en ningún atributo.
     */
    fun login(email: String, password: String) {
        if (_state.value != LoginState.Form) return  //ya hay una validación en marcha (doble pulsación)

        _state.value = LoginState.Loading
        viewModelScope.launch {
            val user = loginUseCase(email, password)  //suspende → IO → vuelve a Main
            if (user != null) {
                _state.value = LoginState.LoggedIn
            } else {
                //No decimos cuál de los dos falla: daríamos pistas a quien quiera adivinar una cuenta.
                _message.value = "Email o contraseña incorrectos"
                _state.value = LoginState.Form
            }
        }
    }

    //La vista avisa de que ya ha mostrado el mensaje, para no repetirlo al rotar.
    fun onMessageShown() {
        _message.value = null
    }
}
