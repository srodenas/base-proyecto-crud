package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.domain.interfaces.UserRepository
import com.example.proyectobaserecicler.domain.models.User

/*
Caso de uso: iniciar sesión.
Devuelve el usuario si los datos son correctos, o null si no lo son.
 */
class LoginUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(email: String, password: String): User? =
        repository.login(email, password)
}
