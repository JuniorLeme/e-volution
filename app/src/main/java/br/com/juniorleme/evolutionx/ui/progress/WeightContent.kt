@file:OptIn(ExperimentalMaterial3Api::class)

package br.com.juniorleme.evolutionx.ui.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.juniorleme.evolutionx.R
import br.com.juniorleme.evolutionx.domain.weight.WeightEntry
import br.com.juniorleme.evolutionx.domain.weight.WeightPoint
import br.com.juniorleme.evolutionx.ui.components.EmptyState
import br.com.juniorleme.evolutionx.ui.components.PrimaryActionButton
import br.com.juniorleme.evolutionx.ui.theme.EvolutionShapes
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ptBr = Locale("pt", "BR")
private val kgFormat = DecimalFormat("0.0", DecimalFormatSymbols(ptBr))
private fun kg(v: Double) = kgFormat.format(v)
private fun date(d: LocalDate) = d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy", ptBr))

/** Segmento Peso de Progresso (UI-33, UI-34). */
@Composable
fun WeightContent(modifier: Modifier = Modifier, viewModel: WeightViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var sheetFor by remember { mutableStateOf<WeightEntry?>(null) }
    var showSheet by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<WeightEntry?>(null) }
    if (state.loading) return

    if (state.entries.isEmpty()) {
        EmptyState(
            title = stringResource(R.string.weight_empty_title),
            description = stringResource(R.string.weight_empty_description),
            icon = Icons.Rounded.MonitorWeight,
        ) {
            PrimaryActionButton(text = stringResource(R.string.weight_register), onClick = { sheetFor = null; showSheet = true })
        }
    } else {
        Column(
            modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                SummaryCard(
                    stringResource(R.string.weight_current),
                    state.current?.let { stringResource(R.string.weight_kg, kg(it.weightKg)) } ?: "—",
                    state.current?.let { date(it.date) },
                    Modifier.weight(1f),
                )
                SummaryCard(
                    stringResource(R.string.weight_average_7d),
                    state.averageKg?.let { stringResource(R.string.weight_kg, kg(it)) } ?: "—",
                    if (state.averageKg == null) stringResource(R.string.weight_average_none) else null,
                    Modifier.weight(1f),
                )
            }
            Text(
                stringResource(R.string.weight_neutral_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            WeightChart(state.series)
            PrimaryActionButton(
                text = stringResource(R.string.weight_register),
                onClick = { sheetFor = null; showSheet = true },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(stringResource(R.string.weight_records), style = MaterialTheme.typography.titleMedium)
            state.entries.forEach { e ->
                Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
                            Text(stringResource(R.string.weight_kg, kg(e.weightKg)), style = MaterialTheme.typography.titleMedium)
                            Text(date(e.date), style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { sheetFor = e; showSheet = true }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.weight_edit))
                        }
                        IconButton(onClick = { toDelete = e }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.weight_delete))
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        WeightEntrySheet(
            entry = sheetFor,
            onDismiss = { showSheet = false },
            onSave = { text, d -> viewModel.save(sheetFor?.id, text, d).also { ok -> if (ok) showSheet = false } },
        )
    }
    toDelete?.let { e ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text(stringResource(R.string.weight_delete_title)) },
            text = { Text(stringResource(R.string.weight_delete_text, kg(e.weightKg), date(e.date))) },
            confirmButton = {
                TextButton(onClick = { viewModel.delete(e.id); toDelete = null }) {
                    Text(stringResource(R.string.weight_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text(stringResource(R.string.action_close)) } },
        )
    }
}

@Composable
private fun SummaryCard(title: String, value: String, detail: String?, modifier: Modifier) {
    Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.surface, modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            detail?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

/** Painel inferior de registro: campo decimal pt-BR, data e salvar (UI-34). */
@Composable
private fun WeightEntrySheet(entry: WeightEntry?, onDismiss: () -> Unit, onSave: (String, LocalDate) -> Boolean) {
    var text by remember(entry) { mutableStateOf(entry?.let { kg(it.weightKg) } ?: "") }
    var day by remember(entry) { mutableStateOf(entry?.date ?: LocalDate.now()) }
    var invalid by remember { mutableStateOf(false) }
    var pickDate by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss, shape = EvolutionShapes.Sheet) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                stringResource(if (entry == null) R.string.weight_register else R.string.weight_edit),
                style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
                value = text,
                onValueChange = { text = it; invalid = false },
                label = { Text(stringResource(R.string.weight_field)) },
                suffix = { Text("kg") },
                isError = invalid,
                supportingText = { if (invalid) Text(stringResource(R.string.weight_invalid)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = EvolutionShapes.Field,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedButton(onClick = { pickDate = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(stringResource(R.string.weight_date, date(day)))
            }
            PrimaryActionButton(
                text = stringResource(R.string.weight_save),
                onClick = { invalid = !onSave(text, day) },
                modifier = Modifier.fillMaxWidth(),
            )
            Box(modifier = Modifier.height(16.dp))
        }
    }
    if (pickDate) {
        val state = rememberDatePickerState(initialSelectedDateMillis = day.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { day = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    pickDate = false
                }) { Text(stringResource(R.string.weight_date_ok)) }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text(stringResource(R.string.action_close)) } },
        ) { DatePicker(state = state) }
    }
}

/** Gráfico de peso (pontos) e média de 7 dias (linha). Cores neutras: sem juízo de valor sobre subir ou descer. */
@Composable
private fun WeightChart(series: List<WeightPoint>) {
    if (series.isEmpty()) return
    val line = MaterialTheme.colorScheme.primary
    val dots = MaterialTheme.colorScheme.onSurfaceVariant
    val grid = MaterialTheme.colorScheme.outlineVariant
    val description = stringResource(
        R.string.weight_chart_description, series.size, kg(series.first().weightKg), kg(series.last().weightKg), kg(series.last().averageKg),
    )
    Surface(shape = EvolutionShapes.Card, color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.weight_legend_records), style = MaterialTheme.typography.labelMedium, color = dots)
                Text(stringResource(R.string.weight_legend_average), style = MaterialTheme.typography.labelMedium, color = line)
            }
            Canvas(modifier = Modifier.fillMaxWidth().height(180.dp).semantics { contentDescription = description }) {
                val values = series.flatMap { listOf(it.weightKg, it.averageKg) }
                val min = values.min()
                val max = values.max()
                val span = (max - min).takeIf { it > 0 } ?: 1.0
                val pad = 12.dp.toPx()
                val t0 = series.first().date.toEpochDay()
                val tSpan = (series.last().date.toEpochDay() - t0).takeIf { it > 0 } ?: 1L
                fun x(p: WeightPoint) =
                    if (series.size == 1) size.width / 2f else pad + (size.width - 2 * pad) * ((p.date.toEpochDay() - t0).toFloat() / tSpan)
                fun y(v: Double) = pad + (size.height - 2 * pad) * (1f - ((v - min) / span).toFloat())
                for (i in 0..2) {
                    val gy = pad + (size.height - 2 * pad) * i / 2f
                    drawLine(grid, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1.dp.toPx())
                }
                val path = Path()
                series.forEachIndexed { i, p -> if (i == 0) path.moveTo(x(p), y(p.averageKg)) else path.lineTo(x(p), y(p.averageKg)) }
                drawPath(path, line, style = Stroke(width = 3.dp.toPx()))
                series.forEach { p -> drawCircle(dots, radius = 4.dp.toPx(), center = Offset(x(p), y(p.weightKg))) }
            }
        }
    }
}
