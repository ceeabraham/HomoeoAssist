package com.homeoassist

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.fragment.app.FragmentActivity
import com.homeoassist.ui.HomoeoAssistTheme
import com.homeoassist.ui.SecurityGate
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HomoeoAssistTheme {
                SecurityGate()
            }
        }
    }
}
