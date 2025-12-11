package com.example.prueban2

import androidx.lifecycle.ViewModel

/**
 * ViewModel para gestionar los datos de la aplicación (repuestos y sucursales).
 * Los datos dentro de un ViewModel sobreviven a cambios de configuración como la rotación de pantalla.
 */
class AlmacenViewModel : ViewModel() {

    // Se usan listas mutables privadas para controlar el acceso desde fuera de la clase.
    private val _repuestos: MutableList<Repuesto> = mutableListOf()
    private val _sucursales: MutableList<Sucursal> = mutableListOf()

    // Se exponen copias de solo lectura para que la UI pueda observar los datos sin modificarlos directamente.
    val repuestos: List<Repuesto> get() = _repuestos.toList()
    val sucursales: List<Sucursal> get() = _sucursales.toList()

    /**
     * Agrega un nuevo repuesto a la lista global.
     */
    fun agregarRepuesto(repuesto: Repuesto) {
        _repuestos.add(repuesto)
    }

    /**
     * Agrega una nueva sucursal a la lista global.
     */
    fun agregarSucursal(sucursal: Sucursal) {
        _sucursales.add(sucursal)
    }

    /**
     * Busca una sucursal por su código.
     * @param codigoSucursal El código de la sucursal a buscar. * @return La instancia de la Sucursal si se encuentra, o null.
     */
    fun buscarSucursalPorCodigo(codigoSucursal: String): Sucursal? {
        return _sucursales.find { it.codigo == codigoSucursal }
    }

    /**
     * Clase de datos para empaquetar el resultado de una búsqueda.
     * Nos dirá qué repuesto se encontró, en qué sucursal y con qué stock.
     */
    data class ResultadoBusqueda(
        val sucursal: Sucursal,
        val repuestoEncontrado: Repuesto
    )

    /**
     * Busca un repuesto por serie o descripción (nombre) en todas las sucursales.
     * @param query El texto a buscar (puede ser serie o parte de la descripción).
     * @return Una lista de objetos ResultadoBusqueda con todas las coincidencias.
     */
    fun buscarRepuestoEnSucursales(query: String): List<ResultadoBusqueda> {
        val resultados = mutableListOf<ResultadoBusqueda>()
        // Si la búsqueda está vacía, no retornamos nada.
        if (query.isBlank()) {
            return resultados
        }

        // Iteramos sobre cada sucursal en nuestra lista
        _sucursales.forEach { sucursal ->
            // Para cada sucursal, buscamos en su lista de repuestos
            val repuestosEncontrados = sucursal.obtenerRepuestos().filter { repuesto ->
                // Comparamos la serie (ignorando mayúsculas/minúsculas)
                repuesto.serie.equals(query, ignoreCase = true) ||
                        // Comprobamos si la descripción contiene el texto de búsqueda (ignorando mayúsculas/minúsculas)
                        repuesto.descripcion.contains(query, ignoreCase = true)
            }

            // Para cada repuesto que coincidió, creamos un ResultadoBusqueda y lo añadimos a la lista
            repuestosEncontrados.forEach { repuesto ->
                resultados.add(ResultadoBusqueda(sucursal = sucursal, repuestoEncontrado = repuesto))
            }
        }
        return resultados
    }

}
