package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.fakes.FakeHotelRepository
import com.example.proyectobaserecicler.fakes.TestHotels
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/*
Tests del caso de uso AddHotelUseCase: el hotel nuevo se añade AL FINAL de la lista.
 */
class AddHotelUseCaseTest {

    @Test
    fun anade_el_hotel_al_final_de_la_lista() = runTest {
        //Preparar
        val repository = FakeHotelRepository(TestHotels.initialList)
        val addHotel = AddHotelUseCase(repository)

        //Actuar
        addHotel(TestHotels.hotelC)

        //Comprobar: ahora hay 3 hoteles y el último es el nuevo.
        val hotels = repository.getHotels()
        assertEquals(3, hotels.size)
        assertEquals(TestHotels.hotelC, hotels.last())
    }
}
