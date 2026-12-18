package com.example.proyectobaserecicler.ui.hoteles.views

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectobaserecicler.databinding.FragmentHotelesBinding
import com.example.proyectobaserecicler.ui.hoteles.adapter.AdapterHotel
import com.example.proyectobaserecicler.ui.hoteles.viewmodel.HotelesViewModel
import com.example.proyectobaserecicler.ui.hoteles.viewmodel.HotelesViewModelFactory
import com.example.proyectobaserecicler.ui.hoteles.views.dialog.DialogDeleteHotel
import com.example.proyectobaserecicler.ui.hoteles.views.dialog.DialogEditHotel
import com.example.proyectobaserecicler.ui.hoteles.views.dialog.DialogNewHotel

/*
Vista de la pantalla de hoteles. Con MVVM, el Fragment sólo:
1.- Pinta lo que le dice el ViewModel (observando sus LiveData).
2.- Avisa al ViewModel de lo que hace el usuario (o abre los diálogos, que también son vista).
No guarda la lista ni decide nada sobre los datos: eso lo hace el ViewModel.
 */
class HotelesFragment : Fragment() {
    lateinit var binding : FragmentHotelesBinding
    private lateinit var adapterHotel: AdapterHotel
    private lateinit var layoutManager: LinearLayoutManager

    /*
    Obtenemos el ViewModel por delegación con viewModels().
    - Su dueño es este Fragment: sobrevive a las rotaciones mientras el Fragment exista.
    - Le pasamos la factoría porque el ViewModel recibe los casos de uso por constructor.
    Los diálogos recuperarán ESTA MISMA instancia (ViewModel compartido).
     */
    private val viewModel: HotelesViewModel by viewModels { HotelesViewModelFactory() }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentHotelesBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        init()
    }

    private fun init() {
        initRecyclerView()
        initOnClickListener()
        initObservers()
    }


    /*
    Dentro de la inicialización del RecyclerView, necesitamos el contexto del Activity para indicar
    al layoutManager cómo queremos que sea (LinearLayoutManager). Lo guardamos porque lo usaremos
    para hacer scroll con scrollToPositionWithOffset.
     */
    private fun initRecyclerView() {
        layoutManager = LinearLayoutManager(requireContext())
        binding.myRecyclerView.layoutManager = layoutManager

        adapterHotel = AdapterHotel(
            { pos ->
                delHotel(pos) //eliminará el hotel seleccionado
            },
            { pos ->
                updateHotel(pos) //actualizará el hotel seleccionado
            }
        )
        binding.myRecyclerView.adapter = adapterHotel
    }

    /*
    Método que asigna el listener al botón de añadir.
     */
    private fun initOnClickListener() {
        binding.btnAdd.setOnClickListener {
            addHotel()
        }
    }


    /*
    Observamos los LiveData del ViewModel.
    Usamos viewLifecycleOwner (y no this) porque la vista del Fragment puede destruirse
    y recrearse mientras el Fragment sigue vivo.
     */
    private fun initObservers() {

        //Cada vez que cambia la lista, se la pasamos al adaptador.
        viewModel.hotels.observe(viewLifecycleOwner) { listHotels ->
            /*
            submitList calcula las diferencias en segundo plano. El segundo parámetro es un callback
            que se ejecuta cuando la lista nueva ya está aplicada: es el momento seguro para hacer scroll.
             */
            adapterHotel.submitList(listHotels) {
                viewModel.scrollPosition.value?.let { pos ->
                    layoutManager.scrollToPositionWithOffset(pos, 20)
                    viewModel.onScrollDone()
                }
            }
        }

        //Si hay un mensaje, lo mostramos y avisamos al ViewModel para que no se repita.
        viewModel.message.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.onMessageShown()
            }
        }
    }


    /*
    Abre el diálogo para añadir un nuevo hotel.
    Usamos childFragmentManager: así el diálogo es hijo de este Fragment y puede recuperar
    el mismo ViewModel con requireParentFragment().
     */
    private fun addHotel() {
        Toast.makeText(requireContext(), "Añadiremos un nuevo hotel", Toast.LENGTH_LONG).show()
        DialogNewHotel().show(childFragmentManager, "Añadimos un nuevo hotel")
    }

    /*
    Abre el diálogo para editar el hotel de esa posición.
     */
    private fun updateHotel(pos: Int) {
        val hotel = viewModel.getHotel(pos) ?: return
        DialogEditHotel.newInstance(pos, hotel).show(childFragmentManager, "Editamos un hotel")
    }

    /*
    Abre el diálogo para confirmar el borrado del hotel de esa posición.
     */
    private fun delHotel(pos: Int) {
        val hotel = viewModel.getHotel(pos) ?: return
        DialogDeleteHotel.newInstance(pos, hotel.name)
            .show(childFragmentManager, "Borraremos el hotel de posición $pos")
    }
}
