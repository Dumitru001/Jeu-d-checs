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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

class ProfilViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).profilDao()

    private fun hash(mdp: String) =
        MessageDigest.getInstance("SHA-256").digest(mdp.toByteArray())
            .joinToString("") { "%02x".format(it) }

    private fun sauverPhoto(bitmap: Bitmap): String {
        val fichier = File(getApplication<Application>().filesDir, "photo_${System.currentTimeMillis()}.jpg")
        FileOutputStream(fichier).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return fichier.absolutePath
    }

    fun profil(id: Int) = dao.parId(id)
    fun modifier(p: Profil) = viewModelScope.launch { dao.modifier(p) }
    fun supprimer(p: Profil) = viewModelScope.launch { dao.supprimer(p) }

    /** Remplace la photo du profil par une nouvelle et supprime l'ancien fichier. */
    fun changerPhoto(id: Int, bitmap: Bitmap) {
        viewModelScope.launch {
            val actuel = dao.parId(id).first() ?: return@launch
            val chemin = withContext(Dispatchers.IO) { sauverPhoto(bitmap) }
            dao.modifier(actuel.copy(photoPath = chemin))
            withContext(Dispatchers.IO) { File(actuel.photoPath).delete() }
        }
    }

    /**
     * Modifie nom, prénom, rôle et (optionnellement) le mot de passe.
     * Si [mdp] est vide, l'ancien mot de passe est conservé.
     * [resultat] reçoit null en cas de succès, sinon un message d'erreur.
     */
    fun modifierCompte(
        id: Int, nom: String, prenom: String, role: String, mdp: String, confirmation: String,
        resultat: (String?) -> Unit
    ) {
        viewModelScope.launch {
            val actuel = dao.parId(id).first()
            if (actuel == null) { resultat("Compte introuvable"); return@launch }
            when {
                nom.isBlank() || prenom.isBlank() || role.isBlank() -> resultat("Remplis tous les champs")
                mdp != confirmation -> resultat("Les mots de passe sont différents")
                dao.trouverParNom(nom)?.let { it.id != id } == true -> resultat("Ce nom existe déjà")
                else -> {
                    val nouveauMdp = if (mdp.isBlank()) actuel.motDePasse else hash(mdp)
                    dao.modifier(actuel.copy(nom = nom, prenom = prenom, role = role, motDePasse = nouveauMdp))
                    resultat(null)
                }
            }
        }
    }

    /** Supprime le compte et sa photo, puis appelle [fini]. */
    fun supprimerCompte(id: Int, fini: () -> Unit) {
        viewModelScope.launch {
            val actuel = dao.parId(id).first()
            if (actuel != null) {
                dao.supprimer(actuel)
                withContext(Dispatchers.IO) { File(actuel.photoPath).delete() }
            }
            fini()
        }
    }
}
