package com.example.proyectobaserecicler.ui.login.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.proyectobaserecicler.data.DaoUsers
import com.example.proyectobaserecicler.data.SessionPreferences
import com.example.proyectobaserecicler.data.UserRepositoryImpl
import com.example.proyectobaserecicler.domain.usecases.GetUserUseCase
import com.example.proyectobaserecicler.domain.usecases.LoginUseCase

/*
Factoría del LoginViewModel (ver HotelesViewModelFactory). Monta las dependencias a mano:
       DaoUsers + SessionPreferences -> UserRepositoryImpl -> casos de uso -> ViewModel

La novedad es que necesita un Context, porque SharedPreferences lo exige. Usamos SIEMPRE
applicationContext (el de la app) y no el del Activity: el ViewModel vive más que el Activity, y si
guardara una referencia a él, al rotar el Activity viejo no se podría liberar (fuga de memoria).
 */
class LoginViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass == LoginViewModel::class.java) {
            val repository = UserRepositoryImpl(DaoUsers.myDao, SessionPreferences(appContext))
            return LoginViewModel(
                GetUserUseCase(repository),
                LoginUseCase(repository)
            ) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
