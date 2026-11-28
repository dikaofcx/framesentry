package com.dika.framesentry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class QualityStepPolicyTest {
    @Test
    void integerQualityStopsAtConfiguredMinimumAndRecoversOneAtATime() {
        assertEquals(7, QualityStepPolicy.reduceInteger(8, 7));
        assertEquals(7, QualityStepPolicy.reduceInteger(7, 7));
        assertEquals(9, QualityStepPolicy.recoverInteger(8, 9));
        assertEquals(10, QualityStepPolicy.recoverInteger(10, 9));
    }

    @Test
    void decimalQualityUsesConfiguredStepAndDoesNotCrossItsBounds() {
        assertEquals(0.5, QualityStepPolicy.reduceDecimal(0.6, 0.5, 0.1), 0.0001);
        assertEquals(0.5, QualityStepPolicy.reduceDecimal(0.5, 0.5, 0.1), 0.0001);
        assertEquals(0.7, QualityStepPolicy.recoverDecimal(0.6, 0.7, 0.1), 0.0001);
        assertEquals(0.8, QualityStepPolicy.recoverDecimal(0.8, 0.7, 0.1), 0.0001);
    }

    @Test
    void enumQualityMovesOneLevelAndNeverRecoversPastItsBaseline() {
        assertEquals(1, QualityStepPolicy.reduceLevel(2));
        assertEquals(0, QualityStepPolicy.reduceLevel(0));
        assertEquals(2, QualityStepPolicy.recoverLevel(1, 2));
        assertEquals(3, QualityStepPolicy.recoverLevel(3, 2));
        assertEquals(-1, QualityStepPolicy.recoverLevel(-1, 2));
    }
}
