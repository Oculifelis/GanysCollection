package dev.oculifelis.ganys.compat;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.config.GanysConfig;
import java.nio.file.Path;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;

/**
 * Data for mods whose own loaders take no load conditions (Tinkers' Construct materials and smeltery recipes, Silent Gear
 * materials, Mariculture tweaks, Complicated Bees species) sits in built-in data packs under {@code resources/packs/}.
 * Each pack is added only while its compat switch is on and its mod is installed.
 */
public final class CompatPacks {
    /** Config switch to pack folder and the mod the pack needs loaded. */
    private static final Map<String, String[]> PACKS = Map.of(
            "tinkers_construct", new String[] {"packs/compat_tconstruct", "tconstruct"},
            "silent_gear", new String[] {"packs/compat_silent_gear", null},
            "mariculture", new String[] {"packs/compat_mariculture", null},
            "complicated_bees", new String[] {"packs/compat_complicated_bees", "complicated_bees"});

    private CompatPacks() {
    }

    public static void add(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) return;
        PACKS.forEach((feature, pack) -> {
            if (!GanysConfig.enabled(feature)) return;
            if (pack[1] != null && !ModList.get().isLoaded(pack[1])) return;
            Path root = ModList.get().getModFileById(GanysCollection.MOD_ID).getFile().findResource(pack[0]);
            String id = GanysCollection.id(pack[0]).toString();
            event.addRepositorySource(consumer -> {
                Pack built = Pack.readMetaAndCreate(id, Component.literal("Gany's Collection " + feature.replace('_', ' ')), true,
                        name -> new PathPackResources(name, root, true), PackType.SERVER_DATA, Pack.Position.TOP, PackSource.BUILT_IN);
                if (built != null) consumer.accept(built);
            });
        });
    }
}
