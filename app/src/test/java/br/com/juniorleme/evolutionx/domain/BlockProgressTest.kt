package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.program.BlockProgress
import br.com.juniorleme.evolutionx.domain.program.CellState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockProgressTest {
    private val abc = listOf("A", "B", "C")

    @Test fun inicioDoBloco() {
        val b = BlockProgress(3, abc, 0, 0)
        assertEquals(9, b.totalWorkouts)
        assertEquals(1, b.currentLap)
        assertEquals(0, b.percent)
        assertFalse(b.ready)
        assertEquals(CellState.NEXT, b.cells.first().state)
    }

    @Test fun quatroDeNoveEhVoltaDois() {
        val b = BlockProgress(3, abc, 0, 4)
        assertEquals(2, b.currentLap)
        assertEquals(44, b.percent)
        assertEquals(listOf(CellState.DONE, CellState.DONE, CellState.DONE, CellState.DONE, CellState.NEXT),
            b.cells.take(5).map { it.state })
        assertEquals(listOf("A", "B", "C"), b.currentLapCells.map { it.routineName })
        assertEquals(4, b.cells.count { it.state == CellState.PENDING })
    }

    @Test fun ultimaVoltaCompletaDeixaBlocoPronto() {
        val b = BlockProgress(2, abc, 0, 6)
        assertTrue(b.ready)
        assertEquals(2, b.currentLap)
        assertEquals(100, b.percent)
        assertTrue(b.cells.all { it.state == CellState.DONE })
    }

    @Test fun filaComecandoNoMeioSegueARotacao() {
        val b = BlockProgress(2, abc, 1, 0)
        assertEquals(listOf("B", "C", "A", "B", "C", "A"), b.cells.map { it.routineName })
    }

    @Test fun excedenteNaoPassaDe100() {
        val b = BlockProgress(2, listOf("A", "B"), 0, 9)
        assertEquals(100, b.percent)
        assertEquals(2, b.currentLap)
    }

    @Test fun semRotinasNaoQuebra() {
        val b = BlockProgress(2, emptyList(), 0, 0)
        assertFalse(b.ready)
        assertTrue(b.cells.isEmpty())
    }

    @Test fun apenasDuasOuTresVoltas() {
        assertTrue(BlockProgress.validLaps(2))
        assertTrue(BlockProgress.validLaps(3))
        assertFalse(BlockProgress.validLaps(1))
        assertFalse(BlockProgress.validLaps(4))
    }
}
