package com.example.prueban2

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.prueban2.ui.theme.PruebaN2Theme


class MainActivity : ComponentActivity() {

    // El ViewModel debe obtenerse a nivel de la Actividad.
    private val almacenViewModel: AlmacenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PruebaN2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // 2. CORRECCIÓN: Pasamos el ViewModel a nuestra función Composable.
                    MenuPrincipalBotones(almacenViewModel = almacenViewModel)
                }
            }
        }
    }
}

// En MainActivity.kt

@Composable
fun MenuPrincipalBotones(almacenViewModel: AlmacenViewModel) {
    val contexto = LocalContext.current

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(24.dp),

    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Top)
    ) {
        // Botón 1 Crear Repuesto
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val intent = Intent(contexto, CrearRepuestoActivity::class.java)
                contexto.startActivity(intent)
            }
        ) {
            // Usamos stringResource para obtener el texto del archivo strings.xml
            Text(stringResource(id = R.string.crear_repuesto))
        }

        //Botón 2 Crear Sucursal
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val intent = Intent(contexto, CrearSucursalActivity::class.java)
                contexto.startActivity(intent)
            }
        ) {
            Text(stringResource(id = R.string.crear_sucursal))
        }

        //  Botón 3 Ingresar Producto a Sucursal
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val intent = Intent(contexto, IngresarProductoActivity::class.java)
                intent.putExtra("LISTA_REPUESTOS", ArrayList(almacenViewModel.repuestos))
                intent.putExtra("LISTA_SUCURSALES", ArrayList(almacenViewModel.sucursales))
                contexto.startActivity(intent)
            }
        ) {
            Text(stringResource(id = R.string.ingresar_producto))
        }

        // Botón 4 Buscar Stock de Repuesto
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val intent = Intent(contexto, BuscarStockActivity::class.java)
                intent.putExtra("LISTA_SUCURSALES", ArrayList(almacenViewModel.sucursales))
                contexto.startActivity(intent)
            }
        ) {
            Text(stringResource(id = R.string.buscar_stock))
        }
    }
}


//Función de Previsualización para ver el diseño en Android Studio sin ejecutar la app.

@Preview(showBackground = true)
@Composable
fun MenuPrincipalPreview() {
    // Para que el Preview funcione sin errores, necesitamos un ViewModel "falso".
    // Esto no afecta a la app real.
    val fakeViewModel = AlmacenViewModel()
    PruebaN2Theme {
        MenuPrincipalBotones(almacenViewModel = fakeViewModel)
    }
}
