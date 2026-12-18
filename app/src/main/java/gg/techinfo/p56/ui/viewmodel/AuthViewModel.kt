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
// AndroidViewModel = un ViewModel qui reçoit l'Application (nécessaire pour la base de données et les fichiers)
class AuthViewModel(app: Application) : AndroidViewModel(app) {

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

    fun inscrire(
        nom: String,
        prenom: String,
        mdp: String,
        confirmation: String,
        photo: Bitmap?,
        resultat: (Int?, String?) -> Unit
    ) {
        // launch = exécuté en arrière-plan, sans bloquer l'écran
        viewModelScope.launch {
            // when = on teste les erreurs dans l'ordre, la première qui est vraie s'arrête là
            when {
                // Un des champs est vide (isBlank = vide ou juste des espaces)
                nom.isBlank() || prenom.isBlank() || mdp.isBlank() -> resultat(null, "Remplis tous les champs")
                photo == null -> resultat(null, "Prends une photo")
                mdp != confirmation -> resultat(null, "Les mots de passe sont différents")
                dao.trouverParNom(nom) != null -> resultat(null, "Ce nom existe déjà")
                else -> {
                    // sauvegarde la photo sur le thread IO (le disque, pas sur l'écran)
                    val chemin = withContext(Dispatchers.IO) { sauverPhoto(photo) }
                    // crée le profil avec le mot de passe haché ; ajouter retourne l'id créé (un Long)
                    val id = dao.ajouter(Profil(nom = nom, prenom = prenom, photoPath = chemin, motDePasse = hash(mdp)))
                    resultat(id.toInt(), null)
                }
            }
        }
    }

    fun connecter(nom: String, mdp: String, resultat: (Int?, String?) -> Unit) {
        viewModelScope.launch {
            // cherche le profil par son nom (null si personne n'a ce nom)
            val p = dao.trouverParNom(nom)
            // on hache celui tapé et on compare avec l'empreinte stockée
            if (p != null && p.motDePasse == hash(mdp)) resultat(p.id, null)
            else resultat(null, "Nom ou mot de passe incorrect")
        }
    }
}