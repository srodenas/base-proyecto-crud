package com.example.proyectobaserecicler.domain.usecases

import com.example.proyectobaserecicler.fakes.FakeHotelRepository
import com.example.proyectobaserecicler.fakes.TestHotels
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/*
Tests del caso de uso GetHotelsUseCase.
Estructura de cada test (patrón Given / When / Then, o "Preparar / Actuar / Comprobar"):
  1.- Preparar: creamos el repositorio falso con los datos que queremos.
  2.- Actuar: ejecutamos el caso de uso.
  3.- Comprobar: con assertEquals / assertTrue verificamos el resultado.
Los casos de uso son suspend, así que el test se ejecuta dentro de runTest { ... },
que crea una corrutina de prueba.
 */
class GetHotelsUseCaseTest {

    @Test
    fun devuelve_todos_los_hoteles_del_repositorio() = runTest {
        //Preparar
        val getHotels = GetHotelsUseCase(FakeHotelRepository(TestHotels.initialList))

        //Actuar
        val result = getHotels()

        //Comprobar
        assertEquals(TestHotels.initialList, result)
    }

    @Test
    fun devuelve_lista_vacia_si_no_hay_hoteles() = runTest {
        val getHotels = GetHotelsUseCase(FakeHotelRepository())

        val result = getHotels()

        assertTrue(result.isEmpty())
    }
}
