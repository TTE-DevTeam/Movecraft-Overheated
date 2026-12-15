package me.goodroach.movecraftoverheated.tracking;

import me.goodroach.movecraftoverheated.DataTags;
import me.goodroach.movecraftoverheated.config.OverheatProperties;
import me.goodroach.movecraftoverheated.disaster.BaseDisaster;
import net.countercraft.movecraft.craft.Craft;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.event.Listener;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static me.goodroach.movecraftoverheated.MovecraftOverheated.dispenserHeatUUID;
import static me.goodroach.movecraftoverheated.config.Keys.BASE_HEAT_CAPACITY;
import static me.goodroach.movecraftoverheated.config.Settings.DisasterCheckInterval;
import static org.bukkit.Bukkit.getLogger;

public class WeaponHeatManager extends BukkitRunnable implements Listener {
    private Map<NamespacedKey, DispenserGraph> weapons = new HashMap<>();
    // TODO: Are synchronized maps necessary? Are we ever accessing this async?
    private final Map<UUID, DispenserHeatData> trackedDispensers = new ConcurrentHashMap<>();
    private final Map<Location, DispenserHeatData> location2Dispenser = Collections.synchronizedMap(new WeakHashMap<>());
//    private long prev = 0; // This is just to track the time intervals

    public WeaponHeatManager() {
    }

    @Override
    public void run() {
        long curr = System.currentTimeMillis() / 50;
        // Update location to weapon cache first!
        location2Dispenser.clear();
        // Updates the tracked dispensers
        trackedDispensers.values().forEach(
                dispenserWeapon -> location2Dispenser
                        .put(dispenserWeapon.getLocation(), dispenserWeapon));
        for (DispenserGraph graph : weapons.values()) {
            List<List<DispenserHeatData>> dispenserForest = GraphManager.getForest(graph);

//            if (curr - prev > DisasterCheckInterval) {
//                checkForDisasters(dispenserForest, graph.getWeapon());
//                prev = curr;
//            }

            setHeatFromForest(dispenserForest, graph.getWeapon());
            graph.clear();
        }
    }

    @Nullable
    public DispenserHeatData getByLocation(Location location) {
        DispenserHeatData result = location2Dispenser.getOrDefault(location, null);
        if (result == null) {
            for (DispenserHeatData dispenserHeatData : trackedDispensers.values()) {
                if (dispenserHeatData.getLocation().equals(location)) {
                    result = dispenserHeatData;
                    break;
                }
            }
        }
        return result;
    }

    /**
     * Adds heat to a given dispenser weapon.
     * <p>
     * This method updates the persistent data container of the dispenser's block to track the heat value.
     * It ensures that the dispenser's heat does not go below zero and removes the dispenser from tracking
     * if the heat is reset to zero. It also handles scenarios where the dispenser was not properly tracked
     * due to plugin crashes or bugs.
     * </p>
     *
     * @param dispenserHeatData The dispenser weapon whose heat is being set. This should not be {@code null}.
     * @param amount The heat amount to set for the dispenser. A value less than or equal to zero will reset
     *               the heat and remove the dispenser from tracking.
     * @throws IllegalArgumentException If the dispenser weapon's block is not of type {@link Material#DISPENSER}.
     */
    public void addDispenserHeat(DispenserHeatData dispenserHeatData, int amount) {
        if (dispenserHeatData == null) {
            throw new IllegalArgumentException("DispenserWeapon cannot be null");
        }

        // Check if the dispenserWeapon is already in the map, and if so, get the existing one
        // TODO: Is this necessary?
        DispenserHeatData existingWeapon = trackedDispensers.get(dispenserHeatData.getUuid());
        boolean unknown = existingWeapon == null;
        if (existingWeapon != null) {
            dispenserHeatData = existingWeapon; // Reuse the existing dispenserWeapon object
        }

        Block dispenser = dispenserHeatData.getLocation().getBlock();
        TileState state = (TileState) dispenser.getState();
        PersistentDataContainer dataContainer = state.getPersistentDataContainer();

        // This resets the dispenser's tile state if the plugin did not track it due to a crash or a bug.
        if (!trackedDispensers.containsValue(dispenserHeatData)) {
            //dataContainer.remove(heatKey);
            dataContainer.remove(dispenserHeatUUID);
            dataContainer.set(dispenserHeatUUID, PersistentDataType.STRING, dispenserHeatData.getUuid().toString());
            state.update();
        }

        int currentAmount = dispenserHeatData.getHeat();
        currentAmount += amount;
        dispenserHeatData.setHeat(currentAmount);

        // Cleans the data container and the list of tracked dispensers.
        if (amount <= 0) {
            // TODO: Sure? The dispenserGraph will still hold the reference to it...
            trackedDispensers.remove(dispenserHeatData.getUuid());
            //dataContainer.remove(heatKey);
            dataContainer.remove(dispenserHeatUUID);
            state.update();
        } else if(unknown) {
            trackedDispensers.put(dispenserHeatData.getUuid(), dispenserHeatData);
        }
        getLogger().info("Current dispenser heat: " + dispenserHeatData);
    }


    private void checkDisaster(OverheatProperties overheatProperties) {
    }

    public void removeDispenser(Location location) {

    }

    public void removeDispenser(UUID dispenserUUID) {
        if (dispenserUUID == null) {
            return;
        }
        DispenserHeatData dispenserHeatData = this.trackedDispensers.getOrDefault(dispenserUUID, null);
        if (dispenserHeatData == null) {
            return;
        } else {
            this.weapons.values().forEach(dispenserGraph -> {
                dispenserGraph.removeDispenser(dispenserHeatData);
            });
            this.trackedDispensers.remove(dispenserUUID);
        }
    }

    private void setHeatFromForest(List<List<DispenserHeatData>> forest, OverheatProperties overheatProperties) {
        for (List<DispenserHeatData> dispenserTree : forest) {
            for (DispenserHeatData dispenser : dispenserTree) {
                addDispenserHeat(dispenser, dispenserTree.size() * overheatProperties.heatRate());
            }
        }
    }

    public Map<NamespacedKey, DispenserGraph> getWeapons() {
        return weapons;
    }

    public void addWeapon(OverheatProperties overheatProperties) {
        weapons.put(overheatProperties.itemID(), new DispenserGraph(overheatProperties));
    }

    public Map<UUID, DispenserHeatData> getTrackedDispensers() {
        return trackedDispensers;
    }

    // Checks of a list of weapon instances if the disaster should occur.
    public void checkForDisasters(List<List<DispenserHeatData>> forest, OverheatProperties overheatProperties) {
        for (List<DispenserHeatData> dispenserTree : forest) {
            for (DispenserHeatData dispenser : dispenserTree) {
                checkForADisaster(dispenser, overheatProperties);
            }
        }
    }

    // Checks against the heat threshold for the craft. It should be the craft's size times some threshold value.
    // First, gather the dispenser current heat
    // Second, gather the heat capacity of a craft, should be calculated on craft pilot.
    // Third, check against the ordered list of disasters to which to execute
    // Fourth, execute the necessary disaster if the cooldown is over. Cooldowns are per-disaster.
    // Fifth (secret thing), decide if diasters should occur randomly within the time interval, or deterministically.
    public void checkForADisaster(DispenserHeatData dispenser, OverheatProperties overheatProperties) {
        Craft craft = dispenser.getCraft();
        int currentHeat = dispenser.getHeat();
        if (craft == null) return;

        List<? extends BaseDisaster> disasters = overheatProperties.disasters();
        for (BaseDisaster disaster : disasters) {
            int threshold = (int) (craft.getDataTag(DataTags.HEAT_CAPACITY) * disaster.getThresholdMultiplier());
            long elapsed = dispenser.getDisasterUpdate() - System.currentTimeMillis();

            // Do the time check here.
            if (elapsed < disaster.getDisasterCooldown()) {
                break;
            }

            if (currentHeat < threshold) {
                continue;
            }

            // Man, I'm terrible at naming variables...
            boolean exploded = disaster.executeDisaster(dispenser.getLocation(), craft);

            if (exploded) {
                dispenser.updateLastDisaster();
            }
        }
    }
}
