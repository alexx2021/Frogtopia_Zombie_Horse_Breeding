package io.github.alexx2021.frogtopia.zombiehorsebreeding;

import org.bukkit.plugin.java.JavaPlugin;

public final class FrogtopiaZombieHorseBreedingPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(new BreedingListener(), this);
        getLogger().info("Frogtopia Zombie Horse Breeding was enabled.");
    }
}
