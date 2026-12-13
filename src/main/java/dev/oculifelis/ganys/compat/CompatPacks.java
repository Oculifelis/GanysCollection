package dev.oculifelis.ganys.compat;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.config.GanysConfig;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * Data for mods whose own loaders take no load conditions (Silent Gear materials, Mariculture tweaks) sits in built-in
 * data packs under {@code resources/packs/}. Each pack is added only while its compat switch is on.
 */
public final class CompatPacks {
    /** Config switch to pack folder. */
    private static final Map<String, String> PACKS = Map.of(
            "silent_gear", "packs/compat_silent_gear",
            "mariculture", "packs/compat_mariculture");

    private CompatPacks() {
    }

    public static void add(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) return;
        PACKS.forEach((feature, path) -> {
            if (!GanysConfig.enabled(feature)) return;
            event.addPackFinders(GanysCollection.id(path), PackType.SERVER_DATA,
                    Component.literal("Gany's Collection " + feature.replace('_', ' ')), PackSource.BUILT_IN, true,
                    Pack.Position.TOP);
        });
    }
}
