package dev.oculifelis.ganys.block;

import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

/** One bucket of water that never runs out: anything may drain it, nothing may fill it. */
public final class InfiniteWaterHandler implements IFluidHandler {
    public static final InfiniteWaterHandler INSTANCE = new InfiniteWaterHandler();
    public static final int BUCKET = 1000;

    private InfiniteWaterHandler() {
    }

    public static FluidStack water(int amount) {
        return new FluidStack(Fluids.WATER, amount);
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return water(BUCKET);
    }

    @Override
    public int getTankCapacity(int tank) {
        return BUCKET;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return stack.getFluid() == Fluids.WATER;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return resource.getFluid() == Fluids.WATER ? drain(resource.getAmount(), action) : FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return maxDrain > 0 ? water(Math.min(maxDrain, BUCKET)) : FluidStack.EMPTY;
    }
}
