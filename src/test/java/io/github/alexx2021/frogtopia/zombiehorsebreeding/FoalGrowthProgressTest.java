package io.github.alexx2021.frogtopia.zombiehorsebreeding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class FoalGrowthProgressTest {
    @Test
    void unlockedGrowthSubtractsElapsedTicks() {
        assertEquals(23_980L, FoalGrowthProgress.advance(24_000L, 20L, false));
    }

    @Test
    void ageLockedGrowthDoesNotAdvance() {
        assertEquals(24_000L, FoalGrowthProgress.advance(24_000L, 1_200L, true));
    }

    @Test
    void growthSaturatesAtZero() {
        assertEquals(0L, FoalGrowthProgress.advance(20L, 21L, false));
    }

    @Test
    void largeGrowthDurationsDoNotOverflow() {
        assertEquals(
                Long.MAX_VALUE - 20L,
                FoalGrowthProgress.advance(Long.MAX_VALUE, 20L, false)
        );
        assertEquals(0L, FoalGrowthProgress.advance(Long.MAX_VALUE, Long.MAX_VALUE, false));
    }

    @Test
    void nonPositiveConfiguredDurationUsesDefault() {
        assertEquals(24_000L, FoalGrowthProgress.normalizeDuration(0L, 24_000L));
        assertEquals(24_000L, FoalGrowthProgress.normalizeDuration(-1L, 24_000L));
    }

    @Test
    void positiveConfiguredDurationIsPreserved() {
        assertEquals(48_000L, FoalGrowthProgress.normalizeDuration(48_000L, 24_000L));
    }

    @Test
    void invalidDefaultDurationIsRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> FoalGrowthProgress.normalizeDuration(1L, 0L)
        );
    }
}
