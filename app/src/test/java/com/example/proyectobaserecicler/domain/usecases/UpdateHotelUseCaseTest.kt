package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.fakes.FakeHotelRepository
import com.example.proyectobaserecicler.fakes.TestHotels
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/*
Tests del caso de uso UpdateHotelUseCase: sustituye el hotel de una posición sin mover los demás.
 */
class UpdateHotelUseCaseTest {

    @Test
    fun sustituye_el_hotel_de_esa_posicion() = runTest {
        //Preparar: editaremos el hotel de la posición 0 (Hotel A).
        val repository = FakeHotelRepository(TestHotels.initialList)
        val updateHotel = UpdateHotelUseCase(repository)
        val edited = TestHotels.hotelA.copy(phone = "999 99 99 99")  //copy(): Hotel es inmutable

        //Actuar
        updateHotel(0, edited)

        //Comprobar: mismo tamaño, posición 0 cambiada y posición 1 intacta.
        val hotels = repository.getHotels()
        assertEquals(2, hotels.size)
        assertEquals(edited, hotels[0])
        assertEquals(TestHotels.hotelB, hotels[1])
    }
}
