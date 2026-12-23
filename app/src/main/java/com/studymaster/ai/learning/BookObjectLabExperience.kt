package com.studymaster.ai.learning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Renders the exact lab explicitly bound to one object in a textbook page. */
@Composable
fun BookObjectLabExperience(
    item: BookLearningObject,
    binding: BookLabBinding? = null,
    modifier: Modifier = Modifier
) {
    val resolvedBinding = binding ?: BookLabBindingResolver.resolve(item)
    val coverage = resolvedBinding?.let { selectedBinding -> BookLabCoveragePolicy.audit(
        objects = listOf(item),
        bindings = listOf(selectedBinding),
        experiments = UniversalLabCatalog.experiments
    ).singleOrNull() }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(item.displayName, style = MaterialTheme.typography.titleMedium)
        if (coverage != null && BookLabCoveragePolicy.isPublishable(coverage)) {
            when (resolvedBinding!!.experimentId) {
                "math-functions" -> FunctionGraphLab(modifier = Modifier.fillMaxWidth())
                "physics-ohm" -> CircuitLessonLab(modifier = Modifier.fillMaxWidth())
                "cyber-risk" -> CyberDefenseSandbox(modifier = Modifier.fillMaxWidth())
                else -> UniversalLabWorkbench(
                    experimentId = resolvedBinding.experimentId,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
                UniversalLabWorkbench(
                    experimentId = resolvedBinding!!.experimentId,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Text(
                "التجربة التفاعلية لهذا العنصر قيد الإعداد أو تحتاج مراجعة قبل النشر.",
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
