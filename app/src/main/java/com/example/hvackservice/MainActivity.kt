
package com.example.hvackservice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.room3.useReaderConnection
import com.example.hvackservice.data.local.database.DatabaseProvider
import com.example.hvackservice.ui.screens.LoginRoute
import com.example.hvackservice.ui.screens.LoginScreen
import com.example.hvackservice.ui.theme.HvackserviceTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch(Dispatchers.IO) {

            val database =
                DatabaseProvider.getDatabase(applicationContext)

            database.useReaderConnection {
                // Solo forzamos temporalmente la apertura de la base.
            }
        }
        setContent {
            HvackserviceTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    LoginRoute(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
