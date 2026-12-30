package com.example.proyectobaserecicler.data

import com.example.proyectobaserecicler.domain.models.Hotel
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/*
. La mejor forma de hacer un DAO en kotlin, es implementar una clase con constructor
privado, y dentro de la clase, incrustamos un objeto único que tenga como atributo una
  propiedad llamada myDao de tipo DaoHotels. Dicho atributo, será instanciado por delegación
  by lazy. Quiere decir:

  1.- La primera vez que se referencie al atributo myDao, este será creado y por tanto llamara
  al contructor desde dentro.
  2.- El resto de referencias, como ya se instanció myDao, no hará caso.

. Con MVVM, la lista que se modifica ya NO vive en la vista (antes estaba en el Controller),
  sino aquí, en la capa de datos. Sigue siendo una lista en memoria: los cambios se pierden
  al cerrar la aplicación, igual que antes.

. Con corrutinas, todos los métodos son suspend y SIMULAN una API:
  1.- delay(SIMULATED_DELAY) hace esperar un poco, como si fuéramos a un servidor. delay NO
      bloquea el hilo: sólo pausa esta corrutina. Cuando conectemos una API de verdad (p.ej. con
      Retrofit), sustituiremos este Dao y el delay desaparecerá.
  2.- Como el repositorio ejecuta estos métodos en hilos de fondo (Dispatchers.IO), podrían
      ejecutarse dos a la vez sobre la misma lista, y una MutableList no está preparada para eso.
      El Mutex (exclusión mutua) es un "candado": mutex.withLock { ... } deja entrar sólo a una
      corrutina cada vez; si otra llega mientras tanto, espera (suspendida) a que se libere.
 */

class DaoHotels private constructor() {
    companion object {
        val myDao: DaoHotels by lazy{  //lazy delega a un primer acceso
            DaoHotels()  //Me creo sólo este objeto una vez.
        }

        private const val SIMULATED_DELAY = 300L  //milisegundos de "latencia" simulada
    }

    //Copia mutable de los datos iniciales. Simula nuestra "base de datos".
    private val listHotels: MutableList<Hotel> = Repository.listHotels.toMutableList()

    //Candado para que sólo una corrutina a la vez toque la lista.
    private val mutex = Mutex()


    /*
    Método que simula un acceso a la BBDD/API y devuelve todos los datos.
    Devolvemos SIEMPRE una copia (toList()): así cada vez se entrega una lista nueva y
    nadie de fuera puede modificar nuestra lista interna.
     */
    suspend fun getDataHotels(): List<Hotel> {
        delay(SIMULATED_DELAY)
        return mutex.withLock { listHotels.toList() }
    }

    suspend fun addHotel(hotel: Hotel) {
        delay(SIMULATED_DELAY)
        mutex.withLock { listHotels.add(hotel) }  //Insertamos en la última posición.
    }

    suspend fun updateHotel(position: Int, hotel: Hotel) {
        delay(SIMULATED_DELAY)
        mutex.withLock { listHotels[position] = hotel }  //Sustituimos el hotel de esa posición.
    }

    suspend fun deleteHotel(position: Int) {
        delay(SIMULATED_DELAY)
        mutex.withLock { listHotels.removeAt(position) }
    }

    /*
    Vuelve a dejar los datos iniciales. Lo usamos al cerrar sesión: este objeto es un singleton y
    sigue vivo mientras viva la app, así que el siguiente usuario vería los cambios del anterior.
    No lleva delay porque no simula ninguna petición a la API: sólo limpiamos nuestra memoria.
     */
    suspend fun resetHotels() {
        mutex.withLock {
            listHotels.clear()
            listHotels.addAll(Repository.listHotels)
        }
    }
}
