package com.example.proyectobaserecicler.ui.login.viewmodel

/*
Estados posibles de la pantalla de login. Es una sealed class, como HotelChange: sólo existen estos
cuatro, y siempre estamos en UNO. Así no pueden darse combinaciones absurdas, como estar cargando y
haber terminado a la vez (con varios booleanos sí podría pasar).
 */
sealed class LoginState {
    object CheckingSession : LoginState()  //mirando si ya había sesión: aún no enseñamos el formulario
    object Form : LoginState()             //no hay sesión: el usuario puede escribir sus datos
    object Loading : LoginState()          //validando el email y la contraseña
    object LoggedIn : LoginState()         //hay sesión: la vista debe pasar a MainActivity
}
