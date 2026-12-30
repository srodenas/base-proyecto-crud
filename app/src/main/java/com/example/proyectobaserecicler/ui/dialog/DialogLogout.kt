package com.example.proyectobaserecicler.ui.dialog

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import com.example.proyectobaserecicler.R
import com.example.proyectobaserecicler.ui.viewmodel.MainViewModel
import com.example.proyectobaserecicler.ui.viewmodel.MainViewModelFactory

/*
Diálogo de confirmación del logout (opción "Cerrar sesión" del Drawer).
Es un DialogFragment, como el resto de diálogos del proyecto: así sobrevive a la rotación.

El diálogo NO borra la sesión ni navega: sólo avisa al ViewModel. Él borra los datos y MainActivity,
que está observando, vuelve al login.
 */
class DialogLogout : DialogFragment() {

    //activityViewModels: es el MISMO ViewModel que tiene MainActivity, no uno nuevo.
    private val viewModel: MainViewModel by activityViewModels { MainViewModelFactory(requireContext()) }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(R.string.logout_title)
            .setMessage(R.string.logout_message)
            .setIcon(R.drawable.ic_logout_24)

            .setPositiveButton(R.string.logout_yes) { dialog, id ->
                viewModel.logout()
            }

            .setNegativeButton(R.string.logout_no) { dialog, id ->
                dialog.dismiss()
            }

        return builder.create()
    }
}
