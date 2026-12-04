package dev.oculifelis.ganys.block;

import dev.oculifelis.ganys.GanysMachines;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Turns the overworld clock 50 ticks per tick: forward to dusk (12500) after a night gem, back to dawn (0) after a day gem.
 * Times are within the current day, so the day count never jumps.
 */
public class TimeManipulatorBlockEntity extends BlockEntity {
    public static final long DAY = 24000L;
    public static final int STEP = 50;
    public static final long DUSK = 12500L;
    private boolean advance;
    private boolean revert;

    public TimeManipulatorBlockEntity(BlockPos pos, BlockState state) {
        super(GanysMachines.TIME_MANIPULATOR_ENTITY.get(), pos, state);
    }

    public static boolean isGem(ItemStack stack) {
        return stack.is(GanysMachines.INFUSED_GEM_NIGHT.get()) || stack.is(GanysMachines.INFUSED_GEM_DAY.get());
    }

    /** Starts winding for this gem. Returns false when the stack is not a gem. */
    public boolean infuse(ItemStack stack) {
        if (stack.is(GanysMachines.INFUSED_GEM_NIGHT.get())) {
            advance = true;
            revert = false;
        } else if (stack.is(GanysMachines.INFUSED_GEM_DAY.get())) {
            revert = true;
            advance = false;
        } else {
            return false;
        }
        changed();
        return true;
    }

    public boolean active() {
        return advance || revert;
    }

    public boolean advancing() {
        return advance;
    }

    public boolean reverting() {
        return revert;
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public static Optional<Holder.Reference<WorldClock>> overworldClock(Level level) {
        return level.registryAccess().get(WorldClocks.OVERWORLD);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TimeManipulatorBlockEntity be) {
        if (!be.active() || level.dimension() != Level.OVERWORLD || !(level instanceof ServerLevel server)) return;
        Optional<Holder.Reference<WorldClock>> clock = overworldClock(level);
        if (clock.isEmpty()) return;
        long total = server.clockManager().getInstance(clock.get()).totalTicks();
        long dayStart = total - Math.floorMod(total, DAY);
        long time = total - dayStart;
        if (be.revert) {
            if (time >= STEP) {
                server.clockManager().setTotalTicks(clock.get(), total - STEP);
            } else {
                server.clockManager().setTotalTicks(clock.get(), dayStart);
                be.revert = false;
                be.changed();
            }
        } else {
            if (time <= DUSK - STEP) {
                server.clockManager().setTotalTicks(clock.get(), total + STEP);
            } else {
                server.clockManager().setTotalTicks(clock.get(), dayStart + DUSK);
                be.advance = false;
                be.changed();
            }
        }
    }

    /** Hour hand angle in degrees, clockwise from the top: a 24-hour dial with midnight at the top and noon at the bottom. */
    public static float hourAngle(long dayTime) {
        return (float) (hours(dayTime) / 24.0 * 360.0);
    }

    /** Minute hand angle in degrees, clockwise from the top: one turn per hour. */
    public static float minuteAngle(long dayTime) {
        double h = hours(dayTime);
        return (float) ((h - Math.floor(h)) * 360.0);
    }

    /** Clock hours since midnight; tick 0 is 6:00. */
    public static double hours(long dayTime) {
        return (Math.floorMod(dayTime, DAY) / 1000.0 + 6.0) % 24.0;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putBoolean("advance_time", advance);
        output.putBoolean("revert_time", revert);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        advance = input.getBooleanOr("advance_time", false);
        revert = input.getBooleanOr("revert_time", false);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
