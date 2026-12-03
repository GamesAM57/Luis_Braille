package com.example.contadorbotones

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.contadorbotones.ui.theme.UT2_PY_Clase_MTheme

// Ciclos de vida
// Girar pantalla: onPause > onStop > onDestroy > onCreate > onStart > onResume
// Inicio y volver: onPause > onStop > onRestart > onStart > onResume
// Recientes, otra app y volver: onPause > onStop > onRestart > onStart > onResume
// Bloquear y desbloquear: onPause > onStop > onRestart > onStart > onResume
// Se destruye al girar la pantalla, tiene que re crearla desde cero entonces las variables remeber se ponen al valor incial
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        Log.d("Ciclo-Liam", "onCreate")
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UT2_PY_Clase_MTheme {
               PantallaContador()
            }
        }
    }
    override fun onStart(){
        Log.d("Ciclo-Liam", "onStart")
        super.onStart()
    }

    override fun onStop(){
        Log.d("Ciclo-Liam", "onStop")
        super.onStop()
    }

    override fun onPause(){
        Log.d("Ciclo-Liam", "onPause")
        super.onPause()
    }

    override fun onResume(){
        Log.d("Ciclo-Liam", "onResume")
        super.onResume()
    }

    override fun onDestroy(){
        Log.d("Ciclo-Liam", "onDestroy")
        super.onDestroy()
    }

    override fun onRestart(){
        Log.d("Ciclo-Liam", "onRestart")
        super.onRestart()
    }
}

@Composable
fun PantallaContador() {
    Log.d("Ciclo-Liam", "Se ejecuta el contador")
    var contSumar by rememberSaveable { mutableStateOf(0) }
    var contGlobal by rememberSaveable { mutableStateOf(0) }
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
        ) {
            Text(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                text = "Contador de Liam B.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                text = "$contSumar",
                color = if(contSumar<0) MaterialTheme.colorScheme.error else Color.Black,
                fontSize = 50.sp,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    colors = ButtonDefaults.buttonColors(),
                    onClick = {
                        contSumar --
                        contGlobal ++
                    }
                ) {
                    Text("Restar")
                }

                Button(
                    modifier = Modifier.padding(start = 5.dp),
                    colors = ButtonDefaults.buttonColors(),
                    onClick = {
                        contSumar ++
                        contGlobal ++
                    }
                ) {
                    Text("Sumar")
                }
            }

            OutlinedButton(
                modifier = Modifier.align(Alignment.CenterHorizontally),

                onClick = {
                    contSumar = 0
                    contGlobal ++
                }
            ) {
                Text("Reiniciar")
            }

            Text(
                modifier = Modifier.fillMaxWidth(),
                text = "Pulsaciones de Liam L.: $contGlobal",
                textAlign = TextAlign.Center

            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    UT2_PY_Clase_MTheme {
        PantallaContador()
    }
}