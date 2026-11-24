package dev.oculifelis.ganys.client;

import dev.oculifelis.ganys.GanysCollection;
import dev.oculifelis.ganys.block.SoulChestBlockEntity;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.level.block.state.properties.ChestType;

/** The vanilla chest model with the soul chest texture (textures/entity/chest/soul_chest.png). */
public class SoulChestRenderer extends ChestRenderer<SoulChestBlockEntity> {
    public static final Material MATERIAL = new Material(Sheets.CHEST_SHEET, GanysCollection.id("entity/chest/soul_chest"));

    public SoulChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected Material getMaterial(SoulChestBlockEntity chest, ChestType type) {
        return MATERIAL;
    }
}
