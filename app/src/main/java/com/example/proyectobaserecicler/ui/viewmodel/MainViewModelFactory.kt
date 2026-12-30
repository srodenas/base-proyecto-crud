package com.example.proyectobaserecicler.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.proyectobaserecicler.data.DaoHotels
import com.example.proyectobaserecicler.data.DaoUsers
import com.example.proyectobaserecicler.data.HotelRepositoryImpl
import com.example.proyectobaserecicler.data.SessionPreferences
import com.example.proyectobaserecicler.data.UserRepositoryImpl
import com.example.proyectobaserecicler.domain.usecases.GetUserUseCase
import com.example.proyectobaserecicler.domain.usecases.LogoutUseCase

/*
Factoría del MainViewModel. Usa el applicationContext por lo mismo que LoginViewModelFactory.
LogoutUseCase necesita los dos repositorios: el de usuarios y el de hoteles.
 */
class MainViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass == MainViewModel::class.java) {
            val userRepository = UserRepositoryImpl(DaoUsers.myDao, SessionPreferences(appContext))
            val hotelRepository = HotelRepositoryImpl(DaoHotels.myDao)
            return MainViewModel(
                GetUserUseCase(userRepository),
                LogoutUseCase(userRepository, hotelRepository)
            ) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
