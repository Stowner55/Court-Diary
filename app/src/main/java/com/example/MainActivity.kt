package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.db.AppDatabase
import com.example.data.repository.CourtRepository
import com.example.ui.screens.CourtDiaryApp
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CourtViewModel
import com.example.ui.viewmodel.CourtViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    // Initialize Database and Repository
    val database = AppDatabase.getDatabase(this)
    val repository = CourtRepository(database.courtDao())
    
    // Instantiate ViewModel via its Factory
    val viewModelFactory = CourtViewModelFactory(repository)
    val viewModel = ViewModelProvider(this, viewModelFactory)[CourtViewModel::class.java]

    setContent {
      MyApplicationTheme {
        CourtDiaryApp(viewModel = viewModel)
      }
    }
  }
}

