package dev.oculifelis.ganys.reg;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;

/** A thin layer over Forge's deferred register that keeps the call shapes the rest of the mod was written against. */
public class DeferredRegister<R> {
    protected final net.minecraftforge.registries.DeferredRegister<R> inner;
    protected final ResourceKey<Registry<R>> registry;
    private final List<DeferredHolder<R, ? extends R>> entries = new ArrayList<>();

    protected DeferredRegister(ResourceKey<Registry<R>> registry, String modid) {
        this.registry = registry;
        this.inner = net.minecraftforge.registries.DeferredRegister.create(registry, modid);
    }

    public static <R> DeferredRegister<R> create(ResourceKey<Registry<R>> registry, String modid) {
        return new DeferredRegister<>(registry, modid);
    }

    public static Blocks createBlocks(String modid) {
        return new Blocks(modid);
    }

    public static Items createItems(String modid) {
        return new Items(modid);
    }

    public <T extends R> DeferredHolder<R, T> register(String name, Supplier<? extends T> sup) {
        DeferredHolder<R, T> holder = new DeferredHolder<>(registry, inner.register(name, sup));
        entries.add(holder);
        return holder;
    }

    protected <H extends DeferredHolder<R, ? extends R>> H add(H holder) {
        entries.add(holder);
        return holder;
    }

    public Collection<DeferredHolder<R, ? extends R>> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public void register(IEventBus bus) {
        inner.register(bus);
    }

    public static final class Blocks extends DeferredRegister<Block> {
        Blocks(String modid) {
            super(Registries.BLOCK, modid);
        }

        @Override
        public <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> sup) {
            return add(new DeferredBlock<B>(inner.register(name, sup)));
        }

        public <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> func, BlockBehaviour.Properties props) {
            RegistryObject<B> object = inner.register(name, () -> func.apply(props));
            return add(new DeferredBlock<>(object));
        }

        public DeferredBlock<Block> registerSimpleBlock(String name, BlockBehaviour.Properties props) {
            return registerBlock(name, Block::new, props);
        }

    }

    public static final class Items extends DeferredRegister<Item> {
        Items(String modid) {
            super(Registries.ITEM, modid);
        }

        @Override
        public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> sup) {
            return add(new DeferredItem<I>(inner.register(name, sup)));
        }

        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func, Item.Properties props) {
            RegistryObject<I> object = inner.register(name, () -> func.apply(props));
            return add(new DeferredItem<>(object));
        }

        public <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> func) {
            return registerItem(name, func, new Item.Properties());
        }

        public DeferredItem<Item> registerSimpleItem(String name, Item.Properties props) {
            return registerItem(name, Item::new, props);
        }

        public DeferredItem<Item> registerSimpleItem(String name) {
            return registerSimpleItem(name, new Item.Properties());
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block, Item.Properties props) {
            return registerItem(name, p -> new BlockItem(block.get(), p), props);
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredBlock<?> block, Item.Properties props) {
            return registerSimpleBlockItem(block.getId().getPath(), block, props);
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(DeferredBlock<?> block) {
            return registerSimpleBlockItem(block, new Item.Properties());
        }

    }
}
