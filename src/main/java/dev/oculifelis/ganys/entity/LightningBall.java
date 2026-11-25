package dev.oculifelis.ganys.entity;

import dev.oculifelis.ganys.GanysSurface;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A ball of lightning that flies straight and calls a bolt down wherever it hits. */
public class LightningBall extends ThrowableProjectile {
    public LightningBall(EntityType<? extends LightningBall> type, Level level) {
        super(type, level);
    }

    public LightningBall(Level level, LivingEntity owner) {
        this(GanysSurface.LIGHTNING_BALL.get(), level);
        setOwner(owner);
        setPos(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
    }

    public LightningBall(Level level, double x, double y, double z) {
        this(GanysSurface.LIGHTNING_BALL.get(), level);
        setPos(x, y, z);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && (tickCount > 200 || !level().isLoaded(blockPosition()))) discard();
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel server) {
            strike(server, hit.getLocation());
            discard();
        }
    }

    /** Calls a lightning bolt down at a spot. */
    public static void strike(ServerLevel level, Vec3 at) {
        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (bolt == null) return;
        bolt.snapTo(at.x, at.y, at.z);
        level.addFreshEntity(bolt);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
    }
}
