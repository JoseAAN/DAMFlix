package com.example.damflix.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.damflix.data.FirestorePeliculaRepository
import com.example.damflix.ui.screens.DetallePeliculaCloudScreen
import com.example.damflix.ui.screens.FormularioPeliculaCloudScreen
import com.example.damflix.ui.screens.ListaPeliculasCloudScreen
import com.example.damflix.ui.screens.PantallaExplorarScreen
import com.example.damflix.ui.screens.PerfilUsuario
import com.example.damflix.viewmodel.ExplorarViewModel
import com.example.damflix.viewmodel.ExplorarViewModelFactory
import com.example.damflix.viewmodel.FirestorePeliculaViewModel
import com.example.damflix.viewmodel.FireStorePeliculaViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DAMFLixApp() {
    val navController = rememberNavController()

    val repository = remember { FirestorePeliculaRepository() }
    val firestoreViewModel: FirestorePeliculaViewModel = viewModel(
        factory = FireStorePeliculaViewModelFactory(repository)
    )
    val explorarViewModel: ExplorarViewModel = viewModel(
        factory = ExplorarViewModelFactory(repository)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("DAMFlix - Catálogo") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val rutaActual = navBackStackEntry?.destination?.route

            NavigationBar(modifier = Modifier.fillMaxWidth()) {
                listOf(
                    Ruta.Inicio,
                    Ruta.Catalogo,
                    Ruta.Formulario,
                    Ruta.Explorar
                ).forEach { ruta ->
                    val etiqueta = stringResource(id = ruta.labelResId)
                    NavigationBarItem(
                        selected = rutaActual == ruta.path,
                        onClick = {
                            if (rutaActual != ruta.path) {
                                navController.navigate(ruta.path) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(ruta.icon, contentDescription = etiqueta) },
                        label = { Text(etiqueta) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Ruta.Catalogo.path,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Ruta.Inicio.path) { PerfilUsuario() }

            composable(Ruta.Catalogo.path) {
                ListaPeliculasCloudScreen(
                    viewModel = firestoreViewModel,
                    onPeliculaClick = { id -> navController.navigate(Ruta.Detalle.crearRuta(id)) },
                    onEditarClick = { id -> navController.navigate(Ruta.Editar.crearRuta(id)) }
                )
            }

            composable(Ruta.Formulario.path) {
                FormularioPeliculaCloudScreen(
                    viewModel = firestoreViewModel,
                    onOperacionCompletada = {
                        navController.navigate(Ruta.Catalogo.path) {
                            popUpTo(Ruta.Formulario.path) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(
                route = Ruta.Editar.path,
                arguments = listOf(navArgument("peliculaId") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("peliculaId") ?: ""
                FormularioPeliculaCloudScreen(
                    peliculaId = id,
                    viewModel = firestoreViewModel,
                    onOperacionCompletada = { navController.popBackStack() }
                )
            }

            composable(
                route = Ruta.Detalle.path,
                arguments = listOf(navArgument("peliculaId") { type = NavType.StringType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("peliculaId") ?: ""
                DetallePeliculaCloudScreen(
                    peliculaId = id,
                    viewModel = firestoreViewModel,
                    onVolver = { navController.popBackStack() }
                )
            }

            composable(Ruta.Explorar.path) {
                PantallaExplorarScreen(
                    viewModel = explorarViewModel,
                    onPeliculaImportada = { navController.navigate(Ruta.Catalogo.path) }
                )
            }
        }
    }
}