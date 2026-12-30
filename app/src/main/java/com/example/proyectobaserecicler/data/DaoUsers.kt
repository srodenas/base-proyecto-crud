package com.example.proyectobaserecicler.data

import com.example.proyectobaserecicler.domain.models.User
import kotlinx.coroutines.delay

/*
SIMULA el servidor que valida a los usuarios. Es un singleton, igual que DaoHotels.
Sólo tiene un usuario de ejemplo:
      email: santi@hoteles.com      contraseña: 1234

OJO: tener una contraseña escrita en el código sólo vale para probar. Cualquiera que descomprima el
APK puede leerla. En una app real, la contraseña la comprueba el SERVIDOR: cuando conectemos la API
con Retrofit, esta clase desaparecerá.
 */
class DaoUsers private constructor() {
    companion object {
        val myDao: DaoUsers by lazy {
            DaoUsers()
        }

        private const val SIMULATED_DELAY = 300L  //milisegundos de "latencia" simulada
        private const val EXAMPLE_PASSWORD = "1234"
    }

    private val exampleUser = User("santi", "santi@hoteles.com", "")

    /*
    Devuelve el usuario si el email y la contraseña son correctos. Si no, null.
    En el email no distinguimos mayúsculas de minúsculas. En la contraseña, sí.
     */
    suspend fun login(email: String, password: String): User? {
        delay(SIMULATED_DELAY)
        val correct = email.equals(exampleUser.email, ignoreCase = true) && password == EXAMPLE_PASSWORD
        return if (correct) exampleUser else null
    }
}
