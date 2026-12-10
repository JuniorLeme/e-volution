package br.com.juniorleme.evolutionx.ui.adaptive

enum class WidthClass { COMPACT, MEDIUM, EXPANDED }

enum class NavigationStyle { BOTTOM_BAR, RAIL }

/**
 * Decisão de layout por largura (UI p. 24): < 600 dp coluna única com barra inferior;
 * 600-839 dp NavigationRail; >= 840 dp NavigationRail com mestre-detalhe nas listas.
 */
data class AdaptiveLayout(
    val widthClass: WidthClass,
    val navigation: NavigationStyle,
    val masterDetail: Boolean,
) {
    companion object {
        const val MEDIUM_MIN_DP = 600
        const val EXPANDED_MIN_DP = 840

        fun forWidth(widthDp: Int): AdaptiveLayout = when {
            widthDp >= EXPANDED_MIN_DP -> AdaptiveLayout(WidthClass.EXPANDED, NavigationStyle.RAIL, masterDetail = true)
            widthDp >= MEDIUM_MIN_DP -> AdaptiveLayout(WidthClass.MEDIUM, NavigationStyle.RAIL, masterDetail = false)
            else -> AdaptiveLayout(WidthClass.COMPACT, NavigationStyle.BOTTOM_BAR, masterDetail = false)
        }
    }
}
