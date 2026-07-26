package io.github.alexx2021.frogtopia.zombiehorsebreeding;

import java.util.List;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.SkeletonHorse;
import org.bukkit.entity.ZombieHorse;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public final class BreedingListener implements Listener {
    @EventHandler
    public void onEntityClick(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Entity entity = event.getRightClicked();
        if (entity instanceof AbstractHorse horse) {
            if (!(horse instanceof SkeletonHorse) && !(horse instanceof ZombieHorse)) {
                return;
            }

            Player player = event.getPlayer();
            ItemStack itemInHand = player.getInventory().getItemInMainHand();
            List<Entity> nearbyEntities = horse.getNearbyEntities(8.0D, 1.0D, 8.0D);
            if (horse.getLoveModeTicks() != 0 || horse.getAge() != 0) {
                return;
            }
            if (!isBreedingFood(itemInHand.getType())) {
                return;
            }

            if (horse instanceof SkeletonHorse skeletonHorse) {
                for (Entity nearbyEntity : nearbyEntities) {
                    if (nearbyEntity instanceof SkeletonHorse mate && mate.getLoveModeTicks() > 0 && mate.isAdult()) {
                        spawnBaby(skeletonHorse, mate, EntityType.SKELETON_HORSE);
                        break;
                    }
                }
            } else {
                ZombieHorse zombieHorse = (ZombieHorse) horse;
                for (Entity nearbyEntity : nearbyEntities) {
                    if (nearbyEntity instanceof ZombieHorse mate && mate.getLoveModeTicks() > 0 && mate.isAdult()) {
                        spawnBaby(zombieHorse, mate, EntityType.ZOMBIE_HORSE);
                        break;
                    }
                }
            }

            horse.setLoveModeTicks(400);
            if (player.getGameMode() != GameMode.CREATIVE) {
                itemInHand.setAmount(itemInHand.getAmount() - 1);
            }
            spawnBreedingParticles(horse);
        }
    }

    @EventHandler
    public void doNotMountHorse(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Entity entity = event.getRightClicked();
        boolean isBreedableHorse = entity instanceof SkeletonHorse || entity instanceof ZombieHorse;
        Material itemType = event.getPlayer().getInventory().getItemInMainHand().getType();
        if (isBreedableHorse && isBreedingFood(itemType)) {
            event.setCancelled(true);
        }
    }

    private boolean isBreedingFood(Material material) {
        return material == Material.GOLDEN_CARROT || material == Material.GOLDEN_APPLE;
    }

    private void spawnBaby(AbstractHorse parent, AbstractHorse mate, EntityType babyType) {
        spawnBreedingParticles(mate);

        Location birthLocation = new Location(
                parent.getWorld(),
                (parent.getLocation().getX() + mate.getLocation().getX()) / 2.0D,
                parent.getLocation().getY(),
                (parent.getLocation().getZ() + mate.getLocation().getZ()) / 2.0D
        );

        parent.getWorld().strikeLightningEffect(birthLocation);
        AbstractHorse newborn = (AbstractHorse) parent.getWorld().spawnEntity(birthLocation, babyType);
        newborn.setBaby();
        newborn.setTamed(true);

        resetBreedingState(parent);
        resetBreedingState(mate);
    }

    private void resetBreedingState(AbstractHorse horse) {
        horse.setLoveModeTicks(0);
        horse.setAge(6000);
    }

    private void spawnBreedingParticles(AbstractHorse horse) {
        Location location = horse.getLocation();
        horse.getWorld().spawnParticle(
                Particle.DAMAGE_INDICATOR,
                location.getX(),
                location.getY() + 1.0D,
                location.getZ(),
                10
        );
    }
}
