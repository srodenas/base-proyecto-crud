package com.example.proyectobaserecicler.ui.hoteles.views.dialog

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.example.proyectobaserecicler.domain.models.ArgumentsHotel
import com.example.proyectobaserecicler.ui.hoteles.viewmodel.HotelesViewModel
import com.example.proyectobaserecicler.ui.hoteles.viewmodel.HotelesViewModelFactory


/*
Diálogo para el borrado de un hotel.
Recibe la posición y el nombre por Bundle (arguments) y, al confirmar, avisa
directamente al ViewModel compartido.
 */
class DialogDeleteHotel : DialogFragment() {

    companion object {
        fun newInstance(position: Int, name: String): DialogDeleteHotel {
            val args = Bundle().apply {
                putInt(ArgumentsHotel.ARGUMENT_POSITION, position)
                putString(ArgumentsHotel.ARGUMENT_NAME, name)
            }
            return DialogDeleteHotel().apply { arguments = args }
        }
    }

    //ViewModel compartido con el Fragment padre (HotelesFragment).
    private val viewModel: HotelesViewModel by viewModels(
        ownerProducer = { requireParentFragment() },
        factoryProducer = { HotelesViewModelFactory() }
    )

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val pos = requireArguments().getInt(ArgumentsHotel.ARGUMENT_POSITION)
        val name = requireArguments().getString(ArgumentsHotel.ARGUMENT_NAME)

        val builder = AlertDialog.Builder(requireContext())
        builder.setMessage("¿Deseas borrar el alojamiento $name?")

            .setPositiveButton("Sí") { dialog, id ->
                viewModel.deleteHotel(pos)  //avisamos al ViewModel
            }

            .setNegativeButton("No") { dialog, id ->
                dialog.dismiss()
            }

        return builder.create()
    }
}
