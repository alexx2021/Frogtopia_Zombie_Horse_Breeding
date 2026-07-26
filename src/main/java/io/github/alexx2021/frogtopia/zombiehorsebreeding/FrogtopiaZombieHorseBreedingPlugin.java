package io.github.alexx2021.frogtopia.zombiehorsebreeding;

import org.bukkit.plugin.java.JavaPlugin;

public final class FrogtopiaZombieHorseBreedingPlugin extends JavaPlugin {
    private static final long DEFAULT_GROWTH_DURATION_TICKS = 24_000L;

    private FoalGrowthService foalGrowthService;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        long configuredDuration = getConfig().getLong("growth-duration-ticks", DEFAULT_GROWTH_DURATION_TICKS);
        long growthDuration = FoalGrowthProgress.normalizeDuration(
                configuredDuration,
                DEFAULT_GROWTH_DURATION_TICKS
        );
        if (growthDuration != configuredDuration) {
            getLogger().warning(
                    "growth-duration-ticks must be positive; using the default of "
                            + DEFAULT_GROWTH_DURATION_TICKS
            );
        }

        foalGrowthService = new FoalGrowthService(this, growthDuration);
        getServer().getPluginManager().registerEvents(foalGrowthService, this);
        getServer().getPluginManager().registerEvents(new BreedingListener(foalGrowthService), this);
        foalGrowthService.start();
        getLogger().info("Frogtopia Zombie Horse Breeding was enabled.");
    }

    @Override
    public void onDisable() {
        if (foalGrowthService != null) {
            foalGrowthService.stop();
            foalGrowthService = null;
        }
    }
}
