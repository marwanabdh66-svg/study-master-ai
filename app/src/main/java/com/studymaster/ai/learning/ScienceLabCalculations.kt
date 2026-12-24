package com.studymaster.ai.learning

data class ScienceLabResult(
    val value: Double,
    val unit: String,
    val formula: String
)

object ScienceLabCalculations {
    fun density(massGrams: Double, volumeCm3: Double): ScienceLabResult {
        require(massGrams > 0 && massGrams.isFinite()) { "mass must be positive" }
        require(volumeCm3 > 0 && volumeCm3.isFinite()) { "volume must be positive" }
        return ScienceLabResult(massGrams / volumeCm3, "g/cm³", "الكثافة = الكتلة ÷ الحجم")
    }

    fun speed(distanceMeters: Double, timeSeconds: Double): ScienceLabResult {
        require(distanceMeters >= 0 && distanceMeters.isFinite()) { "distance must be non-negative" }
        require(timeSeconds > 0 && timeSeconds.isFinite()) { "time must be positive" }
        return ScienceLabResult(distanceMeters / timeSeconds, "m/s", "السرعة = المسافة ÷ الزمن")
    }

    fun ohmsLaw(voltageVolts: Double, resistanceOhms: Double): ScienceLabResult {
        require(voltageVolts.isFinite() && resistanceOhms > 0 && resistanceOhms.isFinite()) {
            "voltage must be finite and resistance must be positive"
        }
        return ScienceLabResult(voltageVolts / resistanceOhms, "A", "شدة التيار = فرق الجهد ÷ المقاومة")
    }
}
