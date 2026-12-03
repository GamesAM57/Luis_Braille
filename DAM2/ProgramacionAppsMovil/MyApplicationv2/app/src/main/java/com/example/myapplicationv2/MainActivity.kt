package com.example.myapplicationv2

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplicationv2.ui.theme.MyApplicationv2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationv2Theme {
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
//                        name = "Android",
//                        modifier = Modifier.padding(innerPadding)
                    )
//                }
            }
        }
    }
}

@Composable

//fun Greeting(name: String, modifier: Modifier = Modifier) {
fun Greeting() {
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(32.dp)
        .background(Color.Yellow),
        verticalArrangement = Arrangement.SpaceAround,
        horizontalAlignment = Alignment.End
    ) {
        Text(
            text = "Primero",
        )
        Text(
            text = "Segundo",
        )
        Text(
            text = "Tercero",
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Modo claro", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun GreetingPreview2() {
    MyApplicationv2Theme {
        Greeting()
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Modo oscuro", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun GreetingPreview() {
    MyApplicationv2Theme {
        Greeting()
    }
}

