package com.example.proyectobaserecicler.ui.hoteles.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.proyectobaserecicler.data.DaoHotels
import com.example.proyectobaserecicler.data.HotelRepositoryImpl
import com.example.proyectobaserecicler.domain.usecases.AddHotelUseCase
import com.example.proyectobaserecicler.domain.usecases.DeleteHotelUseCase
import com.example.proyectobaserecicler.domain.usecases.GetHotelsUseCase
import com.example.proyectobaserecicler.domain.usecases.UpdateHotelUseCase

/*
Factoría del ViewModel.
1.- Android crea los ViewModel por nosotros (para que sobrevivan a las rotaciones), pero sólo
    sabe hacerlo si el constructor está vacío.
2.- Nuestro HotelesViewModel recibe los casos de uso por constructor, así que necesitamos
    una factoría que le diga a Android CÓMO construirlo.
3.- Aquí "montamos" las dependencias a mano (inyección de dependencias manual, sin Hilt):
       DaoHotels -> HotelRepositoryImpl -> casos de uso -> ViewModel
 */
class HotelesViewModelFactory : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")  // para que no chille el compilador. Los genéricos sólo existen al compilar.
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        //Comprueba si el ViewModel que pide Android es del tipo HotelesViewModel.
        //No sería necesario, porque esta factoría sólo crea un viewmodel, pero de esta forma se pueden crear diferentes viewmodel.
        if (modelClass == HotelesViewModel::class.java) {
            val repository = HotelRepositoryImpl(DaoHotels.myDao)
            return HotelesViewModel(
                GetHotelsUseCase(repository),
                AddHotelUseCase(repository),
                UpdateHotelUseCase(repository),
                DeleteHotelUseCase(repository)
            ) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}


/*
Esqueleto por defecto:
class HotelesViewModelFactory : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return super.create(modelClass)
    }
}
 */