package dev.oculifelis.ganys.block;

import dev.oculifelis.ganys.GanysSurface;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

/** The tea plant. A plain farmland crop with eight ages, drawn in four stages, that drops tea leaves when grown. */
public class CamelliaCropBlock extends CropBlock {
    public CamelliaCropBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return GanysSurface.CAMELLIA_SEEDS.get();
    }
}
