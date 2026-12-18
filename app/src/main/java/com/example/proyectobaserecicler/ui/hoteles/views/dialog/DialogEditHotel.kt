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
import com.example.proyectobaserecicler.domain.models.ArgumentsHotel
import com.example.proyectobaserecicler.domain.models.Hotel
import com.example.proyectobaserecicler.ui.hoteles.viewmodel.HotelesViewModel
import com.example.proyectobaserecicler.ui.hoteles.viewmodel.HotelesViewModelFactory

/*
Diálogo para editar un hotel. Reutiliza el layout dialog_new_hotel.xml.
1.- Los datos del hotel y su posición le llegan por un Bundle (arguments), que Android
    conserva aunque se rote la pantalla.
2.- Al aceptar, avisa directamente al ViewModel compartido.
 */
class DialogEditHotel : DialogFragment() {

    companion object {
        /*
        Forma recomendada de crear un DialogFragment con datos: un método newInstance que
        prepara el Bundle. El constructor se queda vacío, como exige Android.
         */
        fun newInstance(position: Int, hotelToUpdate: Hotel): DialogEditHotel {
            val args = Bundle().apply {
                putInt(ArgumentsHotel.ARGUMENT_POSITION, position)
                putString(ArgumentsHotel.ARGUMENT_NAME, hotelToUpdate.name)
                putString(ArgumentsHotel.ARGUMENT_CITY, hotelToUpdate.city)
                putString(ArgumentsHotel.ARGUMENT_PROVINCE, hotelToUpdate.province)
                putString(ArgumentsHotel.ARGUMENT_PHONE, hotelToUpdate.phone)
                putString(ArgumentsHotel.ARGUMENT_IMAGE, hotelToUpdate.image)
            }
            return DialogEditHotel().apply { arguments = args }
        }
    }

    //ViewModel compartido con el Fragment padre (HotelesFragment).
    private val viewModel: HotelesViewModel by viewModels(
        ownerProducer = { requireParentFragment() },
        factoryProducer = { HotelesViewModelFactory() }
    )


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {

        val builder = AlertDialog.Builder(requireContext())

        // Get the layout inflater
        val inflater = requireActivity().layoutInflater

        // Inflate and set the layout for the dialog
        val viewDialogEditHotel =
            inflater.inflate(R.layout.dialog_new_hotel, null)

        setValuesIntoDialog(viewDialogEditHotel, arguments)

        builder.setView(viewDialogEditHotel)

            // Add action buttons
            .setPositiveButton("Aceptar") { dialog, id ->

                val updateHotel = recoverDataLayout(viewDialogEditHotel)

                if (
                    updateHotel.name.isEmpty() ||
                    updateHotel.city.isEmpty() ||
                    updateHotel.province.isEmpty() ||
                    updateHotel.phone.isEmpty()
                ) {
                    Toast.makeText(
                        requireContext(),
                        "Algún campo está vacío",
                        Toast.LENGTH_LONG
                    ).show()

                    dialog.cancel()

                } else {
                    val position = requireArguments().getInt(ArgumentsHotel.ARGUMENT_POSITION)
                    viewModel.editHotel(position, updateHotel)  //avisamos al ViewModel
                }
            }

            .setNegativeButton("Cancelar") { dialog, id ->
                dialog.cancel()
            }

        return builder.create()
    }

    /*
    Seteamos los datos a mostrar en el Dialogo, para poder editarlos.
     */
    private fun setValuesIntoDialog(viewDialogEditHotel: View, arguments: Bundle?) {

            val binding = DialogNewHotelBinding.bind(viewDialogEditHotel)
            if (arguments != null) {
                binding.txtViewName.setText(arguments.getString(ArgumentsHotel.ARGUMENT_NAME))
                binding.txtViewCity.setText(arguments.getString(ArgumentsHotel.ARGUMENT_CITY))
                binding.txtViewProvence.setText(arguments.getString(ArgumentsHotel.ARGUMENT_PROVINCE))
                binding.txtViewPhone.setText(arguments.getString(ArgumentsHotel.ARGUMENT_PHONE))
                binding.txtViewUrlImage.setText(arguments.getString(ArgumentsHotel.ARGUMENT_IMAGE))
            }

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
