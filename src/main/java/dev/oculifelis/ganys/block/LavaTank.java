package dev.oculifelis.ganys.block;

import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * A single lava tank for the Nether machines. Pipes may only fill it, only drain it, or both, as each machine allows.
 * The machine itself changes the amount directly with {@link #set}.
 */
public class LavaTank extends SnapshotJournal<Integer> implements ResourceHandler<FluidResource> {
    public static final FluidResource LAVA = FluidResource.of(Fluids.LAVA);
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
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        return amount > 0 ? LAVA : FluidResource.EMPTY;
    }

    @Override
    public long getAmountAsLong(int index) {
        return amount;
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return capacity;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return resource.equals(LAVA);
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (!pipesFill || index != 0 || !isValid(0, resource)) return 0;
        int moved = Math.min(amount, space());
        if (moved > 0) {
            updateSnapshots(transaction);
            this.amount += moved;
        }
        return moved;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (!pipesDrain || index != 0 || !isValid(0, resource)) return 0;
        int moved = Math.min(amount, this.amount);
        if (moved > 0) {
            updateSnapshots(transaction);
            this.amount -= moved;
        }
        return moved;
    }

    @Override
    protected Integer createSnapshot() {
        return amount;
    }

    @Override
    protected void revertToSnapshot(Integer snapshot) {
        amount = snapshot;
    }

    @Override
    protected void onRootCommit(Integer originalState) {
        if (originalState != amount) onChange.run();
    }
}
