/*
 * Copyright (c) 2026 Nicholas Birla-Eliade and Dumitru Terguta.
 * All rights reserved. Proprietary and confidential. See LICENSE.
 */

package gg.techinfo.p56.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import gg.techinfo.p56.data.AppDatabase
import gg.techinfo.p56.data.Profil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
class AuthViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).profilDao()

    private fun hash(mdp: String) =
        MessageDigest
            .getInstance("SHA-256")
            .digest(mdp.toByteArray())
            .joinToString("") { "%02x".format(it) }

    private fun sauverPhoto(bitmap: Bitmap): String {
        val fichier = File(getApplication<Application>().filesDir, "photo_${System.currentTimeMillis()}.jpg")
        FileOutputStream(fichier).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return fichier.absolutePath
    }

    fun inscrire(
        nom: String,
        prenom: String,
        mdp: String,
        confirmation:
        String,
        photo: Bitmap?,
        resultat: (Int?, String?) -> Unit
    ) {
        viewModelScope.launch {
            when {
                nom.isBlank() || prenom.isBlank() || mdp.isBlank() -> resultat(null, "Remplis tous les champs")
                photo == null -> resultat(null, "Prends une photo")
                mdp != confirmation -> resultat(null, "Les mots de passe sont différents")
                dao.trouverParNom(nom) != null -> resultat(null, "Ce nom existe déjà")
                else -> {
                    val chemin = withContext(Dispatchers.IO) { sauverPhoto(photo) }
                    val id = dao.ajouter(Profil(nom = nom, prenom = prenom, photoPath = chemin, motDePasse = hash(mdp)))
                    resultat(id.toInt(), null)
                }
            }
        }
    }

    fun connecter(nom: String, mdp: String, resultat: (Int?, String?) -> Unit) {
        viewModelScope.launch {
            val p = dao.trouverParNom(nom)
            if (p != null && p.motDePasse == hash(mdp)) resultat(p.id, null)
            else resultat(null, "Nom ou mot de passe incorrect")
        }
    }
}