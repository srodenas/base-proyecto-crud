package com.example.proyectobaserecicler.ui.hoteles.views

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectobaserecicler.databinding.FragmentHotelesBinding
import com.example.proyectobaserecicler.ui.hoteles.controller.Controller

class HotelesFragment : Fragment() {
    lateinit var controller: Controller
    lateinit var binding : FragmentHotelesBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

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
        controller = Controller(this)
        controller.setAdapter()

    }



    private fun initRecyclerView() {
        binding.myRecyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

}