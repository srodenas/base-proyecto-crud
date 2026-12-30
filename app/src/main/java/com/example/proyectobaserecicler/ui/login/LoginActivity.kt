package com.example.proyectobaserecicler.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.example.proyectobaserecicler.databinding.ActivityLoginBinding
import com.example.proyectobaserecicler.ui.MainActivity
import com.example.proyectobaserecicler.ui.login.viewmodel.LoginState
import com.example.proyectobaserecicler.ui.login.viewmodel.LoginViewModel
import com.example.proyectobaserecicler.ui.login.viewmodel.LoginViewModelFactory

/*
Pantalla de login. Es la primera de la app (tiene el intent-filter LAUNCHER en el Manifest).
1.- Si ya había una sesión abierta, pasa directamente a MainActivity.
2.- Si no, muestra el formulario, y sólo pasa a MainActivity cuando los datos son correctos.
 */
class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels { LoginViewModelFactory(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //Hueco para las barras del sistema y también para el teclado (ime), que si no taparía el botón.
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        //Comprobamos el logueo.
        binding.btnLogin.setOnClickListener { login() }

        //La tecla "hecho" del teclado (imeOptions="actionDone") hace lo mismo que el botón Entrar.
        binding.etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) login()
            false  //false: dejamos que el sistema siga con lo suyo, que es cerrar el teclado
        }
        initObservers()
    }

    //En un Activity observamos con this: su vista vive lo mismo que él (ver HotelesFragment).
    private fun initObservers() {
        viewModel.state.observe(this) { state ->

            //Mientras miramos si hay sesión no enseñamos el formulario: si no, se vería un parpadeo.
            if (state == LoginState.Form || state == LoginState.Loading) {
                binding.formLogin.isVisible = true
            } else {
                binding.formLogin.isVisible = false
            }
            //Forma abreviada, equivalente al if/else anterior:
            //binding.formLogin.isVisible = state == LoginState.Form || state == LoginState.Loading

            //Mostramos el progressbar siempre y cuando el estado esté en loading.
            binding.progressLogin.isVisible = state == LoginState.Loading

            //El botón sólo está activo en Form. En Loading se desactiva, para que no se pulse dos veces.
            binding.btnLogin.isEnabled = state == LoginState.Form

            //Si el estado es LoggedIn, vamos a MainActivity.
            if (state == LoginState.LoggedIn) goToMain()
        }


        viewModel.message.observe(this) { message ->
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                viewModel.onMessageShown()
            }
        }
    }

    /*
    Como en los diálogos de hoteles, la vista comprueba que no haya campos vacíos.
    Si los datos son correctos o no, lo decide el repositorio.
     */
    private fun login() {
        val email = binding.etEmail.text.toString().trim()  //trim: el teclado suele añadir un espacio al final
        val password = binding.etPassword.text.toString()   //sin trim: un espacio puede ser parte de la contraseña

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Tienes que rellenar el email y la contraseña", Toast.LENGTH_LONG).show()
        } else {
            viewModel.login(email, password)
        }
    }

    /*
    1.- No pasamos el usuario en el Intent: ya está guardado en la sesión, y MainActivity lo lee de
        allí. Así sólo hay un sitio con los datos del usuario.
    2.- finish(): quitamos el login de la pila. Si no, al pulsar "atrás" en MainActivity volveríamos
        al login con la sesión ya iniciada.

    ¿Cómo recupera MainActivity los datos del usuario logueado? Con el MISMO caso de uso que ya hemos
    usado en el login: GetUserUseCase (no confundir con LoginUseCase, que valida el email y la
    contraseña). Lee la sesión guardada en SharedPreferences y devuelve el User, o null si no hay sesión.
    Lo reutilizamos en dos sitios, y cada uno hace algo distinto con el resultado:
    - LoginViewModel (init): sólo mira si es null o no. Si hay usuario, publica LoggedIn y entramos
      directamente. Si no, publica Form y mostramos el formulario.
    - MainViewModel (init): utiliza sus datos. Publica el User, y MainActivity pinta su nombre y su email
      en la cabecera del Drawer. Si fuera null, volveríamos al login.
    Ésta es la ventaja de los casos de uso: la acción "obtener el usuario de la sesión" se escribe una
    sola vez y la puede usar cualquier ViewModel, sin saber de dónde salen los datos.
     */
    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
