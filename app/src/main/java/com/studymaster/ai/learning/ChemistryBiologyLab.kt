package com.studymaster.ai.learning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ChemistryBiologyLab(modifier: Modifier = Modifier) {
    var mass by remember { mutableDoubleStateOf(18.0) }
    var molarMass by remember { mutableDoubleStateOf(18.0) }
    var volume by remember { mutableDoubleStateOf(1.0) }
    var parentOne by remember { mutableStateOf("Aa") }
    var parentTwo by remember { mutableStateOf("Aa") }
    val moles = ChemistryLabCalculations.amountOfSubstance(mass, molarMass)
    val concentration = ChemistryLabCalculations.molarConcentration(moles, volume)
    val genetics = GeneticsLabEngine.cross(parentOne, parentTwo)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("مختبر الكيمياء", style = MaterialTheme.typography.titleMedium)
        Text("الكتلة: %.1f غرام".format(mass))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { mass = (mass - 1.0).coerceAtLeast(1.0) }) { Text("تقليل الكتلة") }
            Button(onClick = { mass = (mass + 1.0).coerceAtMost(100.0) }) { Text("زيادة الكتلة") }
        }
        Text("الكتلة المولية: %.1f غ/مول".format(molarMass))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { molarMass = (molarMass - 1.0).coerceAtLeast(1.0) }) { Text("تقليل الكتلة المولية") }
            Button(onClick = { molarMass = (molarMass + 1.0).coerceAtMost(100.0) }) { Text("زيادتها") }
        }
        Text("الحجم: %.1f لتر — كمية المادة: %.2f مول — التركيز: %.2f مول/لتر".format(
            volume, moles, concentration
        ))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { volume = (volume - 0.5).coerceAtLeast(0.5) }) { Text("تقليل الحجم") }
            Button(onClick = { volume = (volume + 0.5).coerceAtMost(10.0) }) { Text("زيادة الحجم") }
        }
        Text("مختبر الأحياء — مربع بانيت", style = MaterialTheme.typography.titleMedium)
        Text("الوالد الأول: $parentOne")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { parentOne = if (parentOne == "Aa") "AA" else "Aa" }) { Text("تغيير جينات الأول") }
            Button(onClick = { parentTwo = if (parentTwo == "Aa") "aa" else "Aa" }) { Text("تغيير جينات الثاني") }
        }
        Text("الوالد الثاني: $parentTwo")
        Text("النتائج: ${genetics.genotypeCounts.entries.joinToString("، ") { "${it.key}: ${it.value}/4" }}")
        Text("هذه محاكاة تعليمية مبسطة لوراثة جين واحد.")
    }
}
