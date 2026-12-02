package dev.oculifelis.ganys.block;

import dev.oculifelis.ganys.GanysSurface;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds nothing; it lets the pillar top draw the chest below and carries the item handler that reaches the chest. */
public class ChestPropellantBlockEntity extends BlockEntity {
    public ChestPropellantBlockEntity(BlockPos pos, BlockState state) {
        super(GanysSurface.CHEST_PROPELLANT_ENTITY.get(), pos, state);
    }
}
