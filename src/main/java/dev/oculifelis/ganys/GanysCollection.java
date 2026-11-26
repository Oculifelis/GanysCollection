package dev.oculifelis.ganys;

import dev.oculifelis.ganys.client.GanysClient;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.DispenserBlock;
import dev.oculifelis.ganys.item.BottomlessBucketItem;
import dev.oculifelis.ganys.item.InfiniteBucketItem;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;

@Mod(GanysCollection.MOD_ID)
public class GanysCollection {
    public static final String MOD_ID = "ganyscollection";

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public GanysCollection() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        GanysBlocks.BLOCKS.register(modBus);
        GanysMaterials.ENCHANTMENTS.register(modBus);
        GanysItems.ITEMS.register(modBus);
        GanysSurface.BLOCKS.register(modBus);
        GanysSurface.ITEMS.register(modBus);
        GanysSurface.BLOCK_ENTITIES.register(modBus);
        GanysSurface.ENTITIES.register(modBus);
        GanysItems.TABS.register(modBus);
        GanysLoot.register(modBus);
        GanysEvents.register(modBus);
        MinecraftForge.EVENT_BUS.addListener(GanysCollection::till);
        modBus.addListener(GanysCollection::setup);
        if (FMLEnvironment.dist == Dist.CLIENT) GanysClient.init(modBus);
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DispenserBlock.registerBehavior(GanysItems.BOTTOMLESS_BUCKET.get(), BottomlessBucketItem.DISPENSE);
            DispenserBlock.registerBehavior(GanysItems.INFINITE_BUCKET.get(), InfiniteBucketItem.DISPENSE);
            DispenserBlock.registerBehavior(net.minecraft.world.item.Items.GHAST_TEAR, dev.oculifelis.ganys.block.WeepingPodBlock.DISPENSE);
            DispenserBlock.registerBehavior(GanysSurface.POOP.get(), dev.oculifelis.ganys.item.PoopItem.DISPENSE);
            DispenserBlock.registerBehavior(GanysSurface.BAT_POOP.get(), dev.oculifelis.ganys.item.PoopItem.DISPENSE);
            DispenserBlock.registerBehavior(GanysSurface.SCEPTRE_OF_FIRE_CHARGING.get(), dev.oculifelis.ganys.item.SceptreItem.DISPENSE);
            DispenserBlock.registerBehavior(GanysSurface.SCEPTRE_OF_LIGHTNING.get(), dev.oculifelis.ganys.item.SceptreItem.DISPENSE);
            DispenserBlock.registerBehavior(GanysSurface.SCEPTRE_OF_WITHERING.get(), dev.oculifelis.ganys.item.SceptreItem.DISPENSE);
        });
    }

    /** A hoe turns netherrack with air above it into tilled netherrack, unless another mod already claimed it. */
    private static void till(BlockEvent.BlockToolModificationEvent event) {
        if (event.getToolAction() != ToolActions.HOE_TILL || !event.getState().is(GanysTags.TILLABLE_NETHERRACK)) return;
        if (event.getFinalState() != event.getState()) return;
        UseOnContext context = event.getContext();
        if (context == null) return;
        if (context.getClickedFace() == Direction.DOWN) return;
        if (!context.getLevel().getBlockState(context.getClickedPos().above()).isAir()) return;
        event.setFinalState(GanysBlocks.TILLED_NETHERRACK.get().defaultBlockState());
    }
}
