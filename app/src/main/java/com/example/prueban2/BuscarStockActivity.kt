package com.example.prueban2

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.prueban2.ui.theme.PruebaN2Theme

class BuscarStockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sucursales = getSerializableExtra<ArrayList<Sucursal>>("LISTA_SUCURSALES") ?: listOf()

        setContent {
            PruebaN2Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PantallaBuscarStock(sucursales = sucursales)
                }
            }
        }
    }

    private inline fun <reified T : java.io.Serializable> getSerializableExtra(key: String): T? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(key, T::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getSerializableExtra(key) as? T
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaBuscarStock(sucursales: List<Sucursal>) {
    var textoBusqueda by remember { mutableStateOf("") }
    var resultados by remember { mutableStateOf<List<Pair<Sucursal, Repuesto>>>(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- TEXTOS ACTUALIZADOS ---
        Text(
            text = stringResource(id = R.string.titulo_buscar_stock),
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = textoBusqueda,
            onValueChange = { textoBusqueda = it },
            label = { Text(stringResource(id = R.string.label_buscar_por_serie_nombre)) },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val query = textoBusqueda.trim()
                if (query.isNotBlank()) {
                    val listaResultados = mutableListOf<Pair<Sucursal, Repuesto>>()
                    sucursales.forEach { sucursal ->
                        sucursal.obtenerRepuestos()
                            .filter { repuesto ->
                                repuesto.serie.equals(query, ignoreCase = true) ||
                                        repuesto.descripcion.contains(query, ignoreCase = true)
                            }
                            .forEach { repuestoEncontrado ->
                                listaResultados.add(sucursal to repuestoEncontrado)
                            }
                    }
                    resultados = listaResultados
                } else {
                    resultados = emptyList()
                }
            }
        ) {
            Text(stringResource(id = R.string.boton_buscar))
        }

        Divider(modifier = Modifier.padding(vertical = 8.dp))

        // --- TEXTOS ACTUALIZADOS ---
        if (resultados.isEmpty() && textoBusqueda.isNotBlank()) {
            Text(stringResource(id = R.string.texto_sin_resultados, textoBusqueda))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(resultados) { (sucursal, repuesto) ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        // --- TEXTOS ACTUALIZADOS ---
                        Text(
                            text = stringResource(
                                id = R.string.info_repuesto,
                                repuesto.descripcion,
                                repuesto.serie
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = stringResource(id = R.string.info_en_sucursal, sucursal.nombre))
                        Text(text = stringResource(id = R.string.info_direccion, sucursal.direccion))
                        Text(
                            text = stringResource(id = R.string.info_stock_disponible, repuesto.stock),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
