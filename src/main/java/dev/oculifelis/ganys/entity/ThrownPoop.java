package dev.oculifelis.ganys.entity;

import dev.oculifelis.ganys.GanysSurface;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Thrown poop or bat poop: harmless, it splats into item bits and a green puff where it lands. */
public class ThrownPoop extends ThrowableItemProjectile {
    private static final ParticleOptions PUFF = ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 45 / 255F, 104 / 255F, 20 / 255F);

    public ThrownPoop(EntityType<? extends ThrownPoop> type, Level level) {
        super(type, level);
    }

    public ThrownPoop(Level level, LivingEntity mob, ItemStack stack) {
        super(GanysSurface.THROWN_POOP.get(), mob, level, stack);
    }

    public ThrownPoop(Level level, double x, double y, double z, ItemStack stack) {
        super(GanysSurface.THROWN_POOP.get(), x, y, z, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return GanysSurface.POOP.get();
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id != 3) return;
        ItemStack item = getItem().isEmpty() ? new ItemStack(getDefaultItem()) : getItem();
        ParticleOptions bits = new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(item));
        for (int i = 0; i < 8; i++) {
            level().addParticle(bits, getX(), getY(), getZ(), (random.nextFloat() - 0.5) * 0.4, (random.nextFloat() - 0.5) * 0.4,
                    (random.nextFloat() - 0.5) * 0.4);
            level().addParticle(PUFF, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        Entity entity = hit.getEntity();
        entity.hurt(damageSources().thrown(this, getOwner()), 0.0F);
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide()) {
            level().broadcastEntityEvent(this, (byte) 3);
            discard();
        }
    }
}
