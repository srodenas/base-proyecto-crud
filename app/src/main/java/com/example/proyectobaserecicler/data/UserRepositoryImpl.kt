package com.example.proyectobaserecicler.data

import com.example.proyectobaserecicler.domain.interfaces.UserRepository
import com.example.proyectobaserecicler.domain.models.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
Implementación del contrato UserRepository. Une dos fuentes de datos:
1.- DaoUsers: valida el email y la contraseña (hoy simulado, mañana una API con Retrofit).
2.- SessionPreferences: recuerda en el móvil quién ha iniciado sesión.

Cuando conectemos la API sólo cambiará la primera. La sesión se seguirá guardando igual.
Como en HotelRepositoryImpl, aquí es donde cambiamos de hilo (withContext(Dispatchers.IO)):
SharedPreferences lee y escribe en el disco, y eso no se debe hacer en el hilo principal.
 */
class UserRepositoryImpl(
    private val dao: DaoUsers,
    private val session: SessionPreferences
) : UserRepository {

    override suspend fun login(email: String, password: String): User? = withContext(Dispatchers.IO) {
        val user = dao.login(email, password)
        if (user != null) {
            session.saveUser(user)  //datos correctos: abrimos la sesión
        }
        user
    }

    override suspend fun getUser(): User? = withContext(Dispatchers.IO) {
        session.getUser()
    }

    override suspend fun logout() = withContext(Dispatchers.IO) {
        session.clear()
    }
}
