package com.marlon.mycajerovirtual

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marlon.mycajerovirtual.ui.theme.MyCajeroVirtualTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme{
                MyCajero()
            }

        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCajero(){
    var pagina by remember { mutableStateOf("Inicio") }
    val ctx = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    var saldo by remember { mutableStateOf(1000.0) }
    val transacciones = remember { mutableStateListOf<String>() }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {Text("My Cajero virtual")},
                actions = {
                    IconButton(onClick = {expanded = true}) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded =false }
                    ) {
                        DropdownMenuItem(
                            text = {Text("Inicio")},
                            onClick = {
                                pagina = "Inicio"
                                expanded = false
                                Toast.makeText(ctx,"inicio", Toast.LENGTH_SHORT).show()
                            }
                        )
                        DropdownMenuItem(
                            text = {Text("Operaciones")},
                            onClick = {
                                pagina = "Operaciones"
                                expanded = false
                                Toast.makeText(ctx,"Operaciones", Toast.LENGTH_SHORT).show()
                            }
                        )
                        DropdownMenuItem(
                            text = {Text("Historial")},
                            onClick = {
                                pagina  = "Historial"
                                expanded = false
                                Toast.makeText(ctx,"Historial", Toast.LENGTH_SHORT).show()
                            }
                        )
                        DropdownMenuItem(
                            text = {Text("Acerca de")},
                            onClick = {
                                pagina = "Acerca de"
                                expanded = false
                                Toast.makeText(ctx,"Acerca de", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            )
        }
    ){ innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)){
            when(pagina){
                "Inicio" ->PantallaInicio(saldo, onNavigate = {pagina = it})
                "Operaciones" ->PantallaOperaciones(saldo, onSaldoChange ={saldo = it},transacciones)
                "Historial" ->PantallaHistorial(transacciones)
                "Acerca de" ->PantallaAcercaDe()
            }
        }
    }
}
@Composable
fun PantallaInicio(saldo: Double, onNavigate: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Saldo actual:", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("S/. %.2f".format(saldo), fontSize = 28.sp, color = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = { onNavigate("Operaciones") }, modifier = Modifier.fillMaxWidth()) {
            Text("Operaciones")
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { onNavigate("Historial") }, modifier = Modifier.fillMaxWidth()) {
            Text("Ver Historial")
        }
    }
}

@Composable
fun PantallaOperaciones(
    saldo: Double,
    onSaldoChange: (Double) -> Unit,
    transacciones: MutableList<String>
) {
    var monto by remember { mutableStateOf("") }
    val ctx = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("Operaciones", fontWeight = FontWeight.Bold, fontSize = 22.sp)

        // Campo de texto
        OutlinedTextField(
            value = monto,
            onValueChange = { monto = it },
            label = { Text("Monto (S/.)") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    val cantidad = monto.toDoubleOrNull()
                    if (cantidad == null || cantidad <= 0) {
                        Toast.makeText(ctx, "Monto inválido", Toast.LENGTH_SHORT).show()
                    } else if (cantidad > saldo) {
                        Toast.makeText(ctx, "Saldo insuficiente", Toast.LENGTH_SHORT).show()
                    } else {
                        onSaldoChange(saldo - cantidad)
                        transacciones.add("Retiro: S/. %.2f".format(cantidad))
                        Toast.makeText(ctx, "Retiro exitoso", Toast.LENGTH_SHORT).show()
                    }
                    monto = ""
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Retirar")
            }

            Button(
                onClick = {
                    val cantidad = monto.toDoubleOrNull()
                    if (cantidad == null || cantidad <= 0) {
                        Toast.makeText(ctx, "Monto inválido", Toast.LENGTH_SHORT).show()
                    } else {
                        onSaldoChange(saldo + cantidad)
                        transacciones.add("Depósito: S/. %.2f".format(cantidad))
                        Toast.makeText(ctx, "Depósito exitoso", Toast.LENGTH_SHORT).show()
                    }
                    monto = ""
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Depositar")
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Saldo actual: S/. %.2f".format(saldo), fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PantallaHistorial(transacciones: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("Historial de Transacciones", fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Spacer(Modifier.height(16.dp))
        if (transacciones.isEmpty()) {
            Text("No hay transacciones registradas.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(transacciones) { trans ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Text(
                            text = trans,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaAcercaDe() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Mi Cajero Virtual", fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text("Marlon Livia Rojas")
            }
        }
    }
}