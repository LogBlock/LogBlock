package de.diddiz.LogBlock.util;

import org.bukkit.Material;
import org.bukkit.Tag;

/** Materials whose vertical segments share the existing dripstone logging rules. */
public final class SpeleothemUtils {
    private SpeleothemUtils() {
    }

    public static boolean isSpeleothem(Material material) {
        return Tag.SPELEOTHEMS.isTagged(material);
    }
}
