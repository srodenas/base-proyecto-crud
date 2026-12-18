package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.domain.interfaces.HotelRepository
import com.example.proyectobaserecicler.domain.models.Hotel

/*
Caso de uso: añadir un hotel nuevo al final de la lista.
 */
class AddHotelUseCase(private val repository: HotelRepository) {
    operator fun invoke(hotel: Hotel) = repository.addHotel(hotel)
}
