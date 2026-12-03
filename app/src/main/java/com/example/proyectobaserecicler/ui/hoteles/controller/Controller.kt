package com.example.proyectobaserecicler.ui.hoteles.controller

import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectobaserecicler.data.DaoHotels
import com.example.proyectobaserecicler.domain.models.Hotel
import com.example.proyectobaserecicler.ui.hoteles.views.dialog.DialogEditHotel
import com.example.proyectobaserecicler.ui.hoteles.views.dialog.DialogNewHotel
import com.example.proyectobaserecicler.ui.hoteles.views.HotelesFragment
import com.santi.pmdm.virgen.hospedaje.adapter.AdapterHotel
import com.santi.pmdm.virgen.hospedaje.dialogues.DialogDeleteHotel

/*
Clase qye controlará todos los eventos que se produzcan.
1.- Al crearse, llama al Dao y le devuelve todos los Hoteles. Lo inicializa
 */
class Controller (val fragment: HotelesFragment){
    lateinit var listHotels : MutableList<Hotel>  //lista de objetos
    lateinit var adapterHotel: AdapterHotel
    private lateinit var layoutManager  : LinearLayoutManager



    init {
        initData()
    }

    fun initData(){
       // listHotels = DaoHotels.dataService.toMutableList()
        setScrollWithOffsetLinearLayout()  //Necesitamos el LayoutManager para posicionar el offset del scroll
        listHotels = DaoHotels.myDao.getDataHotels().toMutableList()  //llamamos al singleton.
        //layoutManager = (LinearLayoutManager(context as MainActivity)) as LinearLayoutManager
        initOnClickListener()
    }

    private fun setScrollWithOffsetLinearLayout() {
         layoutManager = ((fragment as HotelesFragment)
             .binding.myRecyclerView.layoutManager as LinearLayoutManager)
    }

    /*
    Método que asigna el listener al botón de añadir.
     */
    private fun initOnClickListener() {
        val myActivity = fragment as HotelesFragment
        myActivity.binding.btnAdd.setOnClickListener {
            addHotel()
        }

    }

    fun loggOut() {
        Toast.makeText(fragment.requireContext(), "He mostrado los datos en pantalla", Toast.LENGTH_LONG).show()
        listHotels.forEach{
            println (it)
        }
    }

    fun setAdapter() {
        val myActivity = fragment as HotelesFragment

        adapterHotel = AdapterHotel(  //creo el adapter y me lo guardo en una propiedad
            listHotels,

            { pos ->
                delHotel(pos) //eliminará el hotel seleccionado
            },

            { pos ->
                updateHotel(pos) //actualizara el hotel seleccionado
            }
        )
        myActivity.binding.myRecyclerView.adapter = adapterHotel

    }


    /*
    Actualiza un hotel, dado el actualizado
     */
    fun updateHotel(pos: Int){
        //Aquí habrá que crear un diálogo con los datos del hotel para modificar.
       // Toast.makeText(context, "Actualizaremos el hotel de posición $pos", Toast.LENGTH_LONG).show()
        //Aquí, llamaremos al Dialog para editar.

        val editDialog = DialogEditHotel(listHotels.get(pos)) { editHotel ->
            okOnEditHotel(editHotel, pos)
        }

        editDialog.show(fragment.parentFragmentManager, "Editamos un hotel")


    }



    /*
    Añade un nuevo hotel.
     */
    fun addHotel(){
        Toast.makeText(fragment.requireContext(), "Añadiremos un nuevo hotel", Toast.LENGTH_LONG).show()
        val dialog = DialogNewHotel() { hotel ->
            okOnNewHotel(hotel)
        }

        //Necesitamos el FragmentManager encargado de lanzar los Fragmentos. Lo sacamos directamente de este fragmento.
        dialog.show(fragment.parentFragmentManager, "Añadimos un nuevo hotel")

    }



    /*
    Elimina un hotel, dado su posición.
     */
    fun delHotel(pos : Int){
        //Aquí habrá que crear un diáglogo para borrar el hotel
        val dialog = DialogDeleteHotel(
            pos,
            listHotels.get(pos).name
        ) { position ->
            okOnDeleteHotel(position)
        }

        //Necesitamos el FragmentManager encargado de lanzar los Fragmentos. Lo sacamos directamente de este fragmento.
        dialog.show(fragment.parentFragmentManager, "Borraremos el hotel de posición $pos")
    }


    private fun okOnDeleteHotel(pos: Int) {
        listHotels.removeAt(pos)
        adapterHotel.notifyItemRemoved(pos)  //Notificamos sólo a esa posición
        Toast.makeText(fragment.requireContext(), "Pueblo borrado", Toast.LENGTH_LONG).show()

    }

    private fun okOnNewHotel(hotel: Hotel) {
        listHotels.add(listHotels.size, hotel) //Insertamos en la última posición.
        adapterHotel.notifyItemInserted(listHotels.lastIndex) //notificamos.
        layoutManager.scrollToPositionWithOffset(listHotels.lastIndex, 20)
    }

    private fun okOnEditHotel(editHotel: Hotel, pos: Int) {
        listHotels.removeAt(pos)
        adapterHotel.notifyItemRemoved(pos)  //Notificamos sólo a esa posición
        listHotels.add(pos, editHotel)
        adapterHotel.notifyItemInserted(pos)
        layoutManager.scrollToPositionWithOffset(pos, 20)

    }
}