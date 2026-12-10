package br.com.juniorleme.evolutionx.ui.workout

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.progress.RecordType
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import br.com.juniorleme.evolutionx.ui.theme.evolution

/** Celebração não bloqueante de um recorde pessoal durante o treino. */
@Composable
fun PersonalRecordBanner(banner: RecordBanner, modifier: Modifier = Modifier) {
    val kinds = banner.types.map { stringResource(it.labelRes()) }.joinToString(" • ")
    Surface(
        shape = EvolutionShapes.Hero,
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = MaterialTheme.evolution.record)
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    stringResource(R.string.pr_banner_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    "${banner.exerciseName} • $kinds",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

fun RecordType.labelRes(): Int = when (this) {
    RecordType.LOAD -> R.string.pr_type_load
    RecordType.ONE_RM -> R.string.pr_type_one_rm
    RecordType.REPS -> R.string.pr_type_reps
}
