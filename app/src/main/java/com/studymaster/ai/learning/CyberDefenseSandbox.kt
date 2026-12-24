package com.studymaster.ai.learning

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class CyberDefenseControls(
    val multiFactorAuthentication: Boolean = false,
    val firewall: Boolean = false,
    val securityUpdates: Boolean = false,
    val backups: Boolean = false,
    val leastPrivilege: Boolean = false
)

object CyberDefenseSandboxEngine {
    fun riskScore(exposure: Int, controls: CyberDefenseControls): Int {
        require(exposure in 0..100)
        val reduction = (if (controls.multiFactorAuthentication) 18 else 0) +
            (if (controls.firewall) 20 else 0) +
            (if (controls.securityUpdates) 17 else 0) +
            (if (controls.backups) 12 else 0) +
            (if (controls.leastPrivilege) 13 else 0)
        return (exposure - reduction).coerceIn(0, 100)
    }
}

@Composable
fun CyberDefenseSandbox(modifier: Modifier = Modifier) {
    var controls by remember { mutableStateOf(CyberDefenseControls()) }
    val risk = CyberDefenseSandboxEngine.riskScore(80, controls)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("مختبر الدفاع السيبراني المعزول", style = MaterialTheme.typography.titleMedium)
        Text("شبكة تدريب اصطناعية — لا تتصل بأجهزة أو أهداف حقيقية.")
        Canvas(Modifier.fillMaxWidth().height(130.dp)) {
            val points = listOf(
                Offset(size.width * 0.5f, size.height * 0.18f),
                Offset(size.width * 0.22f, size.height * 0.78f),
                Offset(size.width * 0.78f, size.height * 0.78f)
            )
            drawLine(Color(0xFF9CAFC4), points[0], points[1], 3f)
            drawLine(Color(0xFF9CAFC4), points[0], points[2], 3f)
            val nodeColor = if (risk <= 30) Color(0xFF55D6A5) else if (risk <= 60) Color(0xFFFFC66D) else Color(0xFFFF7E85)
            points.forEach { drawCircle(nodeColor, 16f, it) }
        }
        Text("مؤشر المخاطر الافتراضي: $risk / 100")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { controls = controls.copy(multiFactorAuthentication = !controls.multiFactorAuthentication) }) {
                Text(if (controls.multiFactorAuthentication) "إيقاف المصادقة المتعددة" else "تفعيل المصادقة المتعددة")
            }
            Button(onClick = { controls = controls.copy(firewall = !controls.firewall) }) {
                Text(if (controls.firewall) "إيقاف الجدار" else "تفعيل الجدار")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { controls = controls.copy(securityUpdates = !controls.securityUpdates) }) {
                Text(if (controls.securityUpdates) "إلغاء التحديثات" else "تثبيت التحديثات")
            }
            Button(onClick = { controls = controls.copy(backups = !controls.backups) }) {
                Text(if (controls.backups) "إيقاف النسخ" else "تفعيل النسخ الاحتياطي")
            }
        }
        Button(onClick = { controls = controls.copy(leastPrivilege = !controls.leastPrivilege) }) {
            Text(if (controls.leastPrivilege) "إلغاء أقل صلاحية" else "تطبيق أقل صلاحية")
        }
        Text("غيّر ضوابط الحماية ولاحظ انخفاض المؤشر في بيئة تدريب افتراضية.")
    }
}
