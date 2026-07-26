package io.github.alexx2021.frogtopia.zombiehorsebreeding;

final class FoalGrowthProgress {
    private FoalGrowthProgress() {
    }

    static long advance(long remainingTicks, long elapsedTicks, boolean ageLocked) {
        if (remainingTicks <= 0L) {
            return 0L;
        }
        if (elapsedTicks <= 0L || ageLocked) {
            return remainingTicks;
        }
        if (elapsedTicks >= remainingTicks) {
            return 0L;
        }
        return remainingTicks - elapsedTicks;
    }

    static long normalizeDuration(long configuredTicks, long defaultTicks) {
        if (defaultTicks <= 0L) {
            throw new IllegalArgumentException("Default growth duration must be positive");
        }
        return configuredTicks > 0L ? configuredTicks : defaultTicks;
    }
}
