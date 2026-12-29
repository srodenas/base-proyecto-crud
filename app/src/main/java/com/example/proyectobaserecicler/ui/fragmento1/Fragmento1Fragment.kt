package com.example.proyectobaserecicler.ui.fragmento1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.proyectobaserecicler.databinding.FragmentFragmento1Binding

/*
Fragmento sin funcionalidad: un TextView centrado. Nos sirve para probar la navegación.
Lo abre el NavHostFragment (content_ppal.xml) cuando navegamos a su destino en nav_graph.xml.
 */
class Fragmento1Fragment : Fragment() {
    lateinit var binding: FragmentFragmento1Binding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentFragmento1Binding.inflate(inflater, container, false)
        return binding.root
    }
}
