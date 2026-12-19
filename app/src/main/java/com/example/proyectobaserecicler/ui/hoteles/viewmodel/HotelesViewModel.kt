package com.example.proyectobaserecicler.ui.hoteles.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectobaserecicler.domain.models.Hotel
import com.example.proyectobaserecicler.domain.usecases.AddHotelUseCase
import com.example.proyectobaserecicler.domain.usecases.DeleteHotelUseCase
import com.example.proyectobaserecicler.domain.usecases.GetHotelsUseCase
import com.example.proyectobaserecicler.domain.usecases.UpdateHotelUseCase
import kotlinx.coroutines.launch

/*
ViewModel de la pantalla de hoteles (sustituye al antiguo Controller).
1.- Guarda el ESTADO de la pantalla y sobrevive a los cambios de configuración (p.ej. rotar).
2.- No conoce la vista: no tiene ni Fragment, ni binding, ni Context. Por eso no hace Toast,
    sólo publica el texto del mensaje y la vista decide cómo mostrarlo.
3.- Para modificar los datos llama a los casos de uso (capa de dominio).
4.- Patrón de LiveData:
      - _variable -> MutableLiveData PRIVADO. Sólo el ViewModel puede cambiar su valor.
      - variable  -> LiveData PÚBLICO (sólo lectura). La vista lo observa, pero no lo puede modificar.

5.- Corrutinas: los casos de uso son suspend, así que sólo se pueden llamar desde una corrutina.
    - viewModelScope.launch { ... } lanza una corrutina ligada a este ViewModel:
        · Se ejecuta en el HILO PRINCIPAL (Dispatchers.Main).
        · Si el ViewModel se destruye (el usuario sale de la pantalla), se CANCELA sola.
          Así no se quedan tareas trabajando para una pantalla que ya no existe.
    - Al llamar a un caso de uso, la corrutina se SUSPENDE (espera sin bloquear la pantalla)
      mientras el repositorio trabaja en un hilo de fondo (withContext(Dispatchers.IO)).
    - Cuando el caso de uso termina, la corrutina CONTINÚA en el hilo principal. Por eso podemos
      actualizar los MutableLiveData con .value (sólo se puede hacer desde el hilo principal;
      desde un hilo de fondo habría que usar postValue).
    - Aquí NO usamos withContext(Dispatchers.IO): de los hilos se encarga la capa data.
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
        //Al crearse el ViewModel, cargamos todos los hoteles (dentro de una corrutina).
        viewModelScope.launch {
            loadHotels()
        }
    }

    /*
    Pide la lista al caso de uso y la publica.
    Es suspend porque llama a un caso de uso suspend: sólo se puede llamar desde una corrutina.
     */
    private suspend fun loadHotels() {
        _hotels.value = getHotelsUseCase()  //suspende → IO → vuelve a Main y publicamos
    }

    /*
    Devuelve el hotel de una posición (lo necesita la vista para abrir los diálogos).
    No necesita corrutina: sólo lee la lista que ya tenemos en el LiveData.
     */
    fun getHotel(position: Int): Hotel? = _hotels.value?.getOrNull(position)

    /*
    IMPORTANTE en los tres métodos siguientes: primero indicamos QUÉ ha cambiado (_hotelChange)
    y después publicamos la lista nueva (_hotels). Así, cuando el observer de la lista se ejecute,
    ya sabe qué notifyItem... tiene que lanzar.
    Usamos .value (y no postValue) porque publica el valor EN ESE MOMENTO, respetando este orden.

    Además, publicamos _hotelChange JUSTO ANTES de _hotels, cuando ya tenemos la lista nueva, y no
    antes de pedirla. ¿Por qué? Pedir la lista tarda (la corrutina se suspende). Si durante esa espera
    el usuario rota la pantalla, el Fragment nuevo recibiría la lista VIEJA junto con el cambio
    "Removed(3)", y haría notifyItemRemoved sobre una lista que aún no ha cambiado: el RecyclerView
    fallaría con "Inconsistency detected". Así, las dos líneas van seguidas en el hilo principal
    y nadie puede colarse entre ellas.
     */

    /*
    Añade un nuevo hotel al final.
     */
    fun addHotel(hotel: Hotel) {
        viewModelScope.launch {
            addHotelUseCase(hotel)                                        //suspende → IO → vuelve a Main
            val newList = getHotelsUseCase()                              //suspende → IO → vuelve a Main
            _hotelChange.value = HotelChange.Inserted(newList.lastIndex)  //ya en Main: primero QUÉ ha cambiado
            _hotels.value = newList                                       //y después la lista nueva
        }
    }

    /*
    Sustituye el hotel de esa posición por el editado.
     */
    fun editHotel(position: Int, hotel: Hotel) {
        viewModelScope.launch {
            updateHotelUseCase(position, hotel)                 //suspende → IO → vuelve a Main
            val newList = getHotelsUseCase()                    //suspende → IO → vuelve a Main
            _hotelChange.value = HotelChange.Updated(position)
            _hotels.value = newList
        }
    }

    /*
    Elimina el hotel de esa posición y avisa con un mensaje.
     */
    fun deleteHotel(position: Int) {
        viewModelScope.launch {
            deleteHotelUseCase(position)                        //suspende → IO → vuelve a Main
            val newList = getHotelsUseCase()                    //suspende → IO → vuelve a Main
            _hotelChange.value = HotelChange.Removed(position)
            _hotels.value = newList
            _message.value = "Pueblo borrado"
        }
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
