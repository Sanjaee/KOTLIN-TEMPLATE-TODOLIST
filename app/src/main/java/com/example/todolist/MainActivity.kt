package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.example.todolist.data.repository.AuthRepository
import com.example.todolist.navigation.NavGraph
import com.example.todolist.navigation.Screen
import com.example.todolist.ui.theme.TodoListTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val repository by lazy { AuthRepository(this) }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        setContent {
            TodoListTheme {
                var startDestination by remember { mutableStateOf<String?>(null) }
                var showSplash by remember { mutableStateOf(true) }
                
                // Splash screen
                if (showSplash) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "TODO List",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.padding(16.dp))
                            CircularProgressIndicator(
                                modifier = Modifier.size(40.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                
                LaunchedEffect(Unit) {
                    // Tampilkan splash screen selama 1.5 detik
                    delay(1500)
                    showSplash = false
                    
                    // Check login state with error handling
                    try {
                        val loggedIn = repository.isLoggedIn()
                        startDestination = if (loggedIn) Screen.Home.route else Screen.Login.route
                    } catch (e: Exception) {
                        // Jika ada error, default ke Login screen
                        startDestination = Screen.Login.route
                    }
                }
                
                // Show loading or nothing until we determine start destination
                if (!showSplash) {
                    startDestination?.let { destination ->
                        NavGraph(
                            startDestination = destination,
                            onLogout = {
                                lifecycleScope.launch {
                                    repository.logout()
                                }
                            }
                        )
                    } ?: run {
                        // Show loading indicator while checking login state
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}