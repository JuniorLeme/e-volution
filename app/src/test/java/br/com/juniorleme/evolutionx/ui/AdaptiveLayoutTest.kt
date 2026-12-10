package br.com.juniorleme.evolutionx.ui

import br.com.juniorleme.evolutionx.ui.adaptive.AdaptiveLayout
import br.com.juniorleme.evolutionx.ui.adaptive.NavigationStyle
import br.com.juniorleme.evolutionx.ui.adaptive.WidthClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveLayoutTest {
    @Test fun celularUsaBarraInferiorEColunaUnica() {
        for (w in listOf(320, 360, 411, 599)) {
            val l = AdaptiveLayout.forWidth(w)
            assertEquals(WidthClass.COMPACT, l.widthClass)
            assertEquals(NavigationStyle.BOTTOM_BAR, l.navigation)
            assertFalse(l.masterDetail)
        }
    }

    @Test fun de600a839UsaRailSemMestreDetalhe() {
        for (w in listOf(600, 700, 839)) {
            val l = AdaptiveLayout.forWidth(w)
            assertEquals(WidthClass.MEDIUM, l.widthClass)
            assertEquals(NavigationStyle.RAIL, l.navigation)
            assertFalse(l.masterDetail)
        }
    }

    @Test fun de840emDianteUsaRailEMestreDetalhe() {
        for (w in listOf(840, 960, 1280)) {
            val l = AdaptiveLayout.forWidth(w)
            assertEquals(WidthClass.EXPANDED, l.widthClass)
            assertEquals(NavigationStyle.RAIL, l.navigation)
            assertTrue(l.masterDetail)
        }
    }

    @Test fun trocaDeOrientacaoTrocaBarraPorRail() {
        // Celular 411 dp em retrato vira ~890 dp em paisagem.
        assertEquals(NavigationStyle.BOTTOM_BAR, AdaptiveLayout.forWidth(411).navigation)
        assertEquals(NavigationStyle.RAIL, AdaptiveLayout.forWidth(890).navigation)
    }
}
