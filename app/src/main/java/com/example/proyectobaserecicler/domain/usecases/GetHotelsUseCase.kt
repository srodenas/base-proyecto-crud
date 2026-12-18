package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.domain.interfaces.HotelRepository
import com.example.proyectobaserecicler.domain.models.Hotel

/*
Caso de uso: obtener todos los hoteles.
1.- Cada caso de uso representa UNA acción que puede hacer el usuario.
2.- Recibe el repositorio por constructor (la interfaz, no la implementación).
3.- Al sobrescribir el operador invoke, podemos llamarlo como si fuera una función: getHotelsUseCase()
 */
class GetHotelsUseCase(private val repository: HotelRepository) {
    operator fun invoke(): List<Hotel> = repository.getHotels()
}
