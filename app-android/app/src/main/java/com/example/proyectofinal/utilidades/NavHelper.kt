package com.example.proyectofinal.utilidades

import android.app.Activity
import android.content.Intent
import com.example.proyectofinal.actividades.EstadisticasActivity
import com.example.proyectofinal.actividades.FavoritosActivity
import com.example.proyectofinal.actividades.HistorialActivity
import com.example.proyectofinal.actividades.MenuActivity
import com.example.proyectofinal.actividades.PerfilResumenActivity
import com.example.proyectofinal.R
import com.google.android.material.bottomnavigation.BottomNavigationView

object NavHelper {

    fun setupBottomNav(activity: Activity, itemIdActual: Int) {
        val bottomNav = activity.findViewById<BottomNavigationView>(R.id.bottomNav)
            ?: return
        bottomNav.selectedItemId = itemIdActual
        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == itemIdActual) {
                return@setOnItemSelectedListener true
            }
            val destino = when (item.itemId) {
                R.id.nav_inicio -> MenuActivity::class.java
                R.id.nav_favoritos -> FavoritosActivity::class.java
                R.id.nav_historial -> HistorialActivity::class.java
                R.id.nav_estadisticas -> EstadisticasActivity::class.java
                R.id.nav_perfil -> PerfilResumenActivity::class.java
                else -> return@setOnItemSelectedListener false
            }
            activity.startActivity(Intent(activity, destino))
            activity.overridePendingTransition(0, 0)
            // No cerramos la actividad si vamos a Perfil (es pantalla completa,
            // el usuario debe poder volver aquí al terminar).
            if (item.itemId != R.id.nav_perfil) {
                activity.finish()
            }
            true
        }
    }
}