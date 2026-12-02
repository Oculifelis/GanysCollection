package dev.oculifelis.ganys;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Global loot modifiers: extra drop tables, and block drops sent to a tagged inventory. */
public final class GanysLoot {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, GanysCollection.MOD_ID);

    static {
        SERIALIZERS.register("add_table", () -> AddTable.CODEC.get());
        SERIALIZERS.register("tagged_inventory", () -> TaggedInventory.CODEC.get());
    }

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }

    /** Rolls another loot table into the drops, as neoforge:add_table does. */
    public static final class AddTable extends LootModifier {
        static final Supplier<Codec<AddTable>> CODEC = Suppliers.memoize(() -> RecordCodecBuilder.create(i -> codecStart(i)
                .and(ResourceLocation.CODEC.fieldOf("table").forGetter(m -> m.table))
                .and(Codec.STRING.optionalFieldOf("feature", "").forGetter(m -> m.feature)).apply(i, AddTable::new)));

        private final ResourceLocation table;
        /** The config switch this drop belongs to; empty when always on. */
        private final String feature;

        AddTable(LootItemCondition[] conditions, ResourceLocation table, String feature) {
            super(conditions);
            this.table = table;
            this.feature = feature;
        }

        @Override
        @SuppressWarnings("deprecation")
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
            if (!feature.isEmpty() && !dev.oculifelis.ganys.config.GanysConfig.enabled(feature)) return loot;
            LootTable extra = context.getResolver().getLootTable(table);
            extra.getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), loot::add));
            return loot;
        }

        @Override
        public Codec<? extends IGlobalLootModifier> codec() {
            return CODEC.get();
        }
    }

    /** A block broken with a tagged endium tool sends its drops to the tagged inventory; what doesn't fit still drops. */
    public static final class TaggedInventory extends LootModifier {
        static final Supplier<Codec<TaggedInventory>> CODEC = Suppliers.memoize(() -> RecordCodecBuilder.create(i -> codecStart(i)
                .apply(i, TaggedInventory::new)));

        TaggedInventory(LootItemCondition[] conditions) {
            super(conditions);
        }

        @Override
        protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
            if (!context.hasParam(LootContextParams.BLOCK_STATE) || !context.hasParam(LootContextParams.TOOL)) return loot;
            IItemHandler handler = GanysEvents.taggedHandler(context.getParam(LootContextParams.TOOL), context.getLevel());
            if (handler == null) return loot;
            ObjectArrayList<ItemStack> left = new ObjectArrayList<>();
            for (ItemStack stack : loot) {
                ItemStack rest = ItemHandlerHelper.insertItem(handler, stack, false);
                if (!rest.isEmpty()) left.add(rest);
            }
            return left;
        }

        @Override
        public Codec<? extends IGlobalLootModifier> codec() {
            return CODEC.get();
        }
    }

    private GanysLoot() {
    }
}
