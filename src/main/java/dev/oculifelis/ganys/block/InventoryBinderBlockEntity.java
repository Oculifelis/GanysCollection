package dev.oculifelis.ganys.block;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import dev.oculifelis.ganys.GanysEnd;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.oculifelis.ganys.util.ValueInput;
import dev.oculifelis.ganys.util.ValueOutput;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.PlayerMainInvWrapper;
import org.jetbrains.annotations.Nullable;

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

    public @Nullable IItemHandler inventory() {
        ServerPlayer player = player();
        return player != null ? new PlayerMainInvWrapper(player.getInventory()) : null;
    }

    @Override
    protected void loadAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.loadAdditional(nbtTag, nbtRegistries);
        ValueInput input = new ValueInput(nbtTag, nbtRegistries);
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
    }

    @Override
    protected void saveAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.saveAdditional(nbtTag, nbtRegistries);
        ValueOutput output = new ValueOutput(nbtTag, nbtRegistries);
        output.storeNullable("owner", UUIDUtil.CODEC, owner);
    }
}
