package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MarksManagerApp
import com.example.ui.theme.MarkivoTheme
import com.example.viewmodel.MarksViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: MarksViewModel = viewModel()
      val themeModeState by viewModel.themeMode.collectAsState()
      
      val isDark = when (themeModeState) {
        "Light" -> false
        "Dark" -> true
        else -> androidx.compose.foundation.isSystemInDarkTheme()
      }

      MarkivoTheme(darkTheme = isDark) {
        Surface(modifier = Modifier.fillMaxSize()) {
          MarksManagerApp(viewModel = viewModel)
        }
      }
    }
  }
}
