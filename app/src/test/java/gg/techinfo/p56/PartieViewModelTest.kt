package gg.techinfo.p56

class PartieViewModelTest {
    @Test
    fun apresE2E4cestAuxNoirs() {
        val vm = PartieViewModel()
        vm.cliquer(12)   // e2
        vm.cliquer(28)   // e4
        assertEquals("Noirs", vm.tour.value)
    }
}