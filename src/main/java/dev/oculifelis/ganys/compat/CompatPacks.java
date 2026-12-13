package dev.oculifelis.ganys.compat;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.config.GanysConfig;
import java.util.Map;
import net.neoforged.fml.ModList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * Data for mods whose own loaders take no load conditions (Tinkers' Construct materials and smeltery recipes, Silent Gear materials, Mariculture tweaks) sits in built-in
 * data packs under {@code resources/packs/}. Each pack is added only while its compat switch is on.
 */
public final class CompatPacks {
    /** Config switch to pack folder and the mod the pack needs loaded, if any. */
    private static final Map<String, String[]> PACKS = Map.of(
            "tinkers_construct", new String[] {"packs/compat_tconstruct", "tconstruct"},
            "silent_gear", new String[] {"packs/compat_silent_gear", null},
            "mariculture", new String[] {"packs/compat_mariculture", null});

    private CompatPacks() {
    }

    public static void add(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) return;
        PACKS.forEach((feature, pack) -> {
            if (!GanysConfig.enabled(feature)) return;
            if (pack[1] != null && !ModList.get().isLoaded(pack[1])) return;
            String path = pack[0];
            event.addPackFinders(GanysCollection.id(path), PackType.SERVER_DATA,
                    Component.literal("Gany's Collection " + feature.replace('_', ' ')), PackSource.BUILT_IN, true,
                    Pack.Position.TOP);
        });
    }
}
