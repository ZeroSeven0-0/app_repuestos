package com.example.prueban2

import java.io.Serializable


 //Implementa Serializable para poder pasar objetos de esta clase entre Activities.
data class Repuesto(
    val id: Int,
    val serie: String,
    val descripcion: String,
    var stock: Int // Se usa 'var' para que el stock pueda ser modificado.
) : Serializable


class Sucursal(
    val codigo: String,
    val nombre: String,
    val direccion: String
) : Serializable {

    // Lista privada de repuestos para encapsular la lógica.
    private val _repuestos: MutableList<Repuesto> = mutableListOf()

    fun agregarOActualizarRepuesto(repuesto: Repuesto) {
        val repuestoExistente = _repuestos.find { it.serie == repuesto.serie }
        if (repuestoExistente != null) {
            // Si el repuesto ya está en la lista, suma el stock.
            repuestoExistente.stock += repuesto.stock
        } else {
            // Si es un repuesto nuevo, lo agrega a la lista.
            _repuestos.add(repuesto)
        }
    }


    fun eliminarRepuesto(serieRepuesto: String): Boolean {
        return _repuestos.removeAll { it.serie == serieRepuesto }
    }


    fun reducirStock(serieRepuesto: String, cantidadAReducir: Int) {
        val repuestoExistente = _repuestos.find { it.serie == serieRepuesto }
        repuestoExistente?.let {
            it.stock -= cantidadAReducir
            if (it.stock <= 0) {
                eliminarRepuesto(it.serie)
            }
        }
    }


    fun obtenerRepuestos(): List<Repuesto> {
        return _repuestos.toList()
    }
}


object Almacen {
    val repuestos: MutableList<Repuesto> = mutableListOf()
    val sucursales: MutableList<Sucursal> = mutableListOf()
}
