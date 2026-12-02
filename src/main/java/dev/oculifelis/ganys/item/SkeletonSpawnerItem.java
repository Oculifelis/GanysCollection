package dev.oculifelis.ganys.item;

import dev.oculifelis.ganys.config.GanysConfig;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** Gany's Nether skeleton spawner: places a skeleton or wither skeleton like a spawn egg, and works in dispensers. */
public class SkeletonSpawnerItem extends Item {
    private final Supplier<EntityType<?>> type;

    public SkeletonSpawnerItem(Properties properties, Supplier<EntityType<?>> type) {
        super(properties);
        this.type = type;
    }

    public EntityType<?> type() {
        return type.get();
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!GanysConfig.enabled("skeleton_spawners")) return InteractionResult.PASS;
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        ItemStack stack = context.getItemInHand();
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        BlockState state = level.getBlockState(pos);
        BlockPos at = state.getCollisionShape(level, pos).isEmpty() ? pos : pos.relative(face);
        EntityType<?> t = type();
        if (t.getCategory() == MobCategory.MONSTER && level.getDifficulty() == Difficulty.PEACEFUL) return InteractionResult.FAIL;
        if (t.spawn(server, stack, context.getPlayer(), at, MobSpawnType.SPAWN_EGG, true,
                !Objects.equals(pos, at) && face == Direction.UP) != null) {
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) stack.shrink(1);
            level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, at);
        }
        return InteractionResult.SUCCESS;
    }

    public static final DispenseItemBehavior DISPENSE = new DefaultDispenseItemBehavior() {
        @Override
        protected ItemStack execute(BlockSource source, ItemStack stack) {
            if (!GanysConfig.enabled("skeleton_spawners") || !(stack.getItem() instanceof SkeletonSpawnerItem item)) {
                return super.execute(source, stack);
            }
            Direction face = source.getBlockState().getValue(DispenserBlock.FACING);
            ServerLevel level = source.getLevel();
            BlockPos at = source.getPos().relative(face);
            if (item.type().spawn(level, stack, null, at, MobSpawnType.DISPENSER, face != Direction.UP, false) != null) {
                stack.shrink(1);
                level.gameEvent(null, GameEvent.ENTITY_PLACE, at);
            }
            return stack;
        }
    };
}
