package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.fakes.FakeHotelRepository
import com.example.proyectobaserecicler.fakes.TestHotels
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/*
Tests del caso de uso DeleteHotelUseCase: elimina el hotel de una posición.
 */
class DeleteHotelUseCaseTest {

    @Test
    fun elimina_el_hotel_de_esa_posicion() = runTest {
        //Preparar
        val repository = FakeHotelRepository(TestHotels.initialList)
        val deleteHotel = DeleteHotelUseCase(repository)

        //Actuar: borramos la posición 0 (Hotel A).
        deleteHotel(0)

        //Comprobar: queda un único hotel, el B, que ha pasado a la posición 0.
        val hotels = repository.getHotels()
        assertEquals(listOf(TestHotels.hotelB), hotels)
    }
}
