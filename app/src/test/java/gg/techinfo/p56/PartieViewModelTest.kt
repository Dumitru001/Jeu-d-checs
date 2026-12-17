package gg.techinfo.p56

import gg.techinfo.p56.ui.viewmodel.PartieViewModel
import junit.framework.TestCase.assertEquals
import org.junit.Test

class PartieViewModelTest {
    @Test
    fun apresE2E4cestAuxNoirs() {
        val vm = PartieViewModel()
        vm.cliquer(12)   // e2
        vm.cliquer(28)   // e4
        assertEquals("Noirs", vm.tour.value)
    }
}