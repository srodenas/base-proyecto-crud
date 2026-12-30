package com.example.proyectobaserecicler.data

import com.example.proyectobaserecicler.domain.interfaces.HotelRepository
import com.example.proyectobaserecicler.domain.models.Hotel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
Implementación del contrato HotelRepository definido en la capa de dominio.
1.- Es la única clase que sabe DE DÓNDE vienen los datos (en este caso, del DaoHotels en memoria).
2.- Si mañana guardamos los hoteles en una BBDD (Room) o en una API, sólo cambiaríamos
    esta clase: ni los casos de uso ni el ViewModel se enteran.

3.- ¿Por qué withContext(Dispatchers.IO) está AQUÍ y no en el ViewModel?
    Seguimos la convención "main-safe": toda función suspend debe poder llamarse tranquilamente
    desde el hilo principal. La capa data es la única que sabe que acceder a los datos es lento
    (red, disco...), así que es ELLA la responsable de mandar ese trabajo a un hilo de fondo.
    - withContext(Dispatchers.IO) { ... } ejecuta el bloque en un hilo pensado para operaciones
      de entrada/salida (red, ficheros, BBDD) y, al terminar, devuelve el resultado y la corrutina
      VUELVE al hilo desde el que se llamó (en nuestro caso, el principal del ViewModel).
    - Así, el ViewModel y los casos de uso no tienen que saber nada de hilos, y no hay que
      acordarse de envolver cada llamada: cualquiera que use el repositorio está protegido.
 */
class HotelRepositoryImpl(private val dao: DaoHotels) : HotelRepository {

    override suspend fun getHotels(): List<Hotel> = withContext(Dispatchers.IO) {
        dao.getDataHotels()
    }

    override suspend fun addHotel(hotel: Hotel) = withContext(Dispatchers.IO) {
        dao.addHotel(hotel)
    }

    override suspend fun updateHotel(position: Int, hotel: Hotel) = withContext(Dispatchers.IO) {
        dao.updateHotel(position, hotel)
    }

    override suspend fun deleteHotel(position: Int) = withContext(Dispatchers.IO) {
        dao.deleteHotel(position)
    }

    override suspend fun resetHotels() = withContext(Dispatchers.IO) {
        dao.resetHotels()
    }
}
