package com.example.damflix.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.damflix.R
import com.example.damflix.ui.components.CaratulaPeliculaImage
import com.example.damflix.ui.components.ReproductorTrailerView
import com.example.damflix.viewmodel.FirestorePeliculaViewModel

@Composable
fun DetallePeliculaCloudScreen(
    peliculaId: String,
    viewModel: FirestorePeliculaViewModel,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(peliculaId) {
        viewModel.cargarPeliculasPorId(peliculaId)
    }

    val pelicula by viewModel.peliculaSeleccionada.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(onClick = onVolver) {
            Text(text = stringResource(R.string.btn_volver))
        }

        if (pelicula == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val p = pelicula!!
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CaratulaPeliculaImage(
                        posterUrl = p.posterUrl,
                        tituloPelicula = p.titulo,
                        ancho = 100.dp,
                        alto = 148.dp
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = p.titulo, style = MaterialTheme.typography.headlineSmall)
                    Text(text = stringResource(R.string.detalle_director, pelicula!!.director))
                    Text(text = stringResource(R.string.detalle_anio, p.anio))
                    Text(
                        text = stringResource(
                            id = if (p.esVista) R.string.estado_vista else R.string.estado_pendiente
                        )
                    )
                }
            }
            Text(
                text = stringResource(R.string.titulo_seccion_trailer),
                style = MaterialTheme.typography.titleMedium
            )

            ReproductorTrailerView(trailerUrl = p.trailerUrl)
        }
    }
}