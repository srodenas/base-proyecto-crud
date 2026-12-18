package com.example.proyectobaserecicler.ui.hoteles.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import com.example.proyectobaserecicler.databinding.ItemHotelBinding
import com.example.proyectobaserecicler.domain.models.Hotel

/*
Adaptador del RecyclerView basado en ListAdapter.
1.- Ya no recibe una lista mutable: la lista le llega desde fuera con submitList(lista).
2.- Cada vez que recibe una lista nueva, el DiffUtil la compara con la anterior (en segundo plano)
    y lanza él solo los notifyItemInserted/Removed/Changed necesarios. Ya no los hacemos a mano.
3.- Sigue recibiendo las lambdas de borrar y editar, que le pasa al ViewHolder.
 */
class AdapterHotel(
    private val deleteOnClick: (Int) -> Unit,
    private val updateOnClick: (Int) -> Unit
) : ListAdapter<Hotel, ViewHHotel>(HotelDiffCallback) {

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
    Accedemos al objeto por medio de getItem(position), que nos da el ListAdapter.
    Ya no necesitamos getItemCount(): también lo implementa el ListAdapter.
     */
    override fun onBindViewHolder(holder: ViewHHotel, position: Int) {
        holder.renderize(getItem(position))  //renderizamos la view.
     }

    /*
    Le explica al DiffUtil cómo comparar dos hoteles.
    - areItemsTheSame: ¿es el mismo elemento? Nuestro Hotel no tiene id, así que comparamos el
      objeto completo. Por eso editar un hotel se ve como "quitar el viejo + insertar el nuevo",
      exactamente igual que hacía antes el Controller.
    - areContentsTheSame: ¿tiene los mismos datos? El equals() de la data class compara todas las propiedades.
     */
    object HotelDiffCallback : DiffUtil.ItemCallback<Hotel>() {
        override fun areItemsTheSame(oldItem: Hotel, newItem: Hotel): Boolean = oldItem == newItem
        override fun areContentsTheSame(oldItem: Hotel, newItem: Hotel): Boolean = oldItem == newItem
    }
}
