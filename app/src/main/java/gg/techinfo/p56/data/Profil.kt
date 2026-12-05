package gg.techinfo.p56.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Profil(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nom: String,
    val prenom: String,
    val photoPath: String,
    val motDePasse: String,
    val role: String = "Joueur",
    val themeEchiquier: String = "Forest Green"
)