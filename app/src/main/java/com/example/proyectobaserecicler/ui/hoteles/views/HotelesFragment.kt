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
import com.example.proyectobaserecicler.ui.hoteles.viewmodel.HotelChange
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
    private lateinit var  adapterHotel: AdapterHotel
    private lateinit var layoutManager: LinearLayoutManager

    /*
    Obtenemos el ViewModel por delegación con viewModels().
    - Su dueño es este Fragment: sobrevive a las rotaciones mientras el Fragment exista.
    - Los diálogos recuperarán ESTA MISMA instancia (ViewModel compartido).

    ¿Por qué le pasamos { HotelesViewModelFactory() }?
    1.- Nosotros NUNCA hacemos HotelesViewModel(...) directamente. Si lo hiciéramos, cada vez que se
        recrea el Fragment (p.ej. al rotar) tendríamos un ViewModel nuevo y perderíamos el estado, y
        los diálogos tampoco podrían compartirlo. Es Android quien lo crea y lo guarda en un almacén
        (ViewModelStore) asociado a su dueño, para devolver siempre la misma instancia.
    2.- Para crearlo, Android usa por defecto una factoría que sólo sabe llamar a un constructor VACÍO.
        Nuestro ViewModel recibe 4 casos de uso por constructor, así que sin una factoría propia la app
        fallaría al arrancar ("Cannot create an instance of class HotelesViewModel").
    3.- HotelesViewModelFactory le enseña a Android CÓMO construirlo: crea el Dao, el repositorio y los
        casos de uso, y se los pasa al ViewModel (inyección de dependencias manual).
    4.- Las llaves { } indican que es una lambda (el parámetro factoryProducer de viewModels): la
        factoría sólo se usa cuando el ViewModel todavía no existe. Si ya existe en el almacén
        (por ejemplo, después de una rotación), Android devuelve el que tenía y la factoría no hace nada.
    5.- Además, by viewModels es perezoso (lazy): el ViewModel no se crea hasta la primera vez que
        usamos la variable viewModel.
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

        adapterHotel = AdapterHotel(  //creo el adapter y me lo guardo en una propiedad
            mutableListOf(),  //empieza vacío: la lista le llegará desde el ViewModel (observer de hotels)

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
     */
    private fun initObservers() {

        /*
        ¿Por qué observe(viewLifecycleOwner) y no observe(this)?
        Un Fragment tiene DOS ciclos de vida que no duran lo mismo:

          Fragment (this):  onCreate ───────────────────────────────────────── onDestroy
          Su vista:              onCreateView ── onDestroyView   onCreateView ── onDestroyView
                                      (vista 1)                       (vista 2)

        El objeto Fragment puede seguir vivo aunque su vista se destruya (p.ej. al navegar a otro
        Fragment con replace + addToBackStack y volver atrás). Al volver, Android reutiliza el
        mismo Fragment y vuelve a llamar a onViewCreated, creando una vista nueva.

        Si usáramos this, el observador sólo se quitaría al destruirse el FRAGMENT, así que:
        1.- Al volver a ejecutarse onViewCreated se registraría un SEGUNDO observador sin quitar
            el primero: cada cambio se procesaría dos veces (p.ej. el Toast saldría repetido).
        2.- El observador viejo seguiría apuntando al adaptador y al layoutManager de la vista
            antigua, que ya no se ve: fuga de memoria y trabajo inútil.

        Con viewLifecycleOwner, el LiveData quita el observador AUTOMÁTICAMENTE en onDestroyView,
        así que siempre hay un único observador por vista.

        Nota: ahora que tenemos Navigation (Drawer, BottomNavigation y menú de la Toolbar) esto
        pasa de verdad: al ir a otro destino (p.ej. Fragmento 1), el NavController destruye la
        vista de HotelesFragment pero deja el Fragment en la pila. Al volver, se ejecuta otra vez
        onViewCreated. Con this, tendríamos observadores duplicados (Android Lint avisa con la regla
        FragmentLiveDataObserve). En un Activity no existe esta diferencia, porque su vista vive
        lo mismo que ella: allí sí se usa this.
         */

        //Cada vez que cambia la lista, se la pasamos al adaptador y le notificamos el cambio.
        viewModel.hotels.observe(viewLifecycleOwner) { listHotels ->
            /*
            1.- El ViewModel no toca nada del adaptador (no debe hacerlo: en MVVM no puede conocer a la vista).
                Sólo publica la lista nueva y, en hotelChange, QUÉ ha cambiado y en qué posición.

            2.- Aquí, en la vista, actualizamos la lista del adaptador y lanzamos el notify que
                corresponda, igual que hacía antes el Controller. También hacemos el scroll.

            3.- Al terminar, avisamos al ViewModel para que ponga el cambio a null. Recordamos que un
                LiveData guarda su último valor indefinidamente (es el estado): si no lo borráramos,
                al rotar o en el siguiente cambio se volvería a aplicar el cambio antiguo.
             */
            adapterHotel.listHotel = listHotels.toMutableList()

            when (val change = viewModel.hotelChange.value) {
                is HotelChange.Inserted -> {
                    adapterHotel.notifyItemInserted(change.position) //notificamos.
                    layoutManager.scrollToPositionWithOffset(change.position, 20)
                }
                is HotelChange.Updated -> {
                    adapterHotel.notifyItemRemoved(change.position)  //Notificamos sólo a esa posición
                    adapterHotel.notifyItemInserted(change.position)
                    layoutManager.scrollToPositionWithOffset(change.position, 20)
                }
                is HotelChange.Removed -> {
                    adapterHotel.notifyItemRemoved(change.position)  //Notificamos sólo a esa posición
                }
                null -> {
                    //Carga inicial o rotación: no hay un cambio concreto, pintamos la lista entera.
                    adapterHotel.notifyDataSetChanged()
                }
            }
            viewModel.onHotelChangeDone()
        }

        //Si hay un mensaje, lo mostramos y avisamos al ViewModel para que no se repita.
        //También con viewLifecycleOwner, por el mismo motivo explicado arriba.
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
