/*
 * Copyright (c) 2026 Nicholas Birla-Eliade and Dumitru Terguta.
 * All rights reserved. Proprietary and confidential. See LICENSE.
 */

package gg.techinfo.p56.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import gg.techinfo.p56.data.AppDatabase
import gg.techinfo.p56.data.Profil
import kotlinx.coroutines.launch

class ProfilViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).profilDao()

    fun profil(id: Int) = dao.parId(id)
    fun modifier(p: Profil) = viewModelScope.launch { dao.modifier(p) }
    fun supprimer(p: Profil) = viewModelScope.launch { dao.supprimer(p) }
}