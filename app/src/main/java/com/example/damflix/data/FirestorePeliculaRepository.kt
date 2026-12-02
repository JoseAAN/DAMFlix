package com.example.damflix.data

import com.example.damflix.model.Pelicula
import com.example.damflix.model.PeliculaCloud
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestorePeliculaRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val coleccionPeliculas = db.collection("peliculas")

    // 1. READ Listar todos
    fun observarPelicualas(): Flow<List<PeliculaCloud>> = callbackFlow {
        val listener = coleccionPeliculas.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val lista = snapshot?.toObjects(PeliculaCloud::class.java).orEmpty()
            trySend(lista)
        }
        awaitClose { listener.remove() }
    }

    //2. READ Consultar un documento específico por su ID
    suspend fun obtenerPorId(id: String): PeliculaCloud? {
        if (id.isEmpty()) return null
        val snapshot = coleccionPeliculas.document(id).get().await()
        return snapshot.toObject(PeliculaCloud::class.java)
    }

    //3. CREATE Insertar un nuevo documento
    suspend fun guardarPelicula(pelicula: PeliculaCloud) {
        coleccionPeliculas.add(pelicula).await()
    }

    //4a UPDATE PARCIAL Actualizar solo un campo (esFavorita)
    suspend fun conmutarFavorito(pelicula: PeliculaCloud) {
        if (pelicula.id.isNotEmpty()) {
            coleccionPeliculas.document(pelicula.id).update("esFavorita", !pelicula.esFavorita)
                .await()
        }
    }

    //4b UPDATE COMPLETO
    suspend fun actualizarPelicula(pelicula: PeliculaCloud){
        if (pelicula.id.isNotEmpty()){
            coleccionPeliculas.document(pelicula.id).set(pelicula).await()
        }
    }

    //5 DELETE Eliminar el documento en FireStore
    suspend fun eliminarPelicula(peliculaId: String){
        if (peliculaId.isNotEmpty()){
            coleccionPeliculas.document(peliculaId).delete().await()
        }
    }
}