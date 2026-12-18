package com.example.proyectobaserecicler.data

import com.example.proyectobaserecicler.domain.models.Hotel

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
 */

class DaoHotels private constructor() {
    companion object {
        val myDao: DaoHotels by lazy{  //lazy delega a un primer acceso
            DaoHotels()  //Me creo sólo este objeto una vez.
        }
    }

    //Copia mutable de los datos iniciales. Simula nuestra "base de datos".
    private val listHotels: MutableList<Hotel> = Repository.listHotels.toMutableList()


    /*
    Método que podría simular un acceso a la BBDD y devolver todos los datos.
    Devolvemos SIEMPRE una copia (toList()): así cada vez se entrega una lista nueva y
    nadie de fuera puede modificar nuestra lista interna.
     */
    fun getDataHotels(): List<Hotel> = listHotels.toList()

    fun addHotel(hotel: Hotel) {
        listHotels.add(hotel)  //Insertamos en la última posición.
    }

    fun updateHotel(position: Int, hotel: Hotel) {
        listHotels[position] = hotel  //Sustituimos el hotel de esa posición.
    }

    fun deleteHotel(position: Int) {
        listHotels.removeAt(position)
    }
}
