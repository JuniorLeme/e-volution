package br.com.juniorleme.evolutionx.ui.adaptive

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import br.com.juniorleme.evolutionx.ui.components.EvolutionNavItem
import br.com.juniorleme.evolutionx.ui.components.EvolutionNavigationBar
import br.com.juniorleme.evolutionx.ui.components.EvolutionNavigationRail
import br.com.juniorleme.evolutionx.ui.components.EvolutionScaffold
import br.com.juniorleme.evolutionx.ui.navigation.TopLevelDestination
import br.com.juniorleme.evolutionx.ui.theme.EvolutionTheme

@Composable
private fun AdaptiveSample(widthDp: Int, dark: Boolean) {
    val layout = AdaptiveLayout.forWidth(widthDp)
    val items = TopLevelDestination.entries.map { EvolutionNavItem(it.route, it.name, it.icon) }
    EvolutionTheme(darkTheme = dark) {
        EvolutionScaffold(
            bottomBar = {
                if (layout.navigation == NavigationStyle.BOTTOM_BAR) {
                    EvolutionNavigationBar(items, TopLevelDestination.LIBRARY.route, onSelect = {})
                }
            },
        ) { padding ->
            Row(Modifier.fillMaxSize().padding(padding)) {
                if (layout.navigation == NavigationStyle.RAIL) {
                    EvolutionNavigationRail(items, TopLevelDestination.LIBRARY.route, onSelect = {})
                }
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    Text("Lista", color = MaterialTheme.colorScheme.onBackground)
                }
                if (layout.masterDetail) {
                    VerticalDivider()
                    Box(Modifier.weight(1.3f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        Text("Detalhe", color = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }
        }
    }
}

@Preview(name = "Compacta claro", widthDp = 360, heightDp = 640)
@Composable
private fun CompactLight() = AdaptiveSample(360, dark = false)

@Preview(name = "Compacta escuro", widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CompactDark() = AdaptiveSample(360, dark = true)

@Preview(name = "Média claro", widthDp = 700, heightDp = 600)
@Composable
private fun MediumLight() = AdaptiveSample(700, dark = false)

@Preview(name = "Média escuro", widthDp = 700, heightDp = 600, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MediumDark() = AdaptiveSample(700, dark = true)

@Preview(name = "Expandida claro", widthDp = 960, heightDp = 600)
@Composable
private fun ExpandedLight() = AdaptiveSample(960, dark = false)

@Preview(name = "Expandida escuro", widthDp = 960, heightDp = 600, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ExpandedDark() = AdaptiveSample(960, dark = true)
