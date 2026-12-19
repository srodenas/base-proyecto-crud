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

    /*
    Último cambio hecho en la lista (insertado, editado o borrado, y en qué posición).
    La vista lo usa para saber qué notifyItem... tiene que lanzar al adaptador.
    null = no hay cambio concreto (carga inicial o rotación): la vista pinta la lista entera.
     */
    private val _hotelChange = MutableLiveData<HotelChange?>()
    val hotelChange: LiveData<HotelChange?> = _hotelChange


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
    IMPORTANTE en los tres métodos siguientes: primero indicamos QUÉ ha cambiado (_hotelChange)
    y después publicamos la lista nueva (_hotels). Así, cuando el observer de la lista se ejecute,
    ya sabe qué notifyItem... tiene que lanzar.
     */

    /*
    Añade un nuevo hotel al final.
     */
    fun addHotel(hotel: Hotel) {
        addHotelUseCase(hotel)
        val newList = getHotelsUseCase()
        _hotelChange.value = HotelChange.Inserted(newList.lastIndex)  //Insertado en la última posición.
        _hotels.value = newList
    }

    /*
    Sustituye el hotel de esa posición por el editado.
     */
    fun editHotel(position: Int, hotel: Hotel) {
        updateHotelUseCase(position, hotel)
        _hotelChange.value = HotelChange.Updated(position)
        loadHotels()
    }

    /*
    Elimina el hotel de esa posición y avisa con un mensaje.
     */
    fun deleteHotel(position: Int) {
        deleteHotelUseCase(position)
        _hotelChange.value = HotelChange.Removed(position)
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
    La vista avisa de que ya ha notificado el cambio al adaptador. Lo ponemos a null porque un
    LiveData guarda su último valor indefinidamente: si no, al rotar la pantalla o en el siguiente
    cambio se volvería a aplicar un cambio antiguo.
     */
    fun onHotelChangeDone() {
        _hotelChange.value = null
    }
}
