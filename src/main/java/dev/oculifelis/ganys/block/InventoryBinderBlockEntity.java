package dev.oculifelis.ganys.block;

import dev.oculifelis.ganys.GanysEnd;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;
import org.jspecify.annotations.Nullable;

/** Remembers who placed the binder and hands out that player's main inventory (36 slots) while they are online. */
public class InventoryBinderBlockEntity extends BlockEntity {
    private @Nullable UUID owner;

    public InventoryBinderBlockEntity(BlockPos pos, BlockState state) {
        super(GanysEnd.INVENTORY_BINDER_ENTITY.get(), pos, state);
    }

    public @Nullable UUID getOwner() {
        return owner;
    }

    public void setOwner(UUID owner) {
        this.owner = owner;
        setChanged();
    }

    /** The owner while they are online, else null. Server side only. */
    public @Nullable ServerPlayer player() {
        return OnlinePlayers.get(level != null ? level.getServer() : null, owner);
    }

    public @Nullable ResourceHandler<ItemResource> inventory() {
        ServerPlayer player = player();
        return player != null ? PlayerInventoryWrapper.of(player).getMainSlots() : null;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
    }
}
