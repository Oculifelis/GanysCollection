package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.GanysFluids;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;

/** Molten endium and molten blaze draw their own coloured still and flow textures, untinted. */
public final class MoltenFluidsClient {
    private MoltenFluidsClient() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(MoltenFluidsClient::extensions);
        modBus.addListener(MoltenFluidsClient::models);
    }

    private static Identifier still(GanysFluids.Molten molten) {
        return GanysCollection.id("block/" + molten.name + "_still");
    }

    private static Identifier flow(GanysFluids.Molten molten) {
        return GanysCollection.id("block/" + molten.name + "_flow");
    }

    private static void extensions(RegisterClientExtensionsEvent event) {
        for (GanysFluids.Molten molten : GanysFluids.ALL) {
            Identifier still = still(molten);
            Identifier flow = flow(molten);
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override
                public Identifier getStillTexture() {
                    return still;
                }

                @Override
                public Identifier getFlowingTexture() {
                    return flow;
                }

                @Override
                public int getTintColor() {
                    return 0xFFFFFFFF;
                }
            }, molten.type.get());
        }
    }

    private static void models(RegisterFluidModelsEvent event) {
        for (GanysFluids.Molten molten : GanysFluids.ALL)
            event.register(new FluidModel.Unbaked(new Material(still(molten)), new Material(flow(molten)), null,
                    FluidTintSources.constant(0xFFFFFFFF)), molten.source, molten.flowing);
    }
}
