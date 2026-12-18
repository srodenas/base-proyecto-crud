package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.domain.interfaces.HotelRepository

/*
Caso de uso: eliminar el hotel que está en una posición dada.
 */
class DeleteHotelUseCase(private val repository: HotelRepository) {
    operator fun invoke(position: Int) = repository.deleteHotel(position)
}
