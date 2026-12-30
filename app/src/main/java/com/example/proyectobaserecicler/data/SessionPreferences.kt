package com.example.proyectobaserecicler.data

import android.content.Context
import androidx.core.content.edit
import com.example.proyectobaserecicler.domain.models.User

/*
Guarda la sesión del usuario con SharedPreferences. Es la ÚNICA clase de la app que las conoce.

1.- ¿Qué es SharedPreferences? Un fichero XML privado de la app con pares clave-valor. No se borra al
    cerrar la app, por eso al volver a abrirla sabemos si había una sesión iniciada.
2.- ¿Qué guardamos? Sólo los datos que mostramos del usuario. La CONTRASEÑA NUNCA: el fichero no
    está cifrado.
3.- ¿Cómo sabemos si hay sesión? Si hay un email guardado, la hay. No necesitamos otro booleano, que
    además podría contradecir a los datos.
4.- Usamos un fichero sólo para la sesión ("sesion"). Así, en el logout podemos vaciarlo entero con
    clear() sin borrar otras preferencias que tengamos en el futuro (tema, idioma...).
5.- Ese fichero está excluido de las copias de seguridad de Android (backup_rules.xml y
    data_extraction_rules.xml). Si no, la sesión podría aparecer abierta en otro móvil.
6.- commit = true: escribe en el disco y espera a que termine. Podemos esperar porque el repositorio
    nos llama desde un hilo de fondo. Por defecto se usa apply(), que escribe en segundo plano.
 */
class SessionPreferences(context: Context) {

    companion object {
        private const val FILE_NAME = "sesion"  //si lo cambias, cámbialo también en los xml del backup
        private const val KEY_NAME = "name"
        private const val KEY_EMAIL = "email"
        private const val KEY_IMAGE = "image"
    }

    //MODE_PRIVATE: sólo nuestra app puede leer el fichero.
    private val preferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun saveUser(user: User) {
        preferences.edit(commit = true) {
            putString(KEY_NAME, user.name)
            putString(KEY_EMAIL, user.email)
            putString(KEY_IMAGE, user.image)
        }
    }

    //Devuelve el usuario guardado, o null si no hay sesión.
    fun getUser(): User? {
        val email = preferences.getString(KEY_EMAIL, null) ?: return null
        return User(
            name = preferences.getString(KEY_NAME, null) ?: "",
            email = email,
            image = preferences.getString(KEY_IMAGE, null) ?: ""
        )
    }

    fun clear() {
        preferences.edit(commit = true) { clear() }
    }
}
