package com.example.proyectobaserecicler.ui.dialog

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.example.proyectobaserecicler.R

/*
Diálogo de confirmación del logout (opción "Cerrar sesión" del Drawer).
Es un DialogFragment, como el resto de diálogos del proyecto: así sobrevive a la rotación.

Todavía no tenemos registro de usuarios, así que cerrar sesión sólo cierra la app (finish).
Cuando exista el login, aquí borraremos la sesión y volveremos a la pantalla de login.
 */
class DialogLogout : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(R.string.logout_title)
            .setMessage(R.string.logout_message)
            .setIcon(R.drawable.ic_logout_24)

            .setPositiveButton(R.string.logout_yes) { dialog, id ->
                requireActivity().finish()  //cerramos el Activity (y con él, la app)
            }

            .setNegativeButton(R.string.logout_no) { dialog, id ->
                dialog.dismiss()
            }

        return builder.create()
    }
}
