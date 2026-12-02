package dev.oculifelis.ganys.block;

import com.mojang.serialization.MapCodec;
import dev.oculifelis.ganys.GanysComponents;
import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.SpawnerUpgrade;
import dev.oculifelis.ganys.config.GanysConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** The extended spawner block. Upgrades are applied by using them on it; sneaking with an empty hand lists them. */
public class ExtendedSpawnerBlock extends BaseEntityBlock {
    public static final MapCodec<ExtendedSpawnerBlock> CODEC = simpleCodec(ExtendedSpawnerBlock::new);

    public ExtendedSpawnerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends ExtendedSpawnerBlock> codec() {
        return CODEC;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ExtendedSpawnerBlockEntity be) be.dropContents(pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /** Coal upgrade on a vanilla spawner: it becomes an extended spawner for the same mob (a skeleton one in the Nether spawns wither skeletons). */
    public static boolean convert(Level level, BlockPos pos, @Nullable Player player, ItemStack stack) {
        if (!GanysConfig.enabled("extended_spawner") || SpawnerUpgrade.of(stack) != SpawnerUpgrade.Kind.TIER_0) return false;
        if (!(level.getBlockEntity(pos) instanceof SpawnerBlockEntity old)) return false;
        if (level.isClientSide()) return true;
        Entity shown = old.getSpawner().getOrCreateDisplayEntity(level, pos);
        EntityType<?> type = shown == null ? null : shown.getType();
        if (type == EntityType.SKELETON && level.dimension() == Level.NETHER) type = EntityType.WITHER_SKELETON;
        level.setBlockAndUpdate(pos, GanysMachines.EXTENDED_SPAWNER.get().defaultBlockState());
        if (level.getBlockEntity(pos) instanceof ExtendedSpawnerBlockEntity be) {
            if (type != null) be.setMob(BuiltInRegistries.ENTITY_TYPE.getKey(type));
            be.upgrades().add(stack.copyWithCount(1));
            be.setChanged();
        }
        if (player == null || !player.isCreative()) stack.shrink(1);
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ExtendedSpawnerBlockEntity be)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        SpawnerUpgrade.Kind kind = SpawnerUpgrade.of(stack);
        if (kind != null) {
            if (player.isShiftKeyDown()) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            if (level.isClientSide()) return ItemInteractionResult.SUCCESS;
            if (!be.apply(kind, stack)) return ItemInteractionResult.FAIL;
            if (!player.isCreative()) stack.shrink(1);
            return ItemInteractionResult.CONSUME;
        }
        if (ExtendedSpawnerBlockEntity.typeOf(stack) != null && be.tier() >= SpawnerUpgrade.Kind.TIER_7.tier) {
            if (level.isClientSide()) return ItemInteractionResult.SUCCESS;
            if (!be.addEgg(stack)) return ItemInteractionResult.FAIL;
            if (!player.isCreative()) stack.shrink(1);
            return ItemInteractionResult.CONSUME;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ExtendedSpawnerBlockEntity be) {
            be.describe().forEach(player::sendSystemMessage);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide() || !(level.getBlockEntity(pos) instanceof ExtendedSpawnerBlockEntity be)) return;
        ResourceLocation mob = stack.get(GanysComponents.SPAWNER_MOB.get());
        if (mob != null) be.setMob(mob);
        if (be.upgrades().isEmpty()) {
            be.upgrades().add(new ItemStack(GanysMachines.SPAWNER_UPGRADES.get(SpawnerUpgrade.Kind.TIER_0).get()));
            be.setChanged();
        }
    }

    @Override
    public int getExpDrop(BlockState state, LevelAccessor level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity breaker, ItemStack tool) {
        if (blockEntity instanceof ExtendedSpawnerBlockEntity be && be.has(SpawnerUpgrade.Kind.SILKY)) return 0;
        return 15 + level.getRandom().nextInt(15) + level.getRandom().nextInt(15);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExtendedSpawnerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, GanysMachines.EXTENDED_SPAWNER_ENTITY.get(), ExtendedSpawnerBlockEntity::serverTick);
    }
}
