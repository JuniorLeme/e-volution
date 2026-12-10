package br.com.juniorleme.evolutionx.domain.program

/** Rotina de um modelo: nome e IDs de exercícios do catálogo. */
data class TemplateRoutine(val name: String, val catalogIds: List<String>)

/** Modelos iniciais editáveis (UI-08). */
enum class ProgramTemplate(val defaultName: String, val routines: List<TemplateRoutine>) {
    ABC(
        "Treino ABC",
        listOf(
            TemplateRoutine("Peito e tríceps", listOf("cat-supino-reto", "cat-supino-inclinado-halteres", "cat-crucifixo-polia", "cat-triceps-polia", "cat-triceps-com-corda")),
            TemplateRoutine("Costas e bíceps", listOf("cat-puxada-frente", "cat-remada-curvada", "cat-remada-baixa", "cat-rosca-direta", "cat-rosca-martelo")),
            TemplateRoutine("Pernas e ombros", listOf("cat-agachamento-livre", "cat-leg-press", "cat-stiff", "cat-desenvolvimento-halteres", "cat-elevacao-lateral", "cat-panturrilha-em-pe")),
        ),
    ),
    UPPER_LOWER(
        "Upper / Lower",
        listOf(
            TemplateRoutine("Superior", listOf("cat-supino-reto", "cat-puxada-frente", "cat-desenvolvimento-halteres", "cat-remada-baixa", "cat-rosca-direta", "cat-triceps-polia")),
            TemplateRoutine("Inferior", listOf("cat-agachamento-livre", "cat-stiff", "cat-leg-press", "cat-mesa-flexora", "cat-panturrilha-em-pe", "cat-prancha")),
        ),
    ),
    FULL_BODY(
        "Full body",
        listOf(
            TemplateRoutine("Corpo inteiro", listOf("cat-agachamento-livre", "cat-supino-reto", "cat-remada-curvada", "cat-desenvolvimento-halteres", "cat-stiff", "cat-prancha")),
        ),
    ),
    BLANK("Novo programa", listOf(TemplateRoutine("Rotina A", emptyList()))),
}
