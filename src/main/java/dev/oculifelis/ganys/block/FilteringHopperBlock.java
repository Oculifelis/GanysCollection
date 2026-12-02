package dev.oculifelis.ganys.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oculifelis.ganys.GanysEnd;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * The filtering and speedy hoppers from Gany's End. They keep the vanilla hopper's shape, facing and redstone lock; the
 * kind sets how fast they move items and how many filter slots they have.
 */
public class FilteringHopperBlock extends HopperBlock {
    public static final MapCodec<FilteringHopperBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Kind.CODEC.fieldOf("kind").forGetter(FilteringHopperBlock::kind), propertiesCodec()).apply(i, FilteringHopperBlock::new));

    /** Cooldown in ticks between moves, filter slots, and whether the filter lets everything but its items through. */
    public enum Kind implements StringRepresentable {
        BASIC("basic", 8, 1, false),
        EXCLUSIVE("exclusive", 8, 1, true),
        ADVANCED("advanced", 2, 5, false),
        ADVANCED_EXCLUSIVE("advanced_exclusive", 2, 5, true),
        SPEEDY_BASIC("speedy_basic", 2, 1, false),
        SPEEDY_EXCLUSIVE("speedy_exclusive", 2, 1, true),
        SPEEDY("speedy", 1, 0, false),
        CREATIVE("creative", 1, 0, false);

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
        private final String name;
        public final int cooldown;
        public final int filters;
        public final boolean exclusive;

        Kind(String name, int cooldown, int filters, boolean exclusive) {
            this.name = name;
            this.cooldown = cooldown;
            this.filters = filters;
            this.exclusive = exclusive;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private final Kind kind;

    public FilteringHopperBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public MapCodec<HopperBlock> codec() {
        return (MapCodec) CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FilteringHopperBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, GanysEnd.FILTERING_HOPPER_ENTITY.get(), FilteringHopperBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FilteringHopperBlockEntity hopper) player.openMenu(hopper);
        return InteractionResult.SUCCESS;
    }

    /** Items dropped into the bowl are taken straight away when the filter allows them. */
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean intersects) {
        if (!level.isClientSide() && entity instanceof ItemEntity item && !item.getItem().isEmpty()
                && level.getBlockEntity(pos) instanceof FilteringHopperBlockEntity hopper)
            hopper.entityInside(item);
    }
}
