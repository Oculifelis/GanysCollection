package dev.oculifelis.ganys.block;

import net.minecraft.core.HolderLookup;
import dev.oculifelis.ganys.GanysEnd;
import dev.oculifelis.ganys.GanysTags;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import dev.oculifelis.ganys.util.ValueInput;
import dev.oculifelis.ganys.util.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

/**
 * The shifter's link and redstone state. Every tick, when the receiver is in this dimension and loaded, it moves the block
 * (with its contents) or the entities on top of one end to the top of the other. Unbreakable blocks and blocks or entities in
 * the shifter blacklist tags never move.
 */
public class ShifterBlockEntity extends BlockEntity {
    private @Nullable GlobalPos receiver;
    private boolean powered;

    public ShifterBlockEntity(BlockPos pos, BlockState state) {
        super(GanysEnd.SHIFTER_ENTITY.get(), pos, state);
    }

    public @Nullable GlobalPos receiver() {
        return receiver;
    }

    public void setReceiver(@Nullable GlobalPos receiver) {
        this.receiver = receiver;
        setChanged();
    }

    public boolean powered() {
        return powered;
    }

    public void setPowered(boolean powered) {
        if (this.powered == powered) return;
        this.powered = powered;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ShifterBlockEntity be) {
        GlobalPos receiver = be.receiver;
        if (receiver == null || receiver.dimension() != level.dimension()) return;
        BlockPos here = pos.above();
        BlockPos there = receiver.pos().above();
        BlockPos from = be.powered ? here : there;
        BlockPos to = be.powered ? there : here;
        if (!level.isLoaded(from) || !level.isLoaded(to)) return;
        if (state.getBlock() instanceof ShifterBlock shifter && shifter.entities()) moveEntities(level, from, to);
        else moveBlock(level, from, to);
    }

    /** Moves the block at {@code from} to {@code to} when the target is empty, keeping its block entity data. */
    public static boolean moveBlock(Level level, BlockPos from, BlockPos to) {
        BlockState moving = level.getBlockState(from);
        if (moving.isAir() || !level.getBlockState(to).isAir()) return false;
        if (moving.getDestroySpeed(level, from) <= 0.0F || moving.is(Tags.Blocks.RELOCATION_NOT_SUPPORTED) || moving.is(GanysTags.SHIFTER_BLACKLIST))
            return false;
        BlockEntity old = level.getBlockEntity(from);
        CompoundTag data = old == null ? null : old.saveWithFullMetadata(level.registryAccess());
        if (old != null) level.removeBlockEntity(from);
        level.setBlock(from, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        level.setBlock(to, moving, Block.UPDATE_ALL);
        if (data != null) {
            BlockEntity moved = BlockEntity.loadStatic(to, moving, data, level.registryAccess());
            if (moved != null) level.setBlockEntity(moved);
        }
        return true;
    }

    /** Moves the mobs, players and items in the block space at {@code from} to {@code to}. */
    public static boolean moveEntities(Level level, BlockPos from, BlockPos to) {
        List<Entity> found = level.getEntities((Entity) null, new AABB(from));
        if (found.isEmpty()) return false;
        for (Entity entity : found) {
            if (entity.getType().builtInRegistryHolder().is(Tags.EntityTypes.TELEPORTING_NOT_SUPPORTED) || entity.getType().builtInRegistryHolder().is(GanysTags.SHIFTER_ENTITY_BLACKLIST)) return false;
        }
        boolean moved = false;
        for (Entity entity : found) {
            if (!entity.isAlive()) continue;
            if (entity.isPassenger()) entity.stopRiding();
            entity.teleportTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5);
            entity.resetFallDistance();
            moved = true;
        }
        if (moved) {
            level.playSound(null, from, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.playSound(null, to, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return moved;
    }

    @Override
    protected void loadAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.loadAdditional(nbtTag, nbtRegistries);
        ValueInput input = new ValueInput(nbtTag, nbtRegistries);
        receiver = input.read("receiver", GlobalPos.CODEC).orElse(null);
        powered = input.getBooleanOr("powered", false);
    }

    @Override
    protected void saveAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.saveAdditional(nbtTag, nbtRegistries);
        ValueOutput output = new ValueOutput(nbtTag, nbtRegistries);
        output.storeNullable("receiver", GlobalPos.CODEC, receiver);
        output.putBoolean("powered", powered);
    }
}
