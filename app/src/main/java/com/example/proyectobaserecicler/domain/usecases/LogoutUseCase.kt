package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.domain.interfaces.HotelRepository
import com.example.proyectobaserecicler.domain.interfaces.UserRepository

/*
Caso de uso: cerrar sesión.
Aquí se ve bien para qué sirve un caso de uso: "cerrar sesión" es UNA acción para el usuario, pero
necesita DOS repositorios. El ViewModel no tiene que saberlo, sólo llama a logoutUseCase().
1.- Borramos los datos del usuario.
2.- Reiniciamos la lista de hoteles, para que el siguiente usuario no vea los cambios de éste.
    Es provisional: cuando haya API, los hoteles vendrán del servidor y este paso desaparecerá.
 */
class LogoutUseCase(
    private val userRepository: UserRepository,
    private val hotelRepository: HotelRepository
) {
    suspend operator fun invoke() {
        userRepository.logout()
        hotelRepository.resetHotels()
    }
}
