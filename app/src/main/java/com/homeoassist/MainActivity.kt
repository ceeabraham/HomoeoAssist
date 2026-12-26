package com.homeoassist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.homeoassist.ui.HomoeoAssistApp
import com.homeoassist.ui.HomoeoAssistTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HomoeoAssistTheme {
                HomoeoAssistApp()
            }
        }
    }
}
