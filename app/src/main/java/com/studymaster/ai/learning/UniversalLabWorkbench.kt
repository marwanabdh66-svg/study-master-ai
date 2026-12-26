package com.studymaster.ai.learning

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun UniversalLabWorkbench(
    subjectOrTopic: String? = null,
    experimentId: String? = null,
    modifier: Modifier = Modifier
) {
    val experiments = remember(subjectOrTopic, experimentId) {
        when {
            !experimentId.isNullOrBlank() -> UniversalLabCatalog.experiments.filter { it.id == experimentId }
            subjectOrTopic.isNullOrBlank() -> UniversalLabCatalog.experiments
            else -> UniversalLabCatalog.forTopic(subjectOrTopic)
        }
    }
    if (experiments.isEmpty()) {
        Text("لا تتوفر تجربة موثقة لهذا الموضوع بعد.", modifier = modifier)
        return
    }
    var selectedId by remember(experiments) { androidx.compose.runtime.mutableStateOf(experiments.first().id) }
    val selected = experiments.firstOrNull { it.id == selectedId } ?: experiments.first()
    var first by remember(selected.id) { mutableFloatStateOf(selected.firstParameter.initial) }
    var second by remember(selected.id) { mutableFloatStateOf(selected.secondParameter.initial) }
    val result = runCatching {
        UniversalLabEngine.evaluate(selected, first.toDouble(), second.toDouble())
    }.getOrNull()

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("اختر المختبر أو التجربة", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            experiments.forEach { experiment ->
                Button(
                    onClick = { selectedId = experiment.id },
                    enabled = selectedId != experiment.id
                ) { Text(experiment.title) }
            }
        }
        Text(selected.objectName, style = MaterialTheme.typography.titleMedium)
        Text(selected.learningGoal)
        LabExperimentVisualization(
            spec = selected,
            first = first,
            second = second,
            modifier = Modifier.fillMaxWidth()
        )
        Text("${selected.firstParameter.label}: ${String.format(Locale.US, "%.1f", first)} ${selected.firstParameter.unit}")
        Slider(
            value = first,
            onValueChange = { first = it },
            valueRange = selected.firstParameter.minimum..selected.firstParameter.maximum
        )
        Text("${selected.secondParameter.label}: ${String.format(Locale.US, "%.1f", second)} ${selected.secondParameter.unit}")
        Slider(
            value = second,
            onValueChange = { second = it },
            valueRange = selected.secondParameter.minimum..selected.secondParameter.maximum
        )
        Button(
            onClick = {
                first = selected.firstParameter.initial
                second = selected.secondParameter.initial
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("إعادة ضبط قيم التجربة")
        }
        Text(selected.formula, style = MaterialTheme.typography.bodyMedium)
        if (result != null) {
            Text("نتيجة التجربة: ${String.format(Locale.US, "%.3f", result.value)} ${result.label}")
            Text(result.explanation)
        } else {
            Text("راجع قيم التجربة قبل الحساب.")
        }
        Text("تنبيه السلامة: ${selected.safetyNote}", color = MaterialTheme.colorScheme.error)
    }
}
