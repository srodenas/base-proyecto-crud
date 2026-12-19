package com.example.proyectobaserecicler.ui.hoteles.viewmodel

/*
Describe QUÉ ha cambiado en la lista de hoteles y en qué posición.
1.- El ViewModel no conoce el adaptador, así que no puede llamar a notifyItemInserted/Removed.
    Lo que hace es publicar uno de estos objetos, y es la vista (el Fragment) quien llama
    al notify que corresponda.
2.- Es una sealed class (clase sellada): sólo existen estos tres tipos de cambio. Así, en un
    when (cambio) { ... } el compilador nos obliga a tratar los tres casos.
 */
sealed class HotelChange {
    data class Inserted(val position: Int) : HotelChange()  //se ha añadido un hotel en esa posición
    data class Updated(val position: Int) : HotelChange()   //se ha editado el hotel de esa posición
    data class Removed(val position: Int) : HotelChange()   //se ha borrado el hotel de esa posición
}
