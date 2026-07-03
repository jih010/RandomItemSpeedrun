package com.lbypqp.randomitemspeedrun.util;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;
import org.bukkit.Material;

public final class ItemNameUtil {

    private ItemNameUtil() {
    }

    public static String toDisplayName(Material material) {
        return Arrays.stream(material.name().toLowerCase(Locale.ROOT).split("_"))
                .filter(part -> !part.isBlank())
                .map(ItemNameUtil::capitalize)
                .collect(Collectors.joining(" "));
    }

    private static String capitalize(String value) {
        return value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
    }
}
