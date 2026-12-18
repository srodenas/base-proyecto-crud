package com.example.proyectobaserecicler.ui.hoteles.views.dialog
import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.example.proyectobaserecicler.R
import com.example.proyectobaserecicler.databinding.DialogNewHotelBinding
import com.example.proyectobaserecicler.domain.models.Hotel
import com.example.proyectobaserecicler.ui.hoteles.viewmodel.HotelesViewModel
import com.example.proyectobaserecicler.ui.hoteles.viewmodel.HotelesViewModelFactory

/*
Diálogo para añadir un hotel nuevo.
Ya no recibe una lambda por constructor (se perdería al rotar la pantalla, porque Android
recrea los DialogFragment usando el constructor vacío). En su lugar, habla directamente
con el ViewModel compartido.
 */
class DialogNewHotel : DialogFragment() {

    /*
    ViewModel compartido: con ownerProducer = requireParentFragment() le decimos que el dueño
    es el Fragment padre (HotelesFragment), así obtenemos SU MISMA instancia del ViewModel.
    Para ello, el padre debe abrir el diálogo con childFragmentManager.
     */
    private val viewModel: HotelesViewModel by viewModels(
        ownerProducer = { requireParentFragment() },
        factoryProducer = { HotelesViewModelFactory() }
    )


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val inflater = requireActivity().layoutInflater

        val viewDialogNewHotel =
            inflater.inflate(R.layout.dialog_new_hotel, null)

        builder
            .setView(viewDialogNewHotel)
            .setPositiveButton("Añadir") { dialog, id ->

                val newHotel = recoverDataLayout(viewDialogNewHotel)
                if (
                    newHotel.name.isEmpty() ||
                    newHotel.city.isEmpty() ||
                    newHotel.province.isEmpty() ||
                    newHotel.phone.isEmpty()
                ) {
                    Toast.makeText(
                        requireContext(),
                        "Algún campo está vacío",
                        Toast.LENGTH_LONG
                    ).show()

                    dialog.cancel()

                } else {
                    viewModel.addHotel(newHotel)  //avisamos al ViewModel
                }
            }

            .setNegativeButton("Cancelar") { dialog, id ->
                dialog.cancel()
            }

        return builder.create()
    }


    private fun recoverDataLayout(view: View): Hotel {
        val binding = DialogNewHotelBinding.bind(view)
        return Hotel(
            binding.txtViewName.text.toString(),
            binding.txtViewCity.text.toString(),
            binding.txtViewProvence.text.toString(),
            binding.txtViewPhone.text.toString(),
            binding.txtViewUrlImage.text.toString()
        )
    }
}
