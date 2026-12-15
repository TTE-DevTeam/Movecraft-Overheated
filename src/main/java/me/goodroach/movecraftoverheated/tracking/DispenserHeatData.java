package me.goodroach.movecraftoverheated.tracking;

import me.goodroach.movecraftoverheated.config.Settings;
import net.countercraft.movecraft.MovecraftLocation;
import net.countercraft.movecraft.TrackedLocation;
import net.countercraft.movecraft.craft.Craft;
import net.countercraft.movecraft.craft.SubCraft;
import net.countercraft.movecraft.util.MathUtils;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import static me.goodroach.movecraftoverheated.MovecraftOverheated.craftHeatKey;

public class DispenserHeatData {
    private final Vector vector;
    private final Location absolute;
    private final UUID uuid;
    private long lastDisaster;
    private WeakReference<TrackedLocation> tracked = new WeakReference<>(null);
    private WeakReference<Craft> craft = new WeakReference<>(null);

    private long lastHeatUpdate;
    private int heatValue;

    public DispenserHeatData(Vector vector, Location absolute) {
        this.vector = vector;
        this.absolute = absolute;
        this.lastHeatUpdate = System.currentTimeMillis();
        this.lastDisaster = System.currentTimeMillis();
        uuid = UUID.randomUUID();
    }

    public int getHeat() {
        long timeDifference = Math.abs(this.lastHeatUpdate - System.currentTimeMillis());
        int cooledValue = (int)(timeDifference * Settings.CooldownPerTick);
        if (cooledValue > 0) {
            this.heatValue -= cooledValue;
        }
        this.lastHeatUpdate = System.currentTimeMillis();
        return this.heatValue;
    }

    public void setHeat(int value) {
        this.lastHeatUpdate = System.currentTimeMillis();
        this.heatValue = value;
    }

    public long getDisasterUpdate() {
        return lastDisaster;
    }

    public void updateLastDisaster() {
        this.lastDisaster = System.currentTimeMillis();
    }

    public Vector getVector() {
        return vector;
    }

    // when unbinding from a craft, update the absolute location!
    public void unbindFromCraft(@NotNull Craft craft) {
        if (this.getTrackedLocation() == null) {
            // technically, this is an error case...
            return;
        }
        if (this.getCraft() == craft || (craft instanceof SubCraft subCraft && subCraft.getParent() == this.getCraft())) {
            Location tracked = getTrackedLocation().getAbsoluteLocation().toBukkit(getCraft().getWorld());
            if (!tracked.equals(this.absolute)) {
                this.absolute.setWorld(tracked.getWorld());
                this.absolute.set(tracked.getX(), tracked.getY(), tracked.getZ());
            }
        }
    }

    // TODO: Look into why boolean was needed for this method
    public boolean bindToCraft(@Nullable Craft craft) {
        if (craft == null) {
            craft = MathUtils.getCraftByPersistentBlockData(absolute);
        }
        if (craft == null) {
            return false;
        }

        Craft alreadyKnownCraft = getCraft();

        // we are already bound to this craft!
        if (alreadyKnownCraft != null && alreadyKnownCraft.getUUID().equals(craft.getUUID()) && this.getTrackedLocation() != null) {
            return true;
        }

        // Movecraft itself shoudl do the transition stuff! We should not care about it at all!
        if (craft instanceof SubCraft subCraft && alreadyKnownCraft == subCraft.getParent() && subCraft.getParent() != null) {
            // We only need to update our craft reference, movecraft itself cares about updating the tracked location!
            this.craft = new WeakReference<>(craft);
            return true;
        }

        this.craft = new WeakReference<>(craft);
        return true;
    }

    public Location getLocation() {
        if (getTrackedLocation() != null && getCraft() != null) {
            return getTrackedLocation().getAbsoluteLocation().toBukkit(getCraft().getWorld());
        }
        return this.absolute;
    }

    @Nullable
    protected TrackedLocation getTrackedLocation() {
        return this.tracked.get();
    }

    @Nullable
    public Craft getCraft() {
        return this.craft.get();
    }

    public UUID getUuid() {
        return uuid;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DispenserHeatData that = (DispenserHeatData) obj;
        return this.getLocation().equals(that.getLocation()) && this.getVector().equals(that.getVector());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getLocation(), getVector());
    }
}
