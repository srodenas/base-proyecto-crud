package com.example.proyectobaserecicler.fakes

import com.example.proyectobaserecicler.domain.interfaces.HotelRepository
import com.example.proyectobaserecicler.domain.models.Hotel

/*
Repositorio FALSO (fake) para los tests.
1.- Implementa la misma interfaz HotelRepository que el repositorio real, así que los casos de uso
    y el ViewModel lo aceptan sin saber que es falso.
2.- Guarda los hoteles en una lista propia: cada test crea su fake y empieza con datos limpios.
    Con el DaoHotels real no podríamos, porque es un singleton y su lista se compartiría entre tests.
3.- No tiene delay ni cambia de hilo: queremos probar la lógica, no la "red".
Esto es posible gracias a que nuestras clases dependen de la INTERFAZ y no de la implementación.
 */
class FakeHotelRepository(initialHotels: List<Hotel> = emptyList()) : HotelRepository {

    private val hotels = initialHotels.toMutableList()

    override suspend fun getHotels(): List<Hotel> = hotels.toList()

    override suspend fun addHotel(hotel: Hotel) {
        hotels.add(hotel)
    }

    override suspend fun updateHotel(position: Int, hotel: Hotel) {
        hotels[position] = hotel
    }

    override suspend fun deleteHotel(position: Int) {
        hotels.removeAt(position)
    }
}
