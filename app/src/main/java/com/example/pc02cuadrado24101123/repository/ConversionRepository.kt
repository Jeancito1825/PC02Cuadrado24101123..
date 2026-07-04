package com.example.pc02cuadrado24101123.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.tasks.await
import android.util.Log

class ConversionRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    suspend fun saveConversion(monto: Double, origen: String, destino: String, resultado: Double): Boolean {
        val user = auth.currentUser ?: return false
        
        val data = hashMapOf(
            "uid" to user.uid,
            "email" to user.email,
            "fecha" to FieldValue.serverTimestamp(),
            "monto" to monto,
            "monedaOrigen" to origen,
            "monedaDestino" to destino,
            "resultado" to resultado
        )

        return try {
            db.collection("historial_conversiones")
                .add(data)
                .await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreError", "Error al guardar: ${e.message}")
            false
        }
    }

    fun logout() {
        auth.signOut()
    }
}
