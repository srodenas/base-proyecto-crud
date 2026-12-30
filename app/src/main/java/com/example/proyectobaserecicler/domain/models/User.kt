package com.example.proyectobaserecicler.domain.models

/*
Usuario que ha iniciado sesión.
OJO: NO tiene contraseña, y es a propósito. La contraseña sólo se usa un momento, para validar el
login. Después no la necesitamos para nada, así que ni la guardamos ni la paseamos por la app.
 */
data class User(
    val name: String,
    val email: String,
    val image: String  //url de la foto. Vacía si el usuario no tiene.
)
