package com.studymaster.ai.learning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Renders the exact lab explicitly bound to one object in a textbook page. */
@Composable
fun BookObjectLabExperience(
    item: BookLearningObject,
    binding: BookLabBinding? = null,
    mesh: ThreeDMesh? = null,
    modifier: Modifier = Modifier
) {
    var selectedPartId by remember(item.objectId, mesh) { mutableStateOf<String?>(null) }
    var hiddenPartIds by remember(item.objectId, mesh) { mutableStateOf<Set<String>>(emptySet()) }
    // Only an explicit, verified manifest binding may enable a lesson experiment.
    val resolvedBinding = binding
    val coverage = resolvedBinding?.let { selectedBinding ->
        BookLabCoveragePolicy.audit(
            objects = listOf(item),
            bindings = listOf(selectedBinding),
            experiments = UniversalLabCatalog.experiments
        ).singleOrNull()
    }
    val isReady = coverage != null && BookLabCoveragePolicy.isPublishable(coverage)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (item.modelId != null && mesh != null) {
            Text("مجسم الدرس: ${item.displayName}", style = MaterialTheme.typography.titleMedium)
            ThreeDMeshViewer(
                mesh = mesh,
                modifier = Modifier.fillMaxWidth().height(240.dp),
                highlightedTriangleIndices = mesh.parts
                    .firstOrNull { it.partId == selectedPartId }
                    ?.triangleIndices?.toSet().orEmpty(),
                hiddenTriangleIndices = ThreeDMeshVisibility.hiddenTriangleIndices(mesh, hiddenPartIds),
                onTriangleTap = { triangleIndex ->
                    selectedPartId = ThreeDMeshPartSelection.nextPartId(
                        parts = mesh.parts,
                        triangleIndex = triangleIndex,
                        currentPartId = selectedPartId
                    )
                }
            )
            if (mesh.parts.isNotEmpty()) {
                Text("اختر جزءاً من المجسم لمعرفة اسمه ووظيفته", style = MaterialTheme.typography.labelLarge)
                mesh.parts.forEach { part ->
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            selectedPartId = if (selectedPartId == part.partId) null else part.partId
                        }
                    ) {
                        Text(
                            if (selectedPartId == part.partId) "✓ ${part.displayName} — محدد"
                            else part.displayName
                        )
                    }
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val nextHiddenPartIds = if (part.partId in hiddenPartIds) {
                                hiddenPartIds - part.partId
                            } else {
                                hiddenPartIds + part.partId
                            }
                            hiddenPartIds = nextHiddenPartIds
                            if (selectedPartId == part.partId && part.partId in nextHiddenPartIds) selectedPartId = null
                        }
                    ) {
                        Text(if (part.partId in hiddenPartIds) "إظهار ${part.displayName}" else "إخفاء ${part.displayName}")
                    }
                    if (selectedPartId == part.partId) {
                        Text(
                            part.explanation,
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                Text(
                    "لم تُرفق أسماء أجزاء موثقة بهذا المجسم بعد.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        } else if (item.modelId != null) {
            Text(
                "المجسم المرتبط بهذا العنصر غير متوفر في حزمة الكتاب.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(item.displayName, style = MaterialTheme.typography.titleMedium)
                if (isReady && resolvedBinding != null) {
                    Text(
                        "تجربة مرتبطة بهذا العنصر",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "طرق التفاعل: " + resolvedBinding.interactionModes
                            .sortedBy { it.ordinal }
                            .joinToString(" • ") { it.arabicLabel() },
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        resolvedBinding.safetyClass.arabicDescription(),
                        color = MaterialTheme.colorScheme.secondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    Text(
                        "التجربة التفاعلية لهذا العنصر قيد الإعداد أو تحتاج مراجعة قبل النشر.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        if (isReady && resolvedBinding != null) {
            when (resolvedBinding.experimentId) {
                "math-functions" -> FunctionGraphLab(modifier = Modifier.fillMaxWidth())
                "physics-ohm" -> CircuitLessonLab(modifier = Modifier.fillMaxWidth())
                "cyber-risk" -> CyberDefenseSandbox(modifier = Modifier.fillMaxWidth())
                else -> UniversalLabWorkbench(
                    experimentId = resolvedBinding.experimentId,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun BookLabInteractionMode.arabicLabel(): String = when (this) {
    BookLabInteractionMode.ROTATE_3D -> "تدوير المجسم"
    BookLabInteractionMode.ZOOM_3D -> "تكبير وتصغير"
    BookLabInteractionMode.ADJUST_PARAMETERS -> "تغيير القيم"
    BookLabInteractionMode.CONNECT_COMPONENTS -> "توصيل المكونات"
    BookLabInteractionMode.DISCONNECT_COMPONENTS -> "فصل المكونات"
    BookLabInteractionMode.OBSERVE_SIMULATION -> "مشاهدة المحاكاة"
    BookLabInteractionMode.ANNOTATE_PARTS -> "تحديد الأجزاء"
    BookLabInteractionMode.RUN_VIRTUAL_SCENARIO -> "تشغيل سيناريو افتراضي"
    BookLabInteractionMode.STEP_BY_STEP_PRACTICE -> "تدريب خطوة بخطوة"
    BookLabInteractionMode.MEASURE_AND_COMPARE -> "القياس والمقارنة"
    BookLabInteractionMode.DEFENSIVE_SANDBOX -> "بيئة دفاعية معزولة"
}

private fun BookLabSafetyClass.arabicDescription(): String = when (this) {
    BookLabSafetyClass.LOW_RISK_SIMULATION ->
        "محاكاة تعليمية منخفضة المخاطر؛ لا تستبدل التجربة الواقعية الآمنة."
    BookLabSafetyClass.EDUCATIONAL_ONLY ->
        "للتعلم النظري والمحاكاة فقط؛ لا تنفذ تفاعلات كيميائية حقيقية."
    BookLabSafetyClass.CLINICAL_EDUCATION_ONLY ->
        "تعليم طبي افتراضي فقط؛ لا يُستخدم للتشخيص أو اتخاذ قرار علاجي."
    BookLabSafetyClass.DEFENSIVE_SANDBOX ->
        "تدريب دفاعي داخل بيئة اصطناعية معزولة، دون الاتصال بأنظمة حقيقية."
}
