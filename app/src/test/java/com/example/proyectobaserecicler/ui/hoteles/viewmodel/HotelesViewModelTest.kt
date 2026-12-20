package com.example.proyectobaserecicler.ui.hoteles.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.example.proyectobaserecicler.domain.models.Hotel
import com.example.proyectobaserecicler.domain.usecases.AddHotelUseCase
import com.example.proyectobaserecicler.domain.usecases.DeleteHotelUseCase
import com.example.proyectobaserecicler.domain.usecases.GetHotelsUseCase
import com.example.proyectobaserecicler.domain.usecases.UpdateHotelUseCase
import com.example.proyectobaserecicler.fakes.FakeHotelRepository
import com.example.proyectobaserecicler.fakes.MainDispatcherRule
import com.example.proyectobaserecicler.fakes.TestHotels
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/*
Tests del HotelesViewModel.
Comprobamos lo que el ViewModel PUBLICA en sus LiveData (hotels, hotelChange, message),
que es justo lo que la vista observa.

Piezas necesarias:
1.- InstantTaskExecutorRule: hace que los LiveData publiquen sus valores al instante y en el mismo
    hilo del test. Sin ella, LiveData intentaría usar el hilo principal de Android y fallaría.
2.- MainDispatcherRule: sustituye Dispatchers.Main (el de viewModelScope) por uno de pruebas.
3.- runTest + advanceUntilIdle(): las corrutinas del ViewModel quedan en cola y advanceUntilIdle()
    las ejecuta hasta el final. Si hubiera un delay, lo "saltaría" con tiempo virtual: el test no espera.
4.- Inyectamos un FakeHotelRepository a través de los casos de uso: es posible porque el ViewModel
    recibe sus dependencias por constructor (lo que montaba la factoría a mano).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HotelesViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    //Crea el ViewModel con un repositorio falso, igual que hace HotelesViewModelFactory con el real.
    private fun createViewModel(repository: FakeHotelRepository) = HotelesViewModel(
        GetHotelsUseCase(repository),
        AddHotelUseCase(repository),
        UpdateHotelUseCase(repository),
        DeleteHotelUseCase(repository)
    )


    @Test
    fun al_crearse_carga_los_hoteles_en_el_init() = runTest {
        val viewModel = createViewModel(FakeHotelRepository(TestHotels.initialList))

        //La corrutina del init está en cola: todavía no hay lista.
        assertNull(viewModel.hotels.value)

        advanceUntilIdle()  //ejecutamos la carga

        assertEquals(TestHotels.initialList, viewModel.hotels.value)
        assertNull(viewModel.hotelChange.value)  //carga inicial: no hay cambio concreto
    }

    @Test
    fun addHotel_publica_la_lista_nueva_y_el_cambio_Inserted() = runTest {
        val viewModel = createViewModel(FakeHotelRepository(TestHotels.initialList))
        advanceUntilIdle()

        viewModel.addHotel(TestHotels.hotelC)
        advanceUntilIdle()

        assertEquals(TestHotels.initialList + TestHotels.hotelC, viewModel.hotels.value)
        assertEquals(HotelChange.Inserted(2), viewModel.hotelChange.value)  //última posición
    }

    @Test
    fun editHotel_publica_la_lista_nueva_y_el_cambio_Updated() = runTest {
        val viewModel = createViewModel(FakeHotelRepository(TestHotels.initialList))
        advanceUntilIdle()
        val edited = TestHotels.hotelB.copy(city = "Santander")

        viewModel.editHotel(1, edited)
        advanceUntilIdle()

        assertEquals(listOf(TestHotels.hotelA, edited), viewModel.hotels.value)
        assertEquals(HotelChange.Updated(1), viewModel.hotelChange.value)
    }

    @Test
    fun deleteHotel_publica_la_lista_nueva_el_cambio_Removed_y_el_mensaje() = runTest {
        val viewModel = createViewModel(FakeHotelRepository(TestHotels.initialList))
        advanceUntilIdle()

        viewModel.deleteHotel(0)
        advanceUntilIdle()

        assertEquals(listOf(TestHotels.hotelB), viewModel.hotels.value)
        assertEquals(HotelChange.Removed(0), viewModel.hotelChange.value)
        assertEquals("Pueblo borrado", viewModel.message.value)
    }

    /*
    Este test comprueba el ORDEN del que depende el Fragment: cuando llega la lista nueva,
    hotelChange ya debe tener el cambio. Simulamos al Fragment con observeForever: anotamos
    qué valor tenía hotelChange en el momento exacto en que llegó la lista.
     */
    @Test
    fun cuando_llega_la_lista_nueva_hotelChange_ya_esta_publicado() = runTest {
        val viewModel = createViewModel(FakeHotelRepository(TestHotels.initialList))
        advanceUntilIdle()

        var changeSeenByObserver: HotelChange? = null
        val observer = Observer<List<Hotel>> {
            changeSeenByObserver = viewModel.hotelChange.value
        }
        viewModel.hotels.observeForever(observer)  //observa sin necesitar un ciclo de vida

        viewModel.deleteHotel(1)
        advanceUntilIdle()

        assertEquals(HotelChange.Removed(1), changeSeenByObserver)
        viewModel.hotels.removeObserver(observer)  //observeForever no se quita solo: lo quitamos
    }

    @Test
    fun onHotelChangeDone_y_onMessageShown_ponen_los_eventos_a_null() = runTest {
        val viewModel = createViewModel(FakeHotelRepository(TestHotels.initialList))
        advanceUntilIdle()
        viewModel.deleteHotel(0)
        advanceUntilIdle()

        viewModel.onHotelChangeDone()
        viewModel.onMessageShown()

        assertNull(viewModel.hotelChange.value)
        assertNull(viewModel.message.value)
    }

    @Test
    fun getHotel_devuelve_el_hotel_o_null_si_la_posicion_no_existe() = runTest {
        val viewModel = createViewModel(FakeHotelRepository(TestHotels.initialList))
        advanceUntilIdle()

        assertEquals(TestHotels.hotelB, viewModel.getHotel(1))
        assertNull(viewModel.getHotel(5))
    }
}
