package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.domain.interfaces.UserRepository
import com.example.proyectobaserecicler.domain.models.User

/*
Caso de uso: obtener el usuario que tiene la sesión abierta (null si no hay sesión).
Lo usamos en dos sitios:
1.- En el login, para entrar directamente si ya había sesión.
2.- En MainActivity, para pintar sus datos en la cabecera del Drawer.
 */
class GetUserUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(): User? = repository.getUser()
}
