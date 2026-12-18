package com.example.proyectobaserecicler.domain.models

/*
Nuestro modelo de dominio.
Ahora es una data class inmutable (todas sus propiedades son val):
1.- La data class nos genera automáticamente equals(), hashCode(), toString() y copy().
2.- Al ser inmutable, nunca modificamos un hotel "por dentro". Si editamos, creamos un
    objeto nuevo. Esto es imprescindible para que el DiffUtil del ListAdapter pueda comparar
    la lista vieja con la nueva y detectar qué ha cambiado.
 */
data class Hotel(
    val name: String,
    val city: String,
    val province: String,
    val phone: String,
    val image: String
)
