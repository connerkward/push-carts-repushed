package io.github.connerkward.pushcarts;

import static org.junit.jupiter.api.Assertions.*;

import io.github.connerkward.pushcarts.WearModel.State;
import org.junit.jupiter.api.Test;

class WearModelTest {
    @Test void accruesDistanceOverBlocksPerPoint() { assertEquals(30f, WearModel.accrue(0f, 600, 1.0, 1.0, 20), 1e-4); }

    @Test void roadsWearSlower() {
        assertEquals(15f, WearModel.accrue(0f, 600, 0.5, 1.0, 20), 1e-4);
    }

    @Test void fullCartWearsFasterByCap() {
        assertEquals(1.5, WearModel.loadMultiplier(1.0, 0.5), 1e-9);
        assertEquals(1.0, WearModel.loadMultiplier(0.0, 0.5), 1e-9);
        assertEquals(1.5, WearModel.loadMultiplier(7.0, 0.5), 1e-9);
    }

    @Test void clampsAndBreaks() {
        float w = WearModel.accrue(99f, 100000, 1.0, 1.0, 20);
        assertEquals(WearModel.MAX_WEAR, w, 0f);
        assertEquals(State.BROKEN, WearModel.state(w));
        assertEquals(30f, WearModel.accrue(30f, -5, 1.0, 1.0, 20), 0f);
    }

    @Test void statesAndPercent() {
        assertEquals(State.SOUND, WearModel.state(39.9f));
        assertEquals(State.WORN, WearModel.state(40f));
        assertEquals(State.DAMAGED, WearModel.state(75f));
        assertEquals(60, WearModel.conditionPercent(40f));
    }
}
