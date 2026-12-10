package br.com.juniorleme.evolutionx.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import br.com.juniorleme.evolutionx.ui.theme.EvolutionTheme

@Composable
private fun PreviewSurface(content: @Composable () -> Unit) {
    EvolutionTheme(darkTheme = isSystemInDarkTheme()) {
        Surface(color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
            content()
        }
    }
}

@PreviewLightDark
@Composable
private fun NavigationBarPreview() {
    PreviewSurface {
        EvolutionNavigationBar(
            items = listOf(
                EvolutionNavItem("today", "Hoje", Icons.Rounded.Home),
                EvolutionNavItem("progress", "Progresso", Icons.Rounded.TrendingUp),
                EvolutionNavItem("goals", "Metas", Icons.Rounded.TrackChanges),
                EvolutionNavItem("library", "Biblioteca", Icons.Rounded.LibraryBooks),
            ),
            currentRoute = "today",
            onSelect = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun ButtonsPreview() {
    PreviewSurface {
        Column(modifier = Modifier.padding(16.dp)) {
            PrimaryActionButton(text = "Iniciar treino", onClick = {})
            SecondaryActionButton(text = "Iniciar treino livre", onClick = {})
        }
    }
}

@PreviewLightDark
@Composable
private fun ErrorStatePreview() {
    PreviewSurface { ErrorState(onRetry = {}) }
}

@PreviewLightDark
@Composable
private fun LoadingSkeletonPreview() {
    PreviewSurface { LoadingSkeleton() }
}

@PreviewLightDark
@Composable
private fun BrandPreview() {
    PreviewSurface {
        Column(modifier = Modifier.padding(16.dp)) {
            BrandMark(size = 48.dp)
            BrandWordmark()
        }
    }
}
