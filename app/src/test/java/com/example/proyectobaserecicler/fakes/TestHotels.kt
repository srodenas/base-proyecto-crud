package com.example.proyectobaserecicler.fakes

import com.example.proyectobaserecicler.domain.models.Hotel

/*
Hoteles de ejemplo para los tests. Los tenemos en un único sitio para no repetirlos.
 */
object TestHotels {
    val hotelA = Hotel("Hotel A", "Atienza", "Guadalajara", "975 00 00 01", "https://ejemplo.com/a.jpg")
    val hotelB = Hotel("Hotel B", "Abiada", "Cantabria", "978 00 00 02", "https://ejemplo.com/b.jpg")
    val hotelC = Hotel("Hotel C", "Ayna", "Albacete", "967 00 00 03", "https://ejemplo.com/c.jpg")

    //Lista inicial habitual: dos hoteles (posiciones 0 y 1).
    val initialList = listOf(hotelA, hotelB)
}
