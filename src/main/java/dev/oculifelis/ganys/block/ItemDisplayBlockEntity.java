package dev.oculifelis.ganys.block;

import dev.oculifelis.ganys.GanysSurface;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.oculifelis.ganys.util.ValueInput;
import dev.oculifelis.ganys.util.ValueOutput;

/** Holds the one item an item display shows; it drops when the display is broken. */
public class ItemDisplayBlockEntity extends BlockEntity {
    private ItemStack item = ItemStack.EMPTY;

    public ItemDisplayBlockEntity(BlockPos pos, BlockState state) {
        super(GanysSurface.ITEM_DISPLAY_ENTITY.get(), pos, state);
    }

    public ItemStack getItem() {
        return item;
    }

    public void setItem(ItemStack stack) {
        item = stack;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void load(CompoundTag nbtTag) {
        super.load(nbtTag);
        ValueInput input = new ValueInput(nbtTag);
        item = input.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    public void saveAdditional(CompoundTag nbtTag) {
        super.saveAdditional(nbtTag);
        ValueOutput output = new ValueOutput(nbtTag);
        if (!item.isEmpty()) output.store("Item", ItemStack.CODEC, item);
    }

    public void dropContents(BlockPos pos) {
        if (level != null && !item.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), item);
        item = ItemStack.EMPTY;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
