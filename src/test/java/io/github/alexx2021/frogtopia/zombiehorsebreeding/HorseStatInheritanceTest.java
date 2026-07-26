package io.github.alexx2021.frogtopia.zombiehorsebreeding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class HorseStatInheritanceTest {
    private static final double TOLERANCE = 1.0E-12D;

    @Test
    void centeredRollReturnsTheParentsMidpoint() {
        double value = HorseStatInheritance.createOffspringValue(
                18.0D,
                27.0D,
                HorseStatInheritance.MAX_HEALTH,
                () -> 0.5D
        );

        assertEquals(22.5D, value, TOLERANCE);
    }

    @Test
    void parentValuesAreClampedBeforeTheRoll() {
        double value = HorseStatInheritance.createOffspringValue(
                5.0D,
                40.0D,
                HorseStatInheritance.MAX_HEALTH,
                () -> 0.5D
        );

        assertEquals(22.5D, value, TOLERANCE);
    }

    @Test
    void valueAboveMaximumIsReflectedBackIntoRange() {
        double value = HorseStatInheritance.createOffspringValue(
                30.0D,
                30.0D,
                HorseStatInheritance.MAX_HEALTH,
                () -> 1.0D
        );

        assertEquals(27.75D, value, TOLERANCE);
    }

    @Test
    void valueBelowMinimumIsReflectedBackIntoRange() {
        double value = HorseStatInheritance.createOffspringValue(
                15.0D,
                15.0D,
                HorseStatInheritance.MAX_HEALTH,
                () -> 0.0D
        );

        assertEquals(17.25D, value, TOLERANCE);
    }

    @Test
    void eachStatRollConsumesThreeIndependentRandomValues() {
        AtomicInteger draws = new AtomicInteger();

        for (int stat = 0; stat < 3; stat++) {
            HorseStatInheritance.createOffspringValue(
                    0.4D,
                    1.0D,
                    HorseStatInheritance.JUMP_STRENGTH,
                    () -> {
                        draws.incrementAndGet();
                        return 0.5D;
                    }
            );
        }

        assertEquals(9, draws.get());
    }

    @Test
    void randomOffspringValuesRemainInsideEveryLegalRange() {
        Random random = new Random(20260725L);
        HorseStatInheritance.StatRange[] ranges = {
                HorseStatInheritance.MAX_HEALTH,
                HorseStatInheritance.MOVEMENT_SPEED,
                HorseStatInheritance.JUMP_STRENGTH
        };

        for (HorseStatInheritance.StatRange range : ranges) {
            for (int sample = 0; sample < 10_000; sample++) {
                double firstParent = range.minimum() + random.nextDouble() * range.size();
                double secondParent = range.minimum() + random.nextDouble() * range.size();
                double value = HorseStatInheritance.createOffspringValue(
                        firstParent,
                        secondParent,
                        range,
                        random::nextDouble
                );

                assertTrue(value >= range.minimum() && value <= range.maximum());
            }
        }
    }
}
