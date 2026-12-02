package com.example.damflix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.damflix.data.FirestorePeliculaRepository
import com.example.damflix.navigation.AppDAMFlixMainScreen
import com.example.damflix.ui.theme.DAMFlixTheme
import com.example.damflix.viewmodel.ExplorarViewModel
import com.example.damflix.viewmodel.ExplorarViewModelFactory
import com.example.damflix.viewmodel.FireStorePeliculaViewModelFactory
import com.example.damflix.viewmodel.FirestorePeliculaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            DAMFlixTheme {
                val repository = remember { FirestorePeliculaRepository() }
                val firestoreViewModel: FirestorePeliculaViewModel = viewModel(
                    factory = FireStorePeliculaViewModelFactory(repository)
                )
                val explorarViewModel: ExplorarViewModel = viewModel(
                    factory = ExplorarViewModelFactory(repository)
                )

                AppDAMFlixMainScreen(
                    firestoreViewModel = firestoreViewModel,
                    explorarViewModel = explorarViewModel
                )
            }
        }
    }
}