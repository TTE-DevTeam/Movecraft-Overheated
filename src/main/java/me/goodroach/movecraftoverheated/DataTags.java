package me.goodroach.movecraftoverheated;

import net.countercraft.movecraft.craft.datatag.CraftDataTagKey;
import net.countercraft.movecraft.craft.datatag.CraftDataTagRegistry;
import org.bukkit.NamespacedKey;

public class DataTags {
    // Maybe this looks less terrible
    public static final CraftDataTagKey<Integer> HEAT_CAPACITY =
        CraftDataTagRegistry
            .INSTANCE
            .registerTagKey(
                new NamespacedKey(
                    MovecraftOverheated.getInstance(),
                    "heat_capacity"
                ), craft -> 0
            );
}
