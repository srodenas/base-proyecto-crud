package com.example.proyectobaserecicler.domain.interfaces

import com.example.proyectobaserecicler.domain.models.Hotel

/*
Contrato del repositorio de hoteles (sustituye a la antigua InterfaceDao).
1.- Lo define la capa de dominio, porque es ella la que sabe QUÉ operaciones necesita.
2.- La capa de datos será la encargada de implementarlo (HotelRepositoryImpl), decidiendo
    DE DÓNDE salen los datos (memoria, BBDD, API...).
3.- Así, el dominio no depende de data: es data quien depende del dominio (inversión de dependencias).
 */
interface HotelRepository {
    fun getHotels(): List<Hotel>                  //devuelve todos los hoteles
    fun addHotel(hotel: Hotel)                    //añade un hotel al final
    fun updateHotel(position: Int, hotel: Hotel)  //sustituye el hotel de esa posición
    fun deleteHotel(position: Int)                //elimina el hotel de esa posición
}
