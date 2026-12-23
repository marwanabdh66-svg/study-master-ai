package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Test

class CyberDefenseSandboxTest {
    @Test
    fun defensiveControlsReduceOnlySyntheticRiskScore() {
        assertEquals(80, CyberDefenseSandboxEngine.riskScore(80, CyberDefenseControls()))
        assertEquals(
            0,
            CyberDefenseSandboxEngine.riskScore(
                80,
                CyberDefenseControls(true, true, true, true, true)
            )
        )
    }

    @Test
    fun rejectsOutOfRangeSyntheticExposure() {
        assertEquals(false, runCatching {
            CyberDefenseSandboxEngine.riskScore(101, CyberDefenseControls())
        }.isSuccess)
    }
}
