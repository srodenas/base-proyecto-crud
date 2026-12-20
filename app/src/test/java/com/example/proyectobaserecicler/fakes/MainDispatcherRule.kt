package com.example.proyectobaserecicler.fakes

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/*
Regla de JUnit que sustituye el hilo principal (Dispatchers.Main) en los tests.
1.- viewModelScope lanza sus corrutinas en Dispatchers.Main, el hilo principal de Android.
    Pero los tests unitarios se ejecutan en la JVM del ordenador, donde ese hilo NO existe:
    sin esta regla, el test fallaría al crear el ViewModel.
2.- Antes de cada test (starting) ponemos como "Main" un dispatcher de pruebas, y al terminar
    (finished) lo dejamos como estaba.
3.- StandardTestDispatcher NO ejecuta las corrutinas en cuanto se lanzan: se quedan en cola
    hasta que el test lo pide con advanceUntilIdle(). Así controlamos en qué momento ocurre cada cosa.
4.- Es una regla (TestWatcher) para no repetir este @Before / @After en cada clase de test.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
