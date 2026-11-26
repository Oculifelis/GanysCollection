package dev.oculifelis.ganys.item;

import java.util.function.Consumer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** A block item drawn with its block entity's model: the soul chest, anchored ender chest and horse armour stand. */
public class EntityModelBlockItem extends BlockItem {
    public EntityModelBlockItem(Block block, Properties props) {
        super(block, props);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(dev.oculifelis.ganys.client.GanysItemRenderer.EXTENSIONS);
    }
}
