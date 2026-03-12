package com.example.sicenetcliente

import android.content.ContentValues
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Collections.emptyList



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    ClienteApp()
                }
            }
        }
    }
}

@Composable
fun ClienteApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val contentResolver = context.contentResolver

    // Las URIs exactas que definimos en tu otra app
    val uriCarga = Uri.parse("content://com.example.sicenet.provider/carga")
    val uriKardex = Uri.parse("content://com.example.sicenet.provider/kardex")

    var resultados by remember { mutableStateOf<List<String>>(emptyList()) }
    var mensaje by remember { mutableStateOf("Esperando consulta...") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Cliente Content Provider", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6AB023))
        Spacer(modifier = Modifier.height(16.dp))

        // --- PRUEBA DE LECTURA (READ_DATA) ---
        Button(
            onClick = {
                try {
                    val cursor = contentResolver.query(uriCarga, null, null, null, null)
                    val lista = mutableListOf<String>()

                    cursor?.use {
                        val colMateria = it.getColumnIndex("materia")
                        val colDocente = it.getColumnIndex("docente")

                        while (it.moveToNext()) {
                            val materia = if (colMateria != -1) it.getString(colMateria) else "Desconocida"
                            val docente = if (colDocente != -1) it.getString(colDocente) else "Desconocido"
                            lista.add("Materia: $materia\nDocente: $docente")
                        }
                    }
                    resultados = lista
                    mensaje = if (lista.isEmpty()) "Consulta exitosa, pero la tabla está vacía. Abre la app original y sincroniza tu carga primero." else "Carga leída exitosamente."
                } catch (e: SecurityException) {
                    mensaje = "Error de Seguridad: No tienes permiso READ_DATA."
                } catch (e: Exception) {
                    mensaje = "Error: ${e.message}"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Leer Carga Académica")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                try {
                    val cursor = contentResolver.query(uriKardex, null, null, null, null)
                    val lista = mutableListOf<String>()

                    cursor?.use {
                        val colMateria = it.getColumnIndex("materia")
                        val colCalif = it.getColumnIndex("calif")

                        while (it.moveToNext()) {
                            val materia = if (colMateria != -1) it.getString(colMateria) else "Desconocida"
                            val calif = if (colCalif != -1) it.getInt(colCalif) else 0
                            lista.add("Materia: $materia\nCalificación: $calif")
                        }
                    }
                    resultados = lista
                    mensaje = if (lista.isEmpty()) "Consulta exitosa, pero el Kardex está vacío. Sincroniza la app original." else "Kardex leído exitosamente."
                } catch (e: SecurityException) {
                    mensaje = "Error de Seguridad: No tienes permiso READ_DATA."
                } catch (e: Exception) {
                    mensaje = "Error: ${e.message}"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Leer Kardex")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- PRUEBA DE ESCRITURA (WRITE_DATA) ---
        Button(
            onClick = {
                try {
                    // Intentamos hacer un UPDATE dummy para probar si tenemos el permiso de escritura
                    val dummyValues = ContentValues().apply { put("materia", "PRUEBA") }
                    val rowsUpdated = contentResolver.update(uriCarga, dummyValues, null, null)
                    mensaje = "Prueba de Escritura exitosa. (Permiso concedido)"
                    resultados = emptyList()
                } catch (e: SecurityException) {
                    mensaje = "Error de Seguridad: No tienes permiso WRITE_DATA."
                } catch (e: Exception) {
                    mensaje = "Error: ${e.message}"
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
        ) {
            Text("Probar Permiso de Escritura")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ESTADO / MENSAJES
        Text(text = mensaje, fontWeight = FontWeight.Bold, color = if (mensaje.contains("Error")) Color.Red else Color.DarkGray)

        Spacer(modifier = Modifier.height(16.dp))

        // LISTA DE RESULTADOS
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(resultados) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFDFBF0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Text(text = item, modifier = Modifier.padding(16.dp), color = Color.Black)
                }
            }
        }
    }
}