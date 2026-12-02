package dev.oculifelis.ganys.block;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Finds an online player by UUID for blocks that work for their owner (market, inventory binder). GameTests register a
 * fake player here, because a mock player cannot join the server with some mods installed.
 */
public final class OnlinePlayers {
    private static final Map<UUID, ServerPlayer> STAND_INS = new ConcurrentHashMap<>();

    public static @Nullable ServerPlayer get(@Nullable MinecraftServer server, @Nullable UUID id) {
        if (server == null || id == null) return null;
        ServerPlayer player = server.getPlayerList().getPlayer(id);
        return player != null ? player : STAND_INS.get(id);
    }

    /** Test use only: lets {@code player} count as online until {@link #forget} is called. */
    public static void standIn(ServerPlayer player) {
        STAND_INS.put(player.getUUID(), player);
    }

    public static void forget(ServerPlayer player) {
        STAND_INS.remove(player.getUUID());
    }

    private OnlinePlayers() {
    }
}
