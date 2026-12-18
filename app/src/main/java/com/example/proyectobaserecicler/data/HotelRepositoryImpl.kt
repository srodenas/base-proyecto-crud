package com.example.proyectobaserecicler.data

import com.example.proyectobaserecicler.domain.interfaces.HotelRepository
import com.example.proyectobaserecicler.domain.models.Hotel

/*
Implementación del contrato HotelRepository definido en la capa de dominio.
1.- Es la única clase que sabe DE DÓNDE vienen los datos (en este caso, del DaoHotels en memoria).
2.- Si mañana guardamos los hoteles en una BBDD (Room) o en una API, sólo cambiaríamos
    esta clase: ni los casos de uso ni el ViewModel se enteran.
 */
class HotelRepositoryImpl(private val dao: DaoHotels) : HotelRepository {

    override fun getHotels(): List<Hotel> = dao.getDataHotels()

    override fun addHotel(hotel: Hotel) = dao.addHotel(hotel)

    override fun updateHotel(position: Int, hotel: Hotel) = dao.updateHotel(position, hotel)

    override fun deleteHotel(position: Int) = dao.deleteHotel(position)
}
