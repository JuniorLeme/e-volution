package br.com.juniorleme.evolutionx.domain.program

enum class CellState { DONE, NEXT, PENDING }

data class BlockCell(val lap: Int, val routineName: String, val state: CellState)

/** Estado derivado de um bloco de [lapsPerBlock] voltas completas da fila. */
data class BlockProgress(
    val lapsPerBlock: Int,
    val routineNames: List<String>,
    val startIndex: Int,
    val doneWorkouts: Int,
) {
    val perLap: Int get() = routineNames.size
    val totalWorkouts: Int get() = lapsPerBlock * perLap
    val ready: Boolean get() = perLap > 0 && doneWorkouts >= totalWorkouts

    /** Volta atual, de 1 a [lapsPerBlock]; fica na última quando o bloco está pronto. */
    val currentLap: Int
        get() = if (perLap == 0) 1 else (doneWorkouts / perLap + 1).coerceAtMost(lapsPerBlock)

    val percent: Int
        get() = if (totalWorkouts == 0) 0 else (doneWorkouts.coerceAtMost(totalWorkouts) * 100 / totalWorkouts)

    /** Treino da fila na posição [slot] do bloco (0 = primeiro treino do bloco). */
    private fun routineAt(slot: Int): String = routineNames[(startIndex + slot) % perLap]

    val cells: List<BlockCell>
        get() = if (perLap == 0) emptyList() else (0 until totalWorkouts).map { slot ->
            BlockCell(
                lap = slot / perLap + 1,
                routineName = routineAt(slot),
                state = when {
                    slot < doneWorkouts -> CellState.DONE
                    slot == doneWorkouts -> CellState.NEXT
                    else -> CellState.PENDING
                },
            )
        }

    /** Fila da volta atual na ordem do bloco, com o estado de cada treino. */
    val currentLapCells: List<BlockCell> get() = cells.filter { it.lap == currentLap }

    companion object {
        val ALLOWED_LAPS = listOf(2, 3)
        fun validLaps(laps: Int) = laps in ALLOWED_LAPS
    }
}
