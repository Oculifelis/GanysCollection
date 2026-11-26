package dev.oculifelis.ganys.entity;

import dev.oculifelis.ganys.GanysSurface;
import dev.oculifelis.ganys.SoulTnt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import javax.annotation.Nullable;

/**
 * Primed soul TNT: vanilla TNT motion, a fiery blast, and long Slowness on every living thing nearby that stacks with
 * Slowness of the same level already on it. Numbers come from the {@link SoulTnt} data map of the block it shows.
 */
public class SoulPrimedTnt extends PrimedTnt {
    private static final EntityDataAccessor<BlockState> BLOCK_STATE = SynchedEntityData.defineId(SoulPrimedTnt.class,
            EntityDataSerializers.BLOCK_STATE);
    private @Nullable LivingEntity igniter;

    public SoulPrimedTnt(EntityType<? extends SoulPrimedTnt> type, Level level) {
        super(type, level);
        setBlockState(GanysSurface.SOUL_TNT.get().defaultBlockState());
    }

    public static SoulPrimedTnt create(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity igniter) {
        SoulPrimedTnt tnt = new SoulPrimedTnt(GanysSurface.SOUL_TNT_ENTITY.get(), level);
        double x = pos.getX() + 0.5, y = pos.getY(), z = pos.getZ() + 0.5;
        tnt.setPos(x, y, z);
        double a = level.getRandom().nextDouble() * Math.PI * 2;
        tnt.setDeltaMovement(-Math.sin(a) * 0.02, 0.2, -Math.cos(a) * 0.02);
        tnt.xo = x;
        tnt.yo = y;
        tnt.zo = z;
        tnt.setBlockState(state);
        tnt.igniter = igniter;
        return tnt;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BLOCK_STATE, GanysSurface.SOUL_TNT.get().defaultBlockState());
    }

    public BlockState getBlockState() {
        return entityData.get(BLOCK_STATE);
    }

    public void setBlockState(BlockState state) {
        entityData.set(BLOCK_STATE, state);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("block_state", NbtUtils.writeBlockState(getBlockState()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("block_state", 10)) {
            setBlockState(NbtUtils.readBlockState(level().holderLookup(Registries.BLOCK), tag.getCompound("block_state")));
        }
    }

    @Override
    public @Nullable LivingEntity getOwner() {
        return igniter != null ? igniter : super.getOwner();
    }

    @Override
    protected void explode() {
        if (!(level() instanceof ServerLevel level)) return;
        SoulTnt t = SoulTnt.of(getBlockState().getBlock());
        level.explode(this, null, null, getX(), getY(0.0625), getZ(), t.power(), t.fire(),
                Level.ExplosionInteraction.TNT);
        double r = t.power() * t.slowRange();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(r))) {
            int duration = t.slowDuration();
            MobEffectInstance old = e.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
            if (old != null && old.getAmplifier() == t.slowAmplifier()) duration += old.getDuration();
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, t.slowAmplifier()), this);
        }
    }
}
