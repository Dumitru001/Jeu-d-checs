package gg.techinfo.p56

import gg.techinfo.p56.ui.viewmodel.PartieViewModel
import junit.framework.TestCase.assertEquals
import org.junit.Test


//vérifie la règle du changement de tour dans ta classe
class PartieViewModelTest {
    @Test
    fun apresE2E4cestAuxNoirs() {
        // Crée un ViewModel tout neuf : la partie est à sa position de départ, aux Blancs de jouer
        val vm = PartieViewModel()
        // Clique sur la case 12 (e2) : sélectionne le pion blanc devant le roi
        // Les cases sont numérotées de 0 (a1) à 63 (h8), rangée par rangée : 12 = rang 1 × 8 + colonne 4, = e2
        vm.cliquer(12)   // e2
        //28 = 3 × 8 + 4, = e4
        vm.cliquer(28)   // e4
        assertEquals("Noirs", vm.tour.value)
    }
}