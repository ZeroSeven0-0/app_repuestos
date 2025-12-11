package com.example.prueban2

// --- SECCIÓN DE IMPORTS CORREGIDA ---
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.prueban2.ui.theme.PruebaN2Theme

class CrearSucursalActivity : ComponentActivity() {

    private val almacenViewModel: AlmacenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PruebaN2Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PantallaCrearSucursal(
                        onGuardarSucursal = { sucursal ->
                            almacenViewModel.agregarSucursal(sucursal)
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
fun PantallaCrearSucursal(onGuardarSucursal: (Sucursal) -> Unit) {
    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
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
            text = stringResource(id = R.string.titulo_nueva_sucursal),
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = codigo,
            onValueChange = { codigo = it },
            label = { Text(stringResource(id = R.string.label_codigo_sucursal)) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text(stringResource(id = R.string.label_nombre_sucursal)) },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = direccion,
            onValueChange = { direccion = it },
            label = { Text(stringResource(id = R.string.label_direccion_sucursal)) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (codigo.isNotBlank() && nombre.isNotBlank() && direccion.isNotBlank()) {
                    val nuevaSucursal = Sucursal(
                        codigo = codigo,
                        nombre = nombre,
                        direccion = direccion
                    )
                    onGuardarSucursal(nuevaSucursal)
                } else {
                    Toast.makeText(contexto, errorMsg, Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            Text(stringResource(id = R.string.boton_guardar_sucursal))
        }
    }
}
