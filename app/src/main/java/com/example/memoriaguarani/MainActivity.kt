package com.example.memoriaguarani

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.memoriaguarani.ui.MemoryGameScreen
import com.example.memoriaguarani.ui.theme.MemoriaGuaraniTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MemoriaGuaraniTheme {
                MemoryGameScreen()
            }
        }
    }
}