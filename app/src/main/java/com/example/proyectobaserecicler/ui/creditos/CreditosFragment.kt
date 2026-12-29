package com.example.proyectobaserecicler.ui.creditos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.proyectobaserecicler.databinding.FragmentCreditosBinding

/*
Pantalla de créditos: sólo muestra información del proyecto (todo está en el layout).
Lo abre el NavHostFragment (content_ppal.xml) cuando navegamos a su destino en nav_graph.xml.
 */
class CreditosFragment : Fragment() {
    lateinit var binding: FragmentCreditosBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentCreditosBinding.inflate(inflater, container, false)
        return binding.root
    }
}
