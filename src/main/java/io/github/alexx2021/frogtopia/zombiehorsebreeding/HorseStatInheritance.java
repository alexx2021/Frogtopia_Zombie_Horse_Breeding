package io.github.alexx2021.frogtopia.zombiehorsebreeding;

import java.util.function.DoubleSupplier;

final class HorseStatInheritance {
    static final StatRange MAX_HEALTH = new StatRange(15.0D, 30.0D);
    static final StatRange MOVEMENT_SPEED = new StatRange(0.1125D, 0.3375D);
    static final StatRange JUMP_STRENGTH = new StatRange(0.4D, 1.0D);

    private HorseStatInheritance() {
    }

    static double createOffspringValue(
            double firstParent,
            double secondParent,
            StatRange range,
            DoubleSupplier random
    ) {
        double firstValue = range.clamp(firstParent);
        double secondValue = range.clamp(secondParent);
        double spread = Math.abs(firstValue - secondValue) + 0.3D * range.size();
        double midpoint = (firstValue + secondValue) / 2.0D;
        double roll = (random.getAsDouble() + random.getAsDouble() + random.getAsDouble()) / 3.0D - 0.5D;
        double value = midpoint + spread * roll;

        if (value > range.maximum()) {
            return range.maximum() - (value - range.maximum());
        }
        if (value < range.minimum()) {
            return range.minimum() + (range.minimum() - value);
        }
        return value;
    }

    record StatRange(double minimum, double maximum) {
        StatRange {
            if (!Double.isFinite(minimum) || !Double.isFinite(maximum) || minimum >= maximum) {
                throw new IllegalArgumentException("Stat range must contain finite, increasing bounds");
            }
        }

        double clamp(double value) {
            return Math.max(minimum, Math.min(maximum, value));
        }

        double size() {
            return maximum - minimum;
        }
    }
}
