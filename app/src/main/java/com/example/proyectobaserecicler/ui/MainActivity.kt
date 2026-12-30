package com.example.proyectobaserecicler.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.onNavDestinationSelected
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.bumptech.glide.Glide
import com.example.proyectobaserecicler.R
import com.example.proyectobaserecicler.databinding.ActivityMainBinding
import com.example.proyectobaserecicler.databinding.NavHeaderBinding
import com.example.proyectobaserecicler.domain.models.User
import com.example.proyectobaserecicler.ui.dialog.DialogLogout
import com.example.proyectobaserecicler.ui.login.LoginActivity
import com.example.proyectobaserecicler.ui.viewmodel.MainViewModel
import com.example.proyectobaserecicler.ui.viewmodel.MainViewModelFactory

/*
El Activity es ahora el "marco" de la app: Toolbar arriba, Drawer a la izquierda, BottomNavigation
abajo y, en medio, el NavHostFragment que va cambiando de Fragment (hoteles, créditos, 1 y 2).

La navegación la hace la librería Navigation:
1.- nav_graph.xml declara los destinos.
2.- El NavController (del NavHostFragment) es quien navega entre ellos.
3.- NavigationUI conecta el NavController con la Toolbar, el Drawer y el BottomNavigation. Como los
    ids de los items de los menús son los mismos que los de los destinos, no hace falta un when con
    cada opción: NavigationUI navega al destino con el id del item pulsado y marca el item activo.
 */
class MainActivity : AppCompatActivity() {
    lateinit var binding : ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration

    //ViewModel de la sesión (usuario y logout). Lo comparte con DialogLogout.
    private val viewModel: MainViewModel by viewModels { MainViewModelFactory(this) }

    /*
    BOTÓN "ATRÁS" CON EL DRAWER ABIERTO: queremos que cierre el Drawer, no que salga de la pantalla.
    Necesitamos tres piezas: el callback (qué hacer), el listener del Drawer (cuándo hacerlo) y el
    registro en el onBackPressedDispatcher (para que nos avisen de la pulsación).

    1.- EL CALLBACK (este objeto). OnBackPressedCallback es una clase abstracta, así que necesitamos
        una clase que herede de ella e implemente handleOnBackPressed(). Con "object : Clase(...)"
        hacemos las dos cosas a la vez: declaramos una clase anónima y creamos su única instancia.
          - handleOnBackPressed() es el método que se ejecuta al pulsar "atrás". El nuestro cierra
            el Drawer.
          - Sólo se ejecuta si su atributo isEnabled vale true. El false del constructor es el valor
            inicial de isEnabled: empieza desactivado porque el Drawer empieza cerrado.
          - Si isEnabled vale false, la pulsación NO se pierde: nuestro callback se salta y la
            atiende otro. En nuestra app, el del NavController, que vuelve al destino anterior. Si
            tampoco hay destino anterior, actúa el sistema y se sale de la app.

    2.- EL LISTENER DEL DRAWER (addDrawerListener, en initDrawer). El callback no sabe si el Drawer
        está abierto o cerrado. El DrawerListener nos avisa, y ahí cambiamos isEnabled:
          - onDrawerOpened (se ha abierto)  -> isEnabled = true:  "atrás" cierra el Drawer.
          - onDrawerClosed (se ha cerrado)  -> isEnabled = false: "atrás" vuelve a lo normal.

    3.- EL REGISTRO (onBackPressedDispatcher.addCallback, en initDrawer). Crear el callback no basta:
        hay que registrarlo en el onBackPressedDispatcher, el objeto del Activity que recibe la
        pulsación de "atrás" y la reparte. Le pasamos dos parámetros:
          - this: el Activity, como dueño del ciclo de vida (LifecycleOwner). El callback sólo se
            tiene en cuenta mientras el Activity está al menos en STARTED, y se elimina solo cuando
            se destruye.
          - closeDrawerCallback: este mismo objeto. No es un segundo callback: es el mismo al que el
            DrawerListener le cambia isEnabled.
        En el dispatcher puede haber varios callbacks (el NavController también registra el suyo).
        En cada pulsación se ejecuta sólo UNO: el último añadido que esté activo.

    Resumen: abrir Drawer -> isEnabled = true -> pulsar "atrás" -> handleOnBackPressed() ->
    closeDrawer -> onDrawerClosed -> isEnabled = false.
     */
    private val closeDrawerCallback = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() {
            binding.main.closeDrawer(GravityCompat.START)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        /*
        Inflamos tanto la vista, como creamos el binding.
         */
        binding = ActivityMainBinding.inflate(layoutInflater)  //tenemos que inflar una vista nueva asociada al Activity.
        setContentView(binding.main)
        /*
        Dejamos hueco para las barras del sistema. El padding NO se lo ponemos al DrawerLayout: al
        colocar a sus hijos lo ignora, y la Toolbar quedaría debajo de la barra de estado. Se lo
        ponemos a sus dos hijos: el contenido principal y el Drawer.
        Devolvemos CONSUMED: si no, el BottomNavigationView y el NavigationView volverían a sumar
        ese mismo hueco por su cuenta.
         */
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.appBarLayoutDrawer.root.setPadding(
                systemBars.left, systemBars.top, systemBars.right, systemBars.bottom
            )
            //El Drawer está pegado a la izquierda: no necesita el hueco de la derecha.
            binding.navView.setPadding(systemBars.left, systemBars.top, 0, systemBars.bottom)
            WindowInsetsCompat.CONSUMED
        }
        init()
    }

    private fun init() {
        initNavController()
        initToolbar()
        initDrawer()
        initBottomNavigation()
        initSession()
    }


    /*
    Obtenemos el NavController a partir del NavHostFragment de content_ppal.xml.
    Con FragmentContainerView hay que hacerlo así (findFragmentById): findNavController(R.id...)
    en onCreate fallaría porque el NavHostFragment todavía no ha creado su vista.
     */
    private fun initNavController() {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
    }


    /*
    La Toolbar de app_bar_layout_drawer.xml pasa a ser la ActionBar del Activity.
    1.- AppBarConfiguration recibe los destinos de PRIMER NIVEL: en ellos la Toolbar muestra el botón
        hamburguesa (abre el Drawer) en lugar de la flecha "atrás". Le pasamos también el DrawerLayout.
    2.- setupActionBarWithNavController pone como título el android:label del destino actual.
     */
    private fun initToolbar() {
        setSupportActionBar(binding.appBarLayoutDrawer.toolbar)
        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.hotelesFragment,
                R.id.creditosFragment,
                R.id.fragmento1Fragment,
                R.id.fragmento2Fragment
            ),
            binding.main  //el DrawerLayout
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
    }

    /*
    Se ejecuta al pulsar el icono de la IZQUIERDA de la Toolbar. setupActionBarWithNavController sólo
    dibuja el icono (hamburguesa o flecha); lo que ocurre al pulsarlo lo decidimos aquí.

    1.- navController.navigateUp(appBarConfiguration) mira en qué destino estamos:
          - Destino de PRIMER NIVEL (los del setOf de initToolbar): el icono es la hamburguesa y abre
            el Drawer. Sabe cuál es porque se lo pasamos al AppBarConfiguration (binding.main).
          - Destino SECUNDARIO (cualquier otro): el icono es la flecha y vuelve al destino anterior.
        Ahora mismo nuestros cuatro destinos son de primer nivel, así que siempre vemos la
        hamburguesa. La flecha aparecerá cuando añadamos, por ejemplo, un detalle del hotel.

    2.- Devuelve true si ha podido gestionar la pulsación. Con el operador ||, si la parte izquierda
        es true, la derecha (super) ni siquiera se ejecuta.

    3.- super.onSupportNavigateUp() NO es obligatorio: en nuestra app todo lo gestiona el
        NavController. Se suele poner como alternativa por si él devuelve false. En ese caso actúa el
        comportamiento por defecto de AppCompatActivity: ir al Activity padre, si lo hemos declarado
        en el Manifest (parentActivityName). Nosotros no tenemos, así que devolvería false sin más.

    Ojo: esta flecha NO es el botón "atrás" del sistema. Ése no pasa por aquí, sino por el
    onBackPressedDispatcher (ver closeDrawerCallback).
     */
    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }


    /*
    Menú de opciones de la Toolbar (los tres puntos): toolbar_menu.xml.
     */
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    //Como los ids de las opciones son los de los destinos, onNavDestinationSelected navega por nosotros.
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return item.onNavDestinationSelected(navController) || super.onOptionsItemSelected(item)
    }


    /*
    Drawer (NavigationView).

    1.- QUÉ HACE setupWithNavController(navController). Hace dos cosas de manera automática, y cada
        una con un listener DISTINTO:
          a) NAVEGAR: pone un listener de clicks en el NavigationView. Al pulsar un item, navega al
             destino que tiene su mismo id (y cierra el Drawer).
          b) MARCAR EL ITEM: pone un listener en el NavController, que avisa cada vez que ha cambiado
             el destino. Entonces marca en el Drawer el item de ese destino. Como escucha al
             NavController y no a los clicks, también funciona si navegamos desde el
             BottomNavigation, desde el menú de la Toolbar o con el botón "atrás".

    2.- EL PROBLEMA: el logout NO es un destino. No hay ningún Fragment con el id logout en
        nav_graph.xml, así que el listener automático (a) no sabría qué hacer con él: no navegaría a
        ningún sitio y tampoco llamaría a nuestra función logout().

    3.- LA SOLUCIÓN: ponemos nuestro propio listener con setNavigationItemSelectedListener. El
        NavigationView sólo guarda UN listener de clicks, así que el nuestro SUSTITUYE al (a):
          - Por eso hay que ponerlo DESPUÉS de setupWithNavController. Al revés, sería el automático
            el que sustituiría al nuestro.
          - Perdemos todo lo que hacía (a), y ahora nos toca hacerlo a mano: cerrar el Drawer y navegar.
          - NO perdemos (b): es otro listener, está en el NavController y no lo hemos tocado. Por eso
            el item del destino actual se sigue marcando solo.

    4.- Dentro de nuestro listener hay dos casos:
          - Se pulsa logout: ejecutamos nuestra función logout().
          - Se pulsa cualquier otro item: es un destino, y navegamos de manera explícita con
            NavigationUI.onNavDestinationSelected(item, navController).

    Ojo: NavigationUI NO es el Drawer. El Drawer es el NavigationView (binding.navView), que sólo
    muestra las opciones. NavigationUI es un objeto de la librería Navigation con funciones de ayuda
    para conectar los menús con el NavController. onNavDestinationSelected busca el destino con el
    mismo id que el item y le pide al NavController que navegue: quien navega es el NavController.
    Es la misma función que usaba por dentro el listener (a).

    5.- Botón "atrás" con el Drawer abierto: debe cerrarlo. Aquí registramos el callback y el
        listener del Drawer. Está todo explicado en closeDrawerCallback, al principio de la clase.
     */
    private fun initDrawer() {
        //Automático: (a) navegar al pulsar y (b) marcar el item del destino actual.
        binding.navView.setupWithNavController(navController)

        //Nuestro listener sustituye sólo a (a). El marcado (b) sigue siendo automático.
        binding.navView.setNavigationItemSelectedListener { item ->
            binding.main.closeDrawer(GravityCompat.START)  //antes lo cerraba (a)
            if (item.itemId == R.id.logout) {
                logout()  //no es un destino: ejecutamos nuestra función
                false     //false: el item de logout no se queda marcado
            } else {
                //Es un destino: navegamos a mano. Devuelve true si ha podido navegar.
                NavigationUI.onNavDestinationSelected(item, navController)
            }
        }

        //Registramos el callback del botón "atrás", asociado al ciclo de vida del Activity (this).
        onBackPressedDispatcher.addCallback(this, closeDrawerCallback)

        //Activamos o desactivamos ese callback según se abra o se cierre el Drawer.

        binding.main.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerOpened(drawerView: View) {
                closeDrawerCallback.isEnabled = true
            }

            override fun onDrawerClosed(drawerView: View) {
                closeDrawerCallback.isEnabled = false
            }
        })
    }

    /*
    Si rotamos con el Drawer abierto, el DrawerLayout se restaura abierto pero NO llama a
    onDrawerOpened. Por eso, una vez restaurado (super), activamos el callback a mano.
     */
    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        closeDrawerCallback.isEnabled = binding.main.isDrawerOpen(GravityCompat.START)
    }


    /*
    BottomNavigationView (bottom_navigation.xml). Es la raíz del layout incluido, por eso usamos .root.
    Con setupWithNavController navega al pulsar y marca el item del destino actual.
     */
    private fun initBottomNavigation() {
        binding.appBarLayoutDrawer.bottomNavigation.root.setupWithNavController(navController)
    }


    /*
    Cabecera del Drawer (nav_header.xml). No es un include: el NavigationView la infla por su cuenta,
    por eso la recuperamos con getHeaderView(0) y le hacemos bind para tener su ViewBinding.
    Mostramos los datos del usuario que ha iniciado sesión. Si no tiene foto, se queda el icono que
    ya trae el layout.
     */
    private fun renderHeader(user: User) {
        val headerBinding = NavHeaderBinding.bind(binding.navView.getHeaderView(0))
        headerBinding.tvUserName.text = user.name
        headerBinding.tvUserEmail.text = user.email
        if (user.image.isNotEmpty()) {
            Glide.with(this).load(user.image).into(headerBinding.ivUser)
        }
    }


    /*
    Observamos la sesión:
    1.- user: cuando el ViewModel ha leído el usuario guardado, pintamos la cabecera del Drawer.
    2.- sessionClosed: cuando ya no hay sesión, volvemos al login.
     */
    private fun initSession() {
        viewModel.user.observe(this) { user -> renderHeader(user) }
        viewModel.sessionClosed.observe(this) { closed -> if (closed) goToLogin() }
    }

    /*
    Volvemos al login vaciando la pila de Activities:
    - FLAG_ACTIVITY_CLEAR_TASK: destruye todos los Activities que hubiera (éste incluido).
    - FLAG_ACTIVITY_NEW_TASK: obligatorio para poder usar el anterior.
    Así, al pulsar "atrás" en el login se sale de la app, y nunca se vuelve a una pantalla con la
    sesión ya cerrada.
     */
    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }


    /*
    Muestra el diálogo de confirmación del logout. Si se confirma, él avisa al ViewModel.
     */
    private fun logout() {
        DialogLogout().show(supportFragmentManager, "Cerramos la sesión")
    }
}
