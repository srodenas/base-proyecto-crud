package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.domain.interfaces.HotelRepository
import com.example.proyectobaserecicler.domain.models.Hotel

/*
Caso de uso: añadir un hotel nuevo al final de la lista.
Es suspend porque el repositorio lo es (ver GetHotelsUseCase).
 */
class AddHotelUseCase(private val repository: HotelRepository) {
    suspend operator fun invoke(hotel: Hotel) = repository.addHotel(hotel)
}
