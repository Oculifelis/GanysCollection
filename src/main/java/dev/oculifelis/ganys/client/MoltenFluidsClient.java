package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.GanysFluids;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

/** Molten endium and molten blaze draw their own coloured still and flow textures, untinted, and a coloured fog inside. */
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

    /** Inside the fluid the camera sees a near, coloured fog, like lava. Textures come from the fluid models. */
    private static void extensions(RegisterClientExtensionsEvent event) {
        for (GanysFluids.Molten molten : GanysFluids.ALL) {
            int rgb = molten == GanysFluids.MOLTEN_ENDIUM ? 0x1E9AA6 : 0xE0761A;
            float r = (rgb >> 16 & 0xFF) / 255F, g = (rgb >> 8 & 0xFF) / 255F, b = (rgb & 0xFF) / 255F;
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override
                public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance,
                        float darkenWorldAmount, Vector4f color) {
                    if (camera.entity().isSpectator()) return;
                    color.set(r, g, b, color.w);
                }

                @Override
                public void modifyFogRender(Camera camera, @Nullable FogEnvironment environment, float renderDistance,
                        float partialTick, FogData data) {
                    if (camera.entity().isSpectator()) return;
                    data.environmentalStart = Math.min(data.environmentalStart, 0.25F);
                    data.environmentalEnd = Math.min(data.environmentalEnd, 1.0F);
                    data.skyEnd = Math.min(data.skyEnd, 1.0F);
                    data.cloudEnd = Math.min(data.cloudEnd, 1.0F);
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
