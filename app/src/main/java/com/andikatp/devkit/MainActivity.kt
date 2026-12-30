package com.andikatp.devkit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.andikatp.devkit.core.navigation.DevkitAppShell
import com.andikatp.devkit.core.theme.DevkitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DevkitTheme {
                DevkitAppShell()
            }
        }
    }
}
