package com.example.proyectobaserecicler.ui.hoteles.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectobaserecicler.databinding.ItemHotelBinding
import com.example.proyectobaserecicler.domain.models.Hotel


/*
Adaptador del RecyclerView.
Con MVVM, la lista ya no la modifica nadie "por dentro": cuando el ViewModel publica una lista
nueva, el Fragment se la asigna a listHotel y llama al notifyItem... que corresponda.
 */
class AdapterHotel(
    var listHotel : MutableList<Hotel>,
    var deleteOnClick: (Int) -> Unit,
    var updateOnClick: ( Int) -> Unit
) : RecyclerView.Adapter<ViewHHotel>(){

  /*
  Método que crea la view del ViewHolderHotel
   */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHHotel {
        val layoutInflater = LayoutInflater.from(parent.context)//objeto para inflar la vista--> no podemos cogerlo desde el Activity.
        val binding = ItemHotelBinding.inflate(layoutInflater, parent, false)

      return ViewHHotel(
           binding,
           deleteOnClick,
           updateOnClick
       )
    }

    /*
    Este método, debe renderizar todos los datos o propiedades de cada hotel con la view.
    Accedemos al objeto por medio de position
     */
    override fun onBindViewHolder(holder: ViewHHotel, position: Int) {
        holder.renderize(listHotel.get(position))  //renderizamos la view.
     }

    /*
    Este método, devuelve el número de objetos a representar en el recyclerView.
     */
    override fun getItemCount(): Int = listHotel.size
}
