package com.homeoassist

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.fragment.app.FragmentActivity
import com.homeoassist.ui.CherrySplashScreen
import com.homeoassist.ui.HomoeoAssistTheme
import com.homeoassist.ui.SecurityGate
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HomoeoAssistTheme {
                var showSplash by remember { mutableStateOf(true) }
                if (showSplash) {
                    CherrySplashScreen(onFinish = { showSplash = false })
                } else {
                    SecurityGate()
                }
            }
        }
    }
}
