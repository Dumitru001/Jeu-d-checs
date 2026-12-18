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

// AndroidViewModel = un ViewModel qui reçoit l'Application (nécessaire pour la base de données et les fichiers)
class ProfilViewModel(app: Application) : AndroidViewModel(app) {

    // DAO : objet qui contient les fonctions pour lire/écrire les profils dans la base Room
    private val dao = AppDatabase.get(app).profilDao()

    // Transforme un mot de passe en empreinte SHA-256 (on ne stocke jamais le mot de passe en clair)
    private fun hash(mdp: String) =
        MessageDigest.getInstance("SHA-256").digest(mdp.toByteArray()) // outil de hachage SHA-256
            .joinToString("") { "%02x".format(it) } // calcule l'empreinte à partir des octets du texte
    // chaque octet -> 2 caractères hexadécimaux, puis tout est collé


    // Enregistre la photo dans un fichier du stockage privé de l'app et retourne son chemin
    private fun sauverPhoto(bitmap: Bitmap): String {
        // Nom unique grâce à l'heure en millisecondes (évite d'écraser l'ancienne photo)
        val fichier = File(getApplication<Application>().filesDir, "photo_${System.currentTimeMillis()}.jpg")
        // .use ferme automatiquement le fichier à la fin ; compress écrit l'image en JPEG, qualité 90
        FileOutputStream(fichier).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return fichier.absolutePath // ce chemin est gardé dans la colonne photoPath
    }

    // Retourne le profil ayant cet id, sous forme de flux : l'écran se met à jour tout seul si la base change
    fun profil(id: Int) = dao.parId(id)

    // Enregistre un profil modifié (thème, pivoter...). launch = exécuté en arrière-plan, sans bloquer l'écran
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
