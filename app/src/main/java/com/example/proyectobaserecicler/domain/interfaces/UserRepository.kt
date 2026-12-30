package com.example.proyectobaserecicler.domain.interfaces

import com.example.proyectobaserecicler.domain.models.User

/*
Contrato del repositorio de usuarios. Sigue la misma idea que HotelRepository:
1.- El dominio dice QUÉ necesita, y la capa data decide CÓMO lo hace (UserRepositoryImpl).
2.- Aquí no aparece SharedPreferences ni, en el futuro, Retrofit: son detalles de la capa data.
    Por eso, cuando conectemos la API, este contrato no debería cambiar.
 */
interface UserRepository {
    suspend fun login(email: String, password: String): User?  //valida y abre la sesión. null = datos incorrectos
    suspend fun getUser(): User?                               //usuario con la sesión abierta. null = no hay sesión
    suspend fun logout()                                       //cierra la sesión (borra los datos del usuario)
}
