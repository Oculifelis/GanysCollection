package dev.oculifelis.ganys.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.oculifelis.ganys.GanysCollection;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import org.joml.Vector3f;

/** Molten endium and molten blaze draw their own coloured still and flow textures, untinted, and a coloured fog inside. */
public final class MoltenFluidsClient {
    private MoltenFluidsClient() {
    }

    /** Own still and flow textures; inside the fluid the camera sees a near, coloured fog, like lava. */
    public static IClientFluidTypeExtensions extensions(String name, int rgb) {
        ResourceLocation still = GanysCollection.id("block/" + name + "_still");
        ResourceLocation flow = GanysCollection.id("block/" + name + "_flow");
        float r = (rgb >> 16 & 0xFF) / 255F, g = (rgb >> 8 & 0xFF) / 255F, b = (rgb & 0xFF) / 255F;
        return new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return still;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return flow;
            }

            @Override
            public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance,
                    float darkenWorldAmount, Vector3f fluidFogColor) {
                if (camera.getEntity().isSpectator()) return fluidFogColor;
                return new Vector3f(r, g, b);
            }

            @Override
            public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance,
                    float partialTick, float nearDistance, float farDistance, FogShape shape) {
                if (camera.getEntity().isSpectator()) return;
                RenderSystem.setShaderFogStart(0.25F);
                RenderSystem.setShaderFogEnd(1.0F);
            }
        };
    }
}
