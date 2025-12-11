package com.example.prueban2

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.prueban2.ui.theme.PruebaN2Theme

class IngresarProductoActivity : ComponentActivity() {

    private val almacenViewModel: AlmacenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repuestos = getSerializableExtra<ArrayList<Repuesto>>("LISTA_REPUESTOS") ?: listOf()
        val sucursales = getSerializableExtra<ArrayList<Sucursal>>("LISTA_SUCURSALES") ?: listOf()

        setContent {
            PruebaN2Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PantallaIngresarProducto(
                        repuestosDisponibles = repuestos,
                        sucursalesDisponibles = sucursales,
                        viewModel = almacenViewModel,
                        onBackPressed = { finish() }
                    )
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
fun PantallaIngresarProducto(
    repuestosDisponibles: List<Repuesto>,
    sucursalesDisponibles: List<Sucursal>,
    viewModel: AlmacenViewModel,
    onBackPressed: () -> Unit
) {
    val contexto = LocalContext.current
    var sucursalSeleccionada by remember { mutableStateOf<Sucursal?>(null) }
    var repuestoSeleccionado by remember { mutableStateOf<Repuesto?>(null) }
    var cantidad by remember { mutableStateOf("") }
    var sucursalMenuAbierto by remember { mutableStateOf(false) }
    var repuestoMenuAbierto by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(id = R.string.titulo_ingresar_stock),
            style = MaterialTheme.typography.headlineMedium
        )

        ExposedDropdownMenuBox(
            expanded = sucursalMenuAbierto,
            onExpandedChange = { sucursalMenuAbierto = !sucursalMenuAbierto }
        ) {
            OutlinedTextField(
                value = sucursalSeleccionada?.nombre ?: stringResource(id = R.string.label_seleccionar_sucursal),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(id = R.string.label_sucursal)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sucursalMenuAbierto) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = sucursalMenuAbierto,
                onDismissRequest = { sucursalMenuAbierto = false }
            ) {
                sucursalesDisponibles.forEach { sucursal ->
                    DropdownMenuItem(
                        text = { Text(sucursal.nombre) },
                        onClick = {
                            sucursalSeleccionada = sucursal
                            sucursalMenuAbierto = false
                        }
                    )
                }
            }
        }

        ExposedDropdownMenuBox(
            expanded = repuestoMenuAbierto,
            onExpandedChange = { repuestoMenuAbierto = !repuestoMenuAbierto }
        ) {
            OutlinedTextField(
                value = repuestoSeleccionado?.descripcion ?: stringResource(id = R.string.label_seleccionar_repuesto),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(id = R.string.label_repuesto)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = repuestoMenuAbierto) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = repuestoMenuAbierto,
                onDismissRequest = { repuestoMenuAbierto = false }
            ) {
                repuestosDisponibles.forEach { repuesto ->
                    DropdownMenuItem(
                        text = { Text("${repuesto.descripcion} (Serie: ${repuesto.serie})") },
                        onClick = {
                            repuestoSeleccionado = repuesto
                            repuestoMenuAbierto = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = cantidad,
            onValueChange = { cantidad = it },
            label = { Text(stringResource(id = R.string.label_cantidad_ingresar)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    val stockQty = cantidad.toIntOrNull()
                    if (sucursalSeleccionada != null && repuestoSeleccionado != null && stockQty != null && stockQty > 0) {
                        val sucursalAActualizar = viewModel.buscarSucursalPorCodigo(sucursalSeleccionada!!.codigo)
                        sucursalAActualizar?.agregarOActualizarRepuesto(
                            Repuesto(
                                id = repuestoSeleccionado!!.id,
                                serie = repuestoSeleccionado!!.serie,
                                descripcion = repuestoSeleccionado!!.descripcion,
                                stock = stockQty
                            )
                        )
                        mostrarToast(contexto, contexto.getString(R.string.toast_stock_actualizado))
                        onBackPressed()
                    } else {
                        mostrarToast(contexto, contexto.getString(R.string.error_campos_incompletos))
                    }
                }
            ) {
                Text(stringResource(id = R.string.boton_agregar_actualizar))
            }

            Button(
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                onClick = {
                    if (sucursalSeleccionada != null && repuestoSeleccionado != null) {
                        val sucursalAActualizar = viewModel.buscarSucursalPorCodigo(sucursalSeleccionada!!.codigo)
                        val eliminado = sucursalAActualizar?.eliminarRepuesto(repuestoSeleccionado!!.serie)
                        if (eliminado == true) {
                            mostrarToast(contexto, contexto.getString(R.string.toast_repuesto_eliminado))
                            onBackPressed()
                        } else {
                            mostrarToast(contexto, contexto.getString(R.string.toast_repuesto_no_encontrado))
                        }
                    } else {
                        mostrarToast(contexto, contexto.getString(R.string.toast_seleccionar_todo))
                    }
                }
            ) {
                Text(stringResource(id = R.string.boton_eliminar_repuesto))
            }
        }
    }
}
private fun mostrarToast(contexto: Context, mensaje: String) {
    Toast.makeText(contexto, mensaje, Toast.LENGTH_SHORT).show()
}
