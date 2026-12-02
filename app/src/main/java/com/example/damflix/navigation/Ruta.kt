package com.example.damflix.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.damflix.R
import com.example.damflix.ui.screens.DetallePeliculaCloudScreen
import com.example.damflix.ui.screens.FormularioPeliculaCloudScreen
import com.example.damflix.ui.screens.ListaPeliculasCloudScreen
import com.example.damflix.ui.screens.PantallaExplorarScreen
import com.example.damflix.ui.screens.PerfilUsuario
import com.example.damflix.viewmodel.ExplorarViewModel
import com.example.damflix.viewmodel.FirestorePeliculaViewModel
import kotlinx.coroutines.launch

sealed class Ruta(val path: String, val labelResId: Int, val icon: ImageVector) {
    object Inicio : Ruta("inicio", R.string.menu_inicio, Icons.Default.Home)
    object Catalogo : Ruta("catalogo", R.string.menu_catalogo, Icons.AutoMirrored.Filled.List)
    object Formulario : Ruta("alta", R.string.menu_alta, Icons.Default.Add)
    object Explorar : Ruta("explorar", R.string.menu_explorar, Icons.Default.Public)

    // Rutas dinámicas con parámetro String (ID de documento en Firestore)
    object Detalle : Ruta("detalle/{peliculaId}", R.string.menu_catalogo, Icons.Default.Info) {
        fun crearRuta(peliculaId: String) = "detalle/$peliculaId"
    }

    object Editar : Ruta("editar/{peliculaId}", R.string.titulo_editar_pelicula, Icons.Default.Edit) {
        fun crearRuta(peliculaId: String) = "editar/$peliculaId"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDAMFlixMainScreen(
    firestoreViewModel: FirestorePeliculaViewModel,
    explorarViewModel: ExplorarViewModel
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    // Opciones visibles en el menú lateral
    val opcionesMenu = listOf(
        Ruta.Inicio,
        Ruta.Catalogo,
        Ruta.Formulario,
        Ruta.Explorar
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                // Cabecera
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "DAMFlix - Cloud & API",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Opciones del menú usando stringResource(opcion.labelResId)
                opcionesMenu.forEach { opcion ->
                    val etiqueta = stringResource(id = opcion.labelResId)
                    NavigationDrawerItem(
                        icon = { Icon(opcion.icon, contentDescription = etiqueta) },
                        label = { Text(etiqueta) },
                        selected = rutaActual == opcion.path,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            if (rutaActual != opcion.path) {
                                navController.navigate(opcion.path) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("DAMFlix") },
                    navigationIcon = {
                        IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Abrir Menú")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Ruta.Catalogo.path,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Ruta.Inicio.path) {
                    PerfilUsuario()
                }

                composable(Ruta.Catalogo.path) {
                    ListaPeliculasCloudScreen(
                        viewModel = firestoreViewModel,
                        onPeliculaClick = { id -> navController.navigate(Ruta.Detalle.crearRuta(id)) },
                        onEditarClick = { id -> navController.navigate(Ruta.Editar.crearRuta(id)) }
                    )
                }

                // Alta (Modo Creación)
                composable(Ruta.Formulario.path) {
                    FormularioPeliculaCloudScreen(
                        viewModel = firestoreViewModel,
                        onOperacionCompletada = {
                            navController.navigate(Ruta.Catalogo.path) {
                                popUpTo(Ruta.Formulario.path) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                // Edición (Modo Update completo pasando peliculaId)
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

                // Detalle (Consulta por ID en Firestore)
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

                // Explorar API REST (Retrofit + TVMaze)
                composable(Ruta.Explorar.path) {
                    PantallaExplorarScreen(
                        viewModel = explorarViewModel,
                        onPeliculaImportada = { navController.navigate(Ruta.Catalogo.path) }
                    )
                }
            }
        }
    }
}