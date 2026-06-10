package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ui.screens.AddonCraftApp
import com.example.ui.theme.AddonCraftTheme
import com.example.ui.viewmodel.AddonViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: AddonViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AddonCraftTheme(darkTheme = viewModel.isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    AddonCraftApp(viewModel)
                }
            }
        }
    }
}
