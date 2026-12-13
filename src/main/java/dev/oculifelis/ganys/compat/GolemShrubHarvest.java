package dev.oculifelis.ganys.compat;

import dev.oculifelis.ganys.block.WitherShrubBlock;
import dev.oculifelis.ganys.config.GanysConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

/**
 * Thaumaturge harvest golems treat a ripe wither shrub like any grown crop and try to break it. This turns that break
 * into a pick: the skulls on its sides drop and the shrub stays to grow more. Registered only when Thaumaturge is
 * loaded; it uses NeoForge classes alone, so Thaumaturge is never a compile or run dependency.
 */
public final class GolemShrubHarvest {
    /** The name Thaumaturge gives the fake player its golems break blocks with. */
    public static final String GOLEM_PLAYER = "ThaumaturgeGolem";

    private GolemShrubHarvest() {
    }

    public static boolean isGolem(Player player) {
        return player instanceof FakePlayer && player.getName().getString().contains(GOLEM_PLAYER);
    }

    public static void onBreak(BreakBlockEvent event) {
        if (!(event.getState().getBlock() instanceof WitherShrubBlock)) return;
        if (!GanysConfig.enabled("thaumaturge")) return;
        if (!(event.getLevel() instanceof Level level) || level.isClientSide()) return;
        if (!isGolem(event.getPlayer())) return;
        event.setCanceled(true);
        WitherShrubBlock.pickSkulls(level, event.getPos(), event.getPlayer());
    }
}
