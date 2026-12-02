package dev.oculifelis.ganys.block;

import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

/**
 * A single lava tank for the Nether machines. Pipes may only fill it, only drain it, or both, as each machine allows.
 * The machine itself changes the amount directly with {@link #set}.
 */
public class LavaTank implements IFluidHandler {
    private final int capacity;
    private final boolean pipesFill;
    private final boolean pipesDrain;
    private final Runnable onChange;
    private int amount;

    public LavaTank(int capacity, boolean pipesFill, boolean pipesDrain, Runnable onChange) {
        this.capacity = capacity;
        this.pipesFill = pipesFill;
        this.pipesDrain = pipesDrain;
        this.onChange = onChange;
    }

    public static FluidStack lava(int amount) {
        return new FluidStack(Fluids.LAVA, amount);
    }

    public int amount() {
        return amount;
    }

    public int capacity() {
        return capacity;
    }

    public int space() {
        return capacity - amount;
    }

    public void set(int amount) {
        this.amount = Math.max(0, Math.min(capacity, amount));
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return amount > 0 ? lava(amount) : FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return capacity;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return stack.getFluid() == Fluids.LAVA;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (!pipesFill || resource.isEmpty() || !isFluidValid(0, resource)) return 0;
        int moved = Math.min(resource.getAmount(), space());
        if (moved > 0 && action.execute()) {
            amount += moved;
            onChange.run();
        }
        return moved;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || !isFluidValid(0, resource)) return FluidStack.EMPTY;
        return drain(resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (!pipesDrain || maxDrain <= 0) return FluidStack.EMPTY;
        int moved = Math.min(maxDrain, amount);
        if (moved <= 0) return FluidStack.EMPTY;
        if (action.execute()) {
            amount -= moved;
            onChange.run();
        }
        return lava(moved);
    }
}
