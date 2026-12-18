package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.domain.interfaces.HotelRepository
import com.example.proyectobaserecicler.domain.models.Hotel

/*
Caso de uso: modificar el hotel que está en una posición dada.
 */
class UpdateHotelUseCase(private val repository: HotelRepository) {
    operator fun invoke(position: Int, hotel: Hotel) = repository.updateHotel(position, hotel)
}
