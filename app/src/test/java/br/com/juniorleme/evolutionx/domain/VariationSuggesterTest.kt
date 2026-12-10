package br.com.juniorleme.evolutionx.domain

import br.com.juniorleme.evolutionx.domain.block.VariationSuggester
import br.com.juniorleme.evolutionx.domain.model.Equipment
import br.com.juniorleme.evolutionx.domain.model.Exercise
import br.com.juniorleme.evolutionx.domain.model.MetricType
import br.com.juniorleme.evolutionx.domain.model.MovementPattern
import br.com.juniorleme.evolutionx.domain.model.MuscleGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VariationSuggesterTest {
    private fun ex(
        id: String, family: String = "Roscas", pattern: MovementPattern = MovementPattern.ISOLATION,
        equipment: Equipment = Equipment.BARBELL, archived: Boolean = false,
        metric: MetricType = MetricType.LOAD_REPS, difficulty: Int = 0,
    ) = Exercise(id, id, MuscleGroup.BICEPS, emptySet(), pattern, family, equipment, metric, 2.5, "", archived, false, difficulty)

    private val current = ex("direta")

    @Test fun somenteMesmaFamiliaEPadrao() {
        val all = listOf(
            current,
            ex("w", equipment = Equipment.BARBELL), ex("alt", equipment = Equipment.DUMBBELL),
            ex("outra-familia", family = "Tríceps"), ex("outro-padrao", pattern = MovementPattern.HORIZONTAL_PULL),
        )
        assertEquals(listOf("alt", "w"), VariationSuggester.suggest(current, all).map { it.id })
    }

    @Test fun arquivadosENoMaximoTres() {
        val all = listOf(current) + listOf("a", "b", "c", "d").map { ex(it, equipment = Equipment.CABLE) } + ex("arq", archived = true)
        val out = VariationSuggester.suggest(current, all)
        assertEquals(3, out.size)
        assertTrue(out.none { it.archived })
    }

    @Test fun preferenciaPorEquipamentoDiferente() {
        val all = listOf(current, ex("a", equipment = Equipment.BARBELL), ex("z", equipment = Equipment.CABLE))
        assertEquals("z", VariationSuggester.suggest(current, all).first().id)
    }

    @Test fun excluiOqueJaEstaNaRotinaENuncaOProprio() {
        val all = listOf(current, ex("a"), ex("b"))
        assertEquals(listOf("b"), VariationSuggester.suggest(current, all, excludeIds = setOf("a")).map { it.id })
    }

    @Test fun naoMisturaMetricas() {
        val all = listOf(current, ex("reps", metric = MetricType.REPS_ONLY))
        assertTrue(VariationSuggester.suggest(current, all).isEmpty())
    }

    @Test fun maisDificilUsaAOrdemDoCatalogo() {
        val f = "Flexões"
        fun r(id: String, d: Int, archived: Boolean = false) =
            ex(id, family = f, metric = MetricType.REPS_ONLY, difficulty = d, archived = archived, equipment = Equipment.BODYWEIGHT)
        val all = listOf(r("joelho", 1), r("normal", 2), r("diamante", 3), r("arqueiro", 4, archived = true))
        assertEquals("diamante", VariationSuggester.harderVariation(all[1], all)?.id)
        assertNull(VariationSuggester.harderVariation(all[2], all)) // a mais difícil disponível é arquivada
        assertNull(VariationSuggester.harderVariation(current, all))
    }

    @Test fun soRepsSugereMaisDificeisEmOrdem() {
        fun r(id: String, d: Int) =
            ex(id, family = "Flexões", metric = MetricType.REPS_ONLY, difficulty = d, equipment = Equipment.BODYWEIGHT)
        val all = listOf(r("facil", 1), r("normal", 2), r("diamante", 3), r("arqueiro", 4))
        assertEquals(listOf("diamante", "arqueiro"), VariationSuggester.suggest(all[1], all).map { it.id })
    }
}
