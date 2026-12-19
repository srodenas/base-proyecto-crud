package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.domain.interfaces.HotelRepository
import com.example.proyectobaserecicler.domain.models.Hotel

/*
Caso de uso: modificar el hotel que está en una posición dada.
Es suspend porque el repositorio lo es (ver GetHotelsUseCase).
 */
class UpdateHotelUseCase(private val repository: HotelRepository) {
    suspend operator fun invoke(position: Int, hotel: Hotel) = repository.updateHotel(position, hotel)
}
