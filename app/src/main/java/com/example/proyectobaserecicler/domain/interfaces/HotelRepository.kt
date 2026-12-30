package com.example.proyectobaserecicler.domain.interfaces

import com.example.proyectobaserecicler.domain.models.Hotel

/*
Contrato del repositorio de hoteles (sustituye a la antigua InterfaceDao).
1.- Lo define la capa de dominio, porque es ella la que sabe QUÉ operaciones necesita.
2.- La capa de datos será la encargada de implementarlo (HotelRepositoryImpl), decidiendo
    DE DÓNDE salen los datos (memoria, BBDD, API...).
3.- Así, el dominio no depende de data: es data quien depende del dominio (inversión de dependencias).
4.- Todas las funciones son suspend: acceder a los datos puede ser LENTO (una BBDD, una API...).
    Una función suspend puede "pausarse" mientras espera el resultado SIN bloquear el hilo
    principal, y continuar después. Sólo se puede llamar desde una corrutina o desde otra
    función suspend.
    Aunque hoy los datos están en memoria, lo dejamos así preparado: el día que conectemos
    una API, este contrato no cambiará.
 */
interface HotelRepository {
    suspend fun getHotels(): List<Hotel>                  //devuelve todos los hoteles
    suspend fun addHotel(hotel: Hotel)                    //añade un hotel al final
    suspend fun updateHotel(position: Int, hotel: Hotel)  //sustituye el hotel de esa posición
    suspend fun deleteHotel(position: Int)                //elimina el hotel de esa posición
    suspend fun resetHotels()                             //vuelve a la lista inicial (al cerrar sesión)
}
