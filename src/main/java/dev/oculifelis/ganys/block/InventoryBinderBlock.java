package dev.oculifelis.ganys.block;

import com.mojang.serialization.MapCodec;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * The inventory binder. Hoppers and pipes touching it reach straight into the main inventory of the player who placed it,
 * while that player is online. It stands on any face like an end rod.
 */
public class InventoryBinderBlock extends BaseEntityBlock {
    public static final MapCodec<InventoryBinderBlock> CODEC = simpleCodec(InventoryBinderBlock::new);
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    /** Pedestal layers as {inset, from, to}, measured from the face it stands on. */
    private static final double[][] LAYERS = {{1, 0, 3}, {4, 3, 11}, {2, 11, 13}, {3, 13, 19}, {5, 19, 20}};
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        for (Direction facing : Direction.values()) {
            VoxelShape shape = Shapes.empty();
            for (double[] l : LAYERS) shape = Shapes.or(shape, box(facing, l[0], l[1], l[2]));
            SHAPES.put(facing, shape.optimize());
        }
    }

    private static VoxelShape box(Direction facing, double inset, double from, double to) {
        double a = inset, b = 16 - inset;
        double lo = facing.getAxisDirection() == Direction.AxisDirection.POSITIVE ? from : 16 - to;
        double hi = facing.getAxisDirection() == Direction.AxisDirection.POSITIVE ? to : 16 - from;
        return switch (facing.getAxis()) {
            case X -> Block.box(lo, a, a, hi, b, b);
            case Y -> Block.box(a, lo, a, b, hi, b);
            case Z -> Block.box(a, a, lo, b, b, hi);
        };
    }

    public InventoryBinderBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new InventoryBinderBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player player && level.getBlockEntity(pos) instanceof InventoryBinderBlockEntity binder)
            binder.setOwner(player.getUUID());
    }
}
