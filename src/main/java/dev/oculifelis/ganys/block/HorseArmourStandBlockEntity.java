package dev.oculifelis.ganys.block;

import dev.oculifelis.ganys.GanysSurface;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds the one horse armour a stand shows; the armour drops when the stand is broken. */
public class HorseArmourStandBlockEntity extends BlockEntity {
    private ItemStack armour = ItemStack.EMPTY;

    public HorseArmourStandBlockEntity(BlockPos pos, BlockState state) {
        super(GanysSurface.HORSE_ARMOUR_STAND_ENTITY.get(), pos, state);
    }

    /** The horse reaches past its block, so it stays drawn when the block's edge is off screen. */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(worldPosition).inflate(1.5);
    }

    public ItemStack getArmour() {
        return armour;
    }

    public void setArmour(ItemStack stack) {
        armour = stack;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        armour = tag.contains("Armour") ? ItemStack.of(tag.getCompound("Armour")) : ItemStack.EMPTY;
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!armour.isEmpty()) tag.put("Armour", armour.save(new CompoundTag()));
    }

    /** Called by the block when it is removed: spills the armour. */
    public void dropArmour(BlockPos pos) {
        if (level != null && !armour.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), armour);
        armour = ItemStack.EMPTY;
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
