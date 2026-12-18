package com.example.proyectobaserecicler.ui.hoteles.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.proyectobaserecicler.domain.models.Hotel
import com.example.proyectobaserecicler.domain.usecases.AddHotelUseCase
import com.example.proyectobaserecicler.domain.usecases.DeleteHotelUseCase
import com.example.proyectobaserecicler.domain.usecases.GetHotelsUseCase
import com.example.proyectobaserecicler.domain.usecases.UpdateHotelUseCase

/*
ViewModel de la pantalla de hoteles (sustituye al antiguo Controller).
1.- Guarda el ESTADO de la pantalla y sobrevive a los cambios de configuración (p.ej. rotar).
2.- No conoce la vista: no tiene ni Fragment, ni binding, ni Context. Por eso no hace Toast,
    sólo publica el texto del mensaje y la vista decide cómo mostrarlo.
3.- Para modificar los datos llama a los casos de uso (capa de dominio).
4.- Patrón de LiveData:
      - _variable -> MutableLiveData PRIVADO. Sólo el ViewModel puede cambiar su valor.
      - variable  -> LiveData PÚBLICO (sólo lectura). La vista lo observa, pero no lo puede modificar.
 */
class HotelesViewModel(
    private val getHotelsUseCase: GetHotelsUseCase,
    private val addHotelUseCase: AddHotelUseCase,
    private val updateHotelUseCase: UpdateHotelUseCase,
    private val deleteHotelUseCase: DeleteHotelUseCase
) : ViewModel() {

    //Lista de hoteles que se pinta en el RecyclerView.
    private val _hotels = MutableLiveData<List<Hotel>>()
    val hotels: LiveData<List<Hotel>> = _hotels

    //Mensaje que la vista mostrará en un Toast. Cuando se muestra, se vuelve a poner a null.
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    //Posición a la que la vista debe hacer scroll tras añadir o editar. null = no hacer scroll.
    private val _scrollPosition = MutableLiveData<Int?>()
    val scrollPosition: LiveData<Int?> = _scrollPosition


    init {
        loadHotels()  //Al crearse el ViewModel, cargamos todos los hoteles.
    }

    private fun loadHotels() {
        _hotels.value = getHotelsUseCase()
    }

    /*
    Devuelve el hotel de una posición (lo necesita la vista para abrir los diálogos).
     */
    fun getHotel(position: Int): Hotel? = _hotels.value?.getOrNull(position)

    /*
    Añade un nuevo hotel al final y pide hacer scroll hasta él.
    Importante: primero indicamos la posición del scroll y después publicamos la lista,
    para que, cuando el adaptador termine de pintarla, ya sepa a dónde desplazarse.
     */
    fun addHotel(hotel: Hotel) {
        addHotelUseCase(hotel)
        val newList = getHotelsUseCase()
        _scrollPosition.value = newList.lastIndex
        _hotels.value = newList
    }

    /*
    Sustituye el hotel de esa posición por el editado y pide hacer scroll hasta él.
     */
    fun editHotel(position: Int, hotel: Hotel) {
        updateHotelUseCase(position, hotel)
        _scrollPosition.value = position
        loadHotels()
    }

    /*
    Elimina el hotel de esa posición y avisa con un mensaje.
     */
    fun deleteHotel(position: Int) {
        deleteHotelUseCase(position)
        loadHotels()
        _message.value = "Pueblo borrado"
    }

    /*
    La vista avisa de que ya ha mostrado el mensaje, para no repetirlo (p.ej. al rotar la pantalla).
     */
    fun onMessageShown() {
        _message.value = null
    }

    /*
    La vista avisa de que ya ha hecho el scroll, para no repetirlo.
     */
    fun onScrollDone() {
        _scrollPosition.value = null
    }
}
