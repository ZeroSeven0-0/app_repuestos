package com.example.prueban2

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

class CrearRepuestoActivity : ComponentActivity() {

    private val almacenViewModel: AlmacenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PruebaN2Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PantallaCrearRepuesto(
                        onGuardarRepuesto = { repuesto ->
                            almacenViewModel.agregarRepuesto(repuesto)
                            finish()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCrearRepuesto(onGuardarRepuesto: (Repuesto) -> Unit) {
    var id by remember { mutableStateOf("") }
    var serie by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    val contexto = LocalContext.current
    val errorMsg = stringResource(id = R.string.error_campos_incompletos)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(id = R.string.titulo_nuevo_repuesto),
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = id,
            onValueChange = { id = it },
            label = { Text(stringResource(id = R.string.label_id_repuesto)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = serie,
            onValueChange = { serie = it },
            label = { Text(stringResource(id = R.string.label_serie)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text(stringResource(id = R.string.label_descripcion)) },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = stock,
            onValueChange = { stock = it },
            label = { Text(stringResource(id = R.string.label_stock_inicial)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val idInt = id.toIntOrNull()
                val stockInt = stock.toIntOrNull()
                if (idInt != null && stockInt != null && serie.isNotBlank() && descripcion.isNotBlank()) {
                    val nuevoRepuesto = Repuesto(
                        id = idInt,
                        serie = serie,
                        descripcion = descripcion,
                        stock = stockInt
                    )
                    onGuardarRepuesto(nuevoRepuesto)
                } else {
                    Toast.makeText(contexto, errorMsg, Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            Text(stringResource(id = R.string.boton_guardar_repuesto))
        }
    }
}
