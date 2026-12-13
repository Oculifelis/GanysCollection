package dev.oculifelis.ganys;

import dev.oculifelis.ganys.reg.DeferredBlock;
import dev.oculifelis.ganys.reg.DeferredHolder;
import dev.oculifelis.ganys.reg.DeferredItem;
import dev.oculifelis.ganys.reg.DeferredRegister;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Molten endium and molten blaze: real fluids with a source, a flowing form, a liquid block and a bucket. Smelteries
 * (Mariculture, Tinkers' Construct) melt the metals into them and cast them back; the recipes live in data under conditions.
 */
public final class GanysFluids {
    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, GanysCollection.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, GanysCollection.MOD_ID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(GanysCollection.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(GanysCollection.MOD_ID);

    public static final Molten MOLTEN_ENDIUM = new Molten("molten_endium", 1650, 12, MapColor.COLOR_CYAN, 0x1E9AA6);
    public static final Molten MOLTEN_BLAZE = new Molten("molten_blaze", 1300, 15, MapColor.COLOR_ORANGE, 0xE0761A);
    public static final List<Molten> ALL = List.of(MOLTEN_ENDIUM, MOLTEN_BLAZE);

    private GanysFluids() {
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        FLUIDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    /** One molten metal: its fluid type, both fluids, the liquid block and the bucket. */
    public static final class Molten {
        public final String name;
        public final DeferredHolder<FluidType, FluidType> type;
        public final DeferredHolder<Fluid, ForgeFlowingFluid.Source> source;
        public final DeferredHolder<Fluid, ForgeFlowingFluid.Flowing> flowing;
        public final DeferredBlock<MoltenBlock> block;
        public final DeferredItem<BucketItem> bucket;

        Molten(String name, int temperature, int light, MapColor color, int fogColor) {
            this.name = name;
            FluidType.Properties typeProperties = FluidType.Properties.create()
                    .density(3000).viscosity(6000).temperature(temperature).lightLevel(light)
                    .canConvertToSource(false).canSwim(false).canDrown(false).canHydrate(false).canExtinguish(false)
                    .supportsBoating(false)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA);
            type = TYPES.register(name, () -> new FluidType(typeProperties) {
                @Override
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(dev.oculifelis.ganys.client.MoltenFluidsClient.extensions(name, fogColor));
                }
            });
            source = FLUIDS.register(name, () -> new ForgeFlowingFluid.Source(properties()));
            flowing = FLUIDS.register("flowing_" + name, () -> new ForgeFlowingFluid.Flowing(properties()));
            block = BLOCKS.registerBlock(name, p -> new MoltenBlock(source, p), BlockBehaviour.Properties.of()
                    .mapColor(color).replaceable().noCollission().strength(100.0F).pushReaction(PushReaction.DESTROY)
                    .noLootTable().liquid().lightLevel(s -> light));
            bucket = ITEMS.registerItem(name + "_bucket", p -> new BucketItem(source, p.craftRemainder(Items.BUCKET).stacksTo(1)));
        }

        private ForgeFlowingFluid.Properties properties() {
            return new ForgeFlowingFluid.Properties(type, source, flowing).bucket(bucket).block(block)
                    .slopeFindDistance(2).levelDecreasePerBlock(2).tickRate(30).explosionResistance(100.0F);
        }
    }

    /** Burns whatever wades into it, like lava. */
    public static final class MoltenBlock extends LiquidBlock {
        public MoltenBlock(java.util.function.Supplier<? extends ForgeFlowingFluid> fluid, BlockBehaviour.Properties properties) {
            super(fluid, properties);
        }

        @Override
        public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
            if (level.isClientSide() || entity.fireImmune()) return;
            entity.setSecondsOnFire(15);
            entity.lavaHurt();
        }
    }
}
