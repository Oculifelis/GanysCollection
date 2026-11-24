package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.block.AnchoredEnderChestBlockEntity;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.state.properties.ChestType;

/** The vanilla chest model with the ender chest texture. */
public class AnchoredEnderChestRenderer extends ChestRenderer<AnchoredEnderChestBlockEntity> {
    public AnchoredEnderChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Material getMaterial(AnchoredEnderChestBlockEntity chest, ChestType type) {
        return Sheets.ENDER_CHEST_LOCATION;
    }
}
