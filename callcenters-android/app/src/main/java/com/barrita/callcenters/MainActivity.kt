package com.barrita.callcenters

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.barrita.callcenters.ui.CompaniesViewModel
import com.barrita.callcenters.ui.Screens

class MainActivity : ComponentActivity() {
    private val vm: CompaniesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val state by vm.state.collectAsStateWithLifecycle()
                    Screens(state, vm)
                }
            }
        }
    }
}
