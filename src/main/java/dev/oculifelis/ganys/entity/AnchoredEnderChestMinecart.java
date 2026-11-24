package dev.oculifelis.ganys.entity;

import dev.oculifelis.ganys.GanysSurface;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.PlayerEnderChestContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A minecart carrying an anchored ender chest. Like the block, it is the ender inventory of the player who placed it while
 * they are online, for anyone who opens it and for hoppers; while they are offline it is empty. Breaking it never spills.
 */
public class AnchoredEnderChestMinecart extends AbstractMinecart implements Container {
    private static final Component TITLE = Component.translatable("container.ganyscollection.anchored_ender_chest");
    private @Nullable UUID owner;

    public AnchoredEnderChestMinecart(EntityType<? extends AnchoredEnderChestMinecart> type, Level level) {
        super(type, level);
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
    }

    public @Nullable UUID getOwner() {
        return owner;
    }

    /** The owner's ender inventory, or null when there is no owner or they are not online. Server side only. */
    public @Nullable PlayerEnderChestContainer ender() {
        MinecraftServer server = level().getServer();
        if (owner == null || server == null) return null;
        ServerPlayer player = server.getPlayerList().getPlayer(owner);
        return player != null ? player.getEnderChestInventory() : null;
    }

    @Override
    protected Item getDropItem() {
        return GanysSurface.ANCHORED_ENDER_CHEST_MINECART_ITEM.get();
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(GanysSurface.ANCHORED_ENDER_CHEST_MINECART_ITEM.get());
    }

    @Override
    public AbstractMinecart.Type getMinecartType() {
        return AbstractMinecart.Type.CHEST;
    }

    @Override
    public BlockState getDefaultDisplayBlockState() {
        return GanysSurface.ANCHORED_ENDER_CHEST.get().defaultBlockState().setValue(EnderChestBlock.FACING, Direction.NORTH);
    }

    @Override
    public int getDefaultDisplayOffset() {
        return 8;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (level() instanceof ServerLevel && ender() != null) {
            player.openMenu(new SimpleMenuProvider((id, inv, p) -> ChestMenu.threeRows(id, inv, this), TITLE));
            gameEvent(GameEvent.CONTAINER_OPEN, player);
        }
        return InteractionResult.sidedSuccess(level().isClientSide());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (owner != null) tag.putUUID("owner", owner);
    }

    @Override
    public int getContainerSize() {
        Container c = ender();
        return c != null ? c.getContainerSize() : 0;
    }

    @Override
    public boolean isEmpty() {
        Container c = ender();
        return c == null || c.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        Container c = ender();
        return c != null ? c.getItem(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        Container c = ender();
        return c != null ? c.removeItem(slot, count) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        Container c = ender();
        return c != null ? c.removeItemNoUpdate(slot) : ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        Container c = ender();
        if (c != null) c.setItem(slot, stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return ender() != null;
    }

    @Override
    public void setChanged() {
        Container c = ender();
        if (c != null) c.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return ender() != null && !isRemoved() && player.canInteractWithEntity(getBoundingBox(), 4.0);
    }

    @Override
    public void clearContent() {
    }
}
