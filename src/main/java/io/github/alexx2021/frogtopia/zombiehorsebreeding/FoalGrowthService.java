package io.github.alexx2021.frogtopia.zombiehorsebreeding;

import com.destroystokyo.paper.event.entity.EntityAddToWorldEvent;
import com.destroystokyo.paper.event.entity.EntityRemoveFromWorldEvent;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Entity;
import org.bukkit.entity.SkeletonHorse;
import org.bukkit.entity.ZombieHorse;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

final class FoalGrowthService implements Listener {
    private static final long CHECK_INTERVAL_TICKS = 20L;
    private static final int CHECKPOINT_INTERVAL_TICKS = 1_200;

    private final JavaPlugin plugin;
    private final long growthDurationTicks;
    private final NamespacedKey remainingGrowthKey;
    private final Map<UUID, TrackedFoal> trackedFoals = new HashMap<>();

    private BukkitTask growthTask;
    private int lastCheckpointTick;

    FoalGrowthService(JavaPlugin plugin, long growthDurationTicks) {
        this.plugin = plugin;
        this.growthDurationTicks = FoalGrowthProgress.normalizeDuration(growthDurationTicks, 24_000L);
        this.remainingGrowthKey = new NamespacedKey(plugin, "remaining_growth_ticks");
    }

    void start() {
        if (growthTask != null) {
            throw new IllegalStateException("Foal growth service is already running");
        }

        int currentTick = Bukkit.getCurrentTick();
        lastCheckpointTick = currentTick;
        recoverLoadedFoals(currentTick);
        growthTask = Bukkit.getScheduler().runTaskTimer(
                plugin,
                this::updateTrackedFoals,
                CHECK_INTERVAL_TICKS,
                CHECK_INTERVAL_TICKS
        );
    }

    void stop() {
        if (growthTask != null) {
            growthTask.cancel();
            growthTask = null;
        }

        int currentTick = Bukkit.getCurrentTick();
        for (TrackedFoal trackedFoal : trackedFoals.values()) {
            updateProgress(trackedFoal, currentTick);
            finishOrPersist(trackedFoal.horse(), trackedFoal.remainingTicks());
        }
        trackedFoals.clear();
    }

    void trackNewborn(AbstractHorse newborn) {
        if (!isManagedType(newborn) || newborn.isAdult()) {
            throw new IllegalArgumentException("Only baby zombie and skeleton horses can be tracked");
        }

        newborn.getPersistentDataContainer().set(
                remainingGrowthKey,
                PersistentDataType.LONG,
                growthDurationTicks
        );
        trackLoadedFoal(newborn, growthDurationTicks, Bukkit.getCurrentTick());
    }

    @EventHandler
    public void onEntityAdded(EntityAddToWorldEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof AbstractHorse horse) || !isManagedType(horse)) {
            return;
        }

        Long remainingTicks = readRemainingTicks(horse);
        if (remainingTicks != null) {
            trackLoadedFoal(horse, remainingTicks, Bukkit.getCurrentTick());
        }
    }

    @EventHandler
    public void onEntityRemoved(EntityRemoveFromWorldEvent event) {
        TrackedFoal trackedFoal = trackedFoals.remove(event.getEntity().getUniqueId());
        if (trackedFoal == null) {
            return;
        }

        updateProgress(trackedFoal, Bukkit.getCurrentTick());
        finishOrPersist(trackedFoal.horse(), trackedFoal.remainingTicks());
    }

    private void recoverLoadedFoals(int currentTick) {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntitiesByClasses(ZombieHorse.class, SkeletonHorse.class)) {
                AbstractHorse horse = (AbstractHorse) entity;
                Long remainingTicks = readRemainingTicks(horse);
                if (remainingTicks != null) {
                    trackLoadedFoal(horse, remainingTicks, currentTick);
                }
            }
        }
    }

    private void trackLoadedFoal(AbstractHorse horse, long remainingTicks, int currentTick) {
        if (horse.isAdult()) {
            clearProgress(horse);
            trackedFoals.remove(horse.getUniqueId());
            return;
        }

        long normalizedRemaining = Math.max(0L, remainingTicks);
        if (normalizedRemaining == 0L) {
            mature(horse);
            trackedFoals.remove(horse.getUniqueId());
            return;
        }

        trackedFoals.put(
                horse.getUniqueId(),
                new TrackedFoal(horse, normalizedRemaining, currentTick)
        );
    }

    private void updateTrackedFoals() {
        int currentTick = Bukkit.getCurrentTick();
        boolean checkpoint = elapsedTicks(lastCheckpointTick, currentTick) >= CHECKPOINT_INTERVAL_TICKS;
        Iterator<TrackedFoal> iterator = trackedFoals.values().iterator();

        while (iterator.hasNext()) {
            TrackedFoal trackedFoal = iterator.next();
            AbstractHorse horse = trackedFoal.horse();
            if (!horse.isValid() || horse.isDead()) {
                iterator.remove();
                continue;
            }
            if (horse.isAdult()) {
                clearProgress(horse);
                iterator.remove();
                continue;
            }

            updateProgress(trackedFoal, currentTick);
            if (trackedFoal.remainingTicks() == 0L) {
                mature(horse);
                iterator.remove();
            } else if (checkpoint) {
                persistProgress(horse, trackedFoal.remainingTicks());
            }
        }

        if (checkpoint) {
            lastCheckpointTick = currentTick;
        }
    }

    private void updateProgress(TrackedFoal trackedFoal, int currentTick) {
        int elapsedTicks = elapsedTicks(trackedFoal.lastUpdateTick(), currentTick);
        trackedFoal.setRemainingTicks(FoalGrowthProgress.advance(
                trackedFoal.remainingTicks(),
                elapsedTicks,
                trackedFoal.horse().getAgeLock()
        ));
        trackedFoal.setLastUpdateTick(currentTick);
    }

    private void finishOrPersist(AbstractHorse horse, long remainingTicks) {
        if (horse.isAdult()) {
            clearProgress(horse);
        } else if (remainingTicks == 0L) {
            mature(horse);
        } else {
            persistProgress(horse, remainingTicks);
        }
    }

    private void mature(AbstractHorse horse) {
        horse.setAdult();
        clearProgress(horse);
    }

    private void persistProgress(AbstractHorse horse, long remainingTicks) {
        horse.getPersistentDataContainer().set(
                remainingGrowthKey,
                PersistentDataType.LONG,
                remainingTicks
        );
    }

    private void clearProgress(AbstractHorse horse) {
        horse.getPersistentDataContainer().remove(remainingGrowthKey);
    }

    private Long readRemainingTicks(AbstractHorse horse) {
        PersistentDataContainer data = horse.getPersistentDataContainer();
        return data.get(remainingGrowthKey, PersistentDataType.LONG);
    }

    private boolean isManagedType(AbstractHorse horse) {
        return horse instanceof ZombieHorse || horse instanceof SkeletonHorse;
    }

    private int elapsedTicks(int previousTick, int currentTick) {
        return Math.max(0, currentTick - previousTick);
    }

    private static final class TrackedFoal {
        private final AbstractHorse horse;
        private long remainingTicks;
        private int lastUpdateTick;

        private TrackedFoal(AbstractHorse horse, long remainingTicks, int lastUpdateTick) {
            this.horse = horse;
            this.remainingTicks = remainingTicks;
            this.lastUpdateTick = lastUpdateTick;
        }

        private AbstractHorse horse() {
            return horse;
        }

        private long remainingTicks() {
            return remainingTicks;
        }

        private void setRemainingTicks(long remainingTicks) {
            this.remainingTicks = remainingTicks;
        }

        private int lastUpdateTick() {
            return lastUpdateTick;
        }

        private void setLastUpdateTick(int lastUpdateTick) {
            this.lastUpdateTick = lastUpdateTick;
        }
    }
}
