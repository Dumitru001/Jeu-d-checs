/*
 * Copyright (c) 2026 Nicholas Birla-Eliade and Dumitru Terguta.
 * All rights reserved. Proprietary and confidential. See LICENSE.
 */

package gg.techinfo.p56.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfilDao {
    @Insert
    suspend fun ajouter(p: Profil): Long
    @Query("SELECT * FROM Profil WHERE nom = :nom LIMIT 1")
    suspend fun trouverParNom(nom: String): Profil?
    @Query("SELECT * FROM Profil WHERE id = :id")
    fun parId(id: Int): Flow<Profil?>
    @Update
    suspend fun modifier(p: Profil)
    @Delete
    suspend fun supprimer(p: Profil)
}