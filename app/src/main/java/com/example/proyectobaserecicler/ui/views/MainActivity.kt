package com.example.proyectobaserecicler.ui.views

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectobaserecicler.databinding.ActivityMainBinding
import com.example.proyectobaserecicler.ui.controler.Controller

class MainActivity : AppCompatActivity() {
    lateinit var binding : ActivityMainBinding
    lateinit var controller: Controller

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        /*
        Inflamos tanto la vista, como creamos el binding.
         */
        binding = ActivityMainBinding.inflate(layoutInflater)  //tenemos que inflar una vista nueva asociada al Activity.
        setContentView(binding.main)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        init()
    }

    private fun init() {
        initRecyclerView()
        controller = Controller(this)
        controller.setAdapter()

    }



    private fun initRecyclerView() {
        binding.myRecyclerView.layoutManager = LinearLayoutManager(this)
    }
}