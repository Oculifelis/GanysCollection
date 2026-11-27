package dev.oculifelis.ganys.block;

import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** One bucket of water that never runs out: anything may drain it, nothing may fill it. */
public final class InfiniteWaterHandler implements ResourceHandler<FluidResource> {
    public static final InfiniteWaterHandler INSTANCE = new InfiniteWaterHandler();
    public static final FluidResource WATER = FluidResource.of(Fluids.WATER);
    public static final int BUCKET = 1000;

    private InfiniteWaterHandler() {
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        return WATER;
    }

    @Override
    public long getAmountAsLong(int index) {
        return BUCKET;
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return BUCKET;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return resource.equals(WATER);
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return resource.equals(WATER) ? Math.min(amount, BUCKET) : 0;
    }
}
