package dev.oculifelis.ganys;

import dev.oculifelis.ganys.block.AnchoredEnderChestBlockEntity;
import dev.oculifelis.ganys.block.SoulChestBlockEntity;
import dev.oculifelis.ganys.block.VoidCrateBlockEntity;
import dev.oculifelis.ganys.data.DataMaps;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraft.world.WorldlyContainer;
import dev.oculifelis.ganys.block.ChestPropellantBlock;
import dev.oculifelis.ganys.block.ChestPropellantBlockEntity;
import dev.oculifelis.ganys.block.FilteringHopperBlockEntity;
import dev.oculifelis.ganys.block.GanysContainerBlockEntity;
import dev.oculifelis.ganys.block.InfiniteWaterHandler;
import dev.oculifelis.ganys.block.InfiniteWaterSourceBlockEntity;
import dev.oculifelis.ganys.block.InventoryBinderBlockEntity;
import dev.oculifelis.ganys.block.MagmaticCentrifugeBlockEntity;
import dev.oculifelis.ganys.block.VolcanicFurnaceBlockEntity;
import dev.oculifelis.ganys.block.WorkTableBlockEntity;
import dev.oculifelis.ganys.item.EnderScytheItem;
import dev.oculifelis.ganys.block.WeepingPodBlock;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import javax.annotation.Nullable;

/** Gany's End game events: inventory tagging, head drops, scythe charging, the endium chestplate and ender flower bone meal. */
public final class GanysEvents {
    public static void register(IEventBus modBus) {
        DataMaps.register(InteractionData.CROP_SEEDS, InteractionData.FREEZING, InteractionData.DETECTOR_FLUIDS, MobHead.DATA_MAP,
                CakeFood.DATA_MAP, SoulTnt.DATA_MAP, ClubKnockback.DATA_MAP, BlazeGolemStats.DATA_MAP, SceptreStats.DATA_MAP,
                EnderFurnaceFuel.DATA_MAP, SpawnerUpgrade.DATA_MAP, OrganicMatter.DATA_MAP, VolcanicMelting.DATA_MAP);
        DataMaps.init();
        modBus.addListener((net.minecraftforge.event.entity.EntityAttributeCreationEvent e) ->
                e.put(GanysSurface.BLAZE_GOLEM.get(), dev.oculifelis.ganys.entity.BlazeGolem.createAttributes().build()));
        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.addGenericListener(BlockEntity.class, GanysEvents::attachCapabilities);
        bus.addListener(GanysEvents::tag);
        bus.addListener(GanysEvents::plantPod);
        bus.addListener(EventPriority.LOWEST, GanysEvents::livingDrops);
        bus.addListener(GanysEvents::lightning);
        bus.addListener(GanysEvents::bonemeal);
        bus.addListener(GanysEvents::fireproofChest);
        bus.addListener(dev.oculifelis.ganys.item.HorsalyserItem::attack);
        bus.addListener(GanysEvents::upgradeSpawner);
    }

    /** A coal spawner upgrade used on a vanilla spawner turns it into an extended spawner. */
    private static void upgradeSpawner(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().isShiftKeyDown()) return;
        if (!dev.oculifelis.ganys.block.ExtendedSpawnerBlock.convert(event.getLevel(), event.getPos(), event.getEntity(), event.getItemStack())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    /** Right-clicking the side of obsidian with a ghast tear plants a weeping pod there. */
    private static void plantPod(PlayerInteractEvent.RightClickBlock event) {
        if (!dev.oculifelis.ganys.config.GanysConfig.enabled("weeping_pod")) return;
        ItemStack stack = event.getItemStack();
        if (!stack.is(GanysTags.PLANTS_WEEPING_POD) || event.getFace() == null) return;
        Level level = event.getLevel();
        BlockPos pos = event.getPos().relative(event.getFace());
        if (!WeepingPodBlock.plant(level, pos, event.getFace().getOpposite())) return;
        if (!level.isClientSide() && !event.getEntity().getAbilities().instabuild) stack.shrink(1);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    /** Sneak + right-click an inventory with an endium tool or bow: its drops go there from now on. */
    private static void tag(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        if (!player.isShiftKeyDown() || !stack.is(GanysTags.INVENTORY_TAGGERS)) return;
        Level level = event.getLevel();
        if (level.isClientSide()) {
            // The client has no item capabilities for most blocks; let the server decide and just swing.
            if (level.getBlockEntity(event.getPos()) == null) return;
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }
        if (itemHandler(level, event.getPos(), null) == null) return;
        GanysComponents.setTaggedInventory(stack, GlobalPos.of(level.dimension(), event.getPos().immutable()));
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    /** The handler a tagged item points at, when it is loaded and in this dimension. */
    public static @Nullable IItemHandler taggedHandler(ItemStack stack, ServerLevel level) {
        if (!stack.is(GanysTags.INVENTORY_TAGGERS)) return null;
        GlobalPos tag = GanysComponents.taggedInventory(stack);
        if (tag == null || tag.dimension() != level.dimension() || !level.isLoaded(tag.pos())) return null;
        return itemHandler(level, tag.pos(), null);
    }

    /** The item handler a block entity offers on a side, or null. */
    public static @Nullable IItemHandler itemHandler(Level level, BlockPos pos, @Nullable Direction side) {
        BlockEntity be = level.getBlockEntity(pos);
        return be == null ? null : be.getCapability(ForgeCapabilities.ITEM_HANDLER, side).resolve().orElse(null);
    }

    /** The fluid handler a block entity offers on a side, or null. */
    public static @Nullable IFluidHandler fluidHandler(Level level, BlockPos pos, @Nullable Direction side) {
        BlockEntity be = level.getBlockEntity(pos);
        return be == null ? null : be.getCapability(ForgeCapabilities.FLUID_HANDLER, side).resolve().orElse(null);
    }

    private static boolean offersItems(BlockEntity be) {
        return be instanceof SoulChestBlockEntity || be instanceof VoidCrateBlockEntity || be instanceof AnchoredEnderChestBlockEntity
                || be instanceof WorldlyContainer && be instanceof GanysContainerBlockEntity || be instanceof WorkTableBlockEntity
                || be instanceof FilteringHopperBlockEntity || be instanceof InventoryBinderBlockEntity || be instanceof ChestPropellantBlockEntity;
    }

    private static @Nullable IItemHandler items(BlockEntity be, @Nullable Direction side) {
        if (be instanceof AnchoredEnderChestBlockEntity chest) return chest.ender() == null ? null : new InvWrapper(chest);
        if (be instanceof InventoryBinderBlockEntity binder) return binder.inventory();
        if (be instanceof ChestPropellantBlockEntity) {
            Level level = be.getLevel();
            if (level == null) return null;
            BlockPos target = ChestPropellantBlock.target(level, be.getBlockPos());
            return target == null ? null : itemHandler(level, target, side);
        }
        if (be instanceof WorldlyContainer sided && be instanceof GanysContainerBlockEntity)
            return side == null ? new InvWrapper(sided) : new SidedInvWrapper(sided, side);
        return be instanceof Container c ? new InvWrapper(c) : null;
    }

    private static @Nullable IFluidHandler fluids(BlockEntity be) {
        if (be instanceof VolcanicFurnaceBlockEntity furnace) return furnace.tank();
        if (be instanceof MagmaticCentrifugeBlockEntity centrifuge) return centrifuge.tank();
        if (be instanceof InfiniteWaterSourceBlockEntity) return InfiniteWaterHandler.INSTANCE;
        return null;
    }

    /** Soul chests and void crates always offer their slots; an anchored ender chest only while its owner is online. */
    private static void attachCapabilities(AttachCapabilitiesEvent<BlockEntity> event) {
        BlockEntity be = event.getObject();
        if (offersItems(be)) event.addCapability(GanysCollection.id("items"), new ICapabilityProvider() {
            @Override
            public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
                if (cap != ForgeCapabilities.ITEM_HANDLER) return LazyOptional.empty();
                IItemHandler handler = items(be, side);
                return handler == null ? LazyOptional.empty() : LazyOptional.of(() -> handler).cast();
            }
        });
        if (fluids(be) != null) event.addCapability(GanysCollection.id("fluids"), new ICapabilityProvider() {
            @Override
            public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
                if (cap != ForgeCapabilities.FLUID_HANDLER) return LazyOptional.empty();
                IFluidHandler handler = fluids(be);
                return handler == null ? LazyOptional.empty() : LazyOptional.of(() -> handler).cast();
            }
        });
    }

    /** Moves each drop into the handler; drops that fit whole are removed, the rest keep what is left over. */
    private static void insert(IItemHandler handler, Collection<ItemEntity> drops) {
        for (Iterator<ItemEntity> it = drops.iterator(); it.hasNext(); ) {
            ItemEntity drop = it.next();
            ItemStack left = ItemHandlerHelper.insertItem(handler, drop.getItem(), false);
            if (left.isEmpty()) {
                it.remove();
                drop.discard();
            } else {
                drop.setItem(left);
            }
        }
    }

    private static void livingDrops(LivingDropsEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level)) return;
        ItemStack weapon = event.getSource().getEntity() instanceof Player p ? p.getMainHandItem() : ItemStack.EMPTY;
        MobHead head = dev.oculifelis.ganys.config.GanysConfig.enabled("mob_heads") ? MobHead.of(victim.getType()) : null;
        if (head != null) {
            int looting = weapon.isEmpty() ? 0 : EnchantmentHelper.getItemEnchantmentLevel(Enchantments.MOB_LOOTING, weapon);
            if (head.random() && victim.getRandom().nextInt(head.rollBound(looting)) == 0) {
                addHead(event, victim, head);
            }
            if (weapon.getItem() instanceof EnderScytheItem) {
                int charges = EnderScytheItem.charges(weapon);
                if (charges > 0) {
                    addHead(event, victim, head);
                    EnderScytheItem.setCharges(weapon, charges - 1);
                }
            }
        }
        IItemHandler handler = taggedHandler(weapon, level);
        if (handler != null) insert(handler, event.getDrops());
    }

    private static void addHead(LivingDropsEvent event, LivingEntity victim, MobHead head) {
        ItemStack stack = new ItemStack(head.item());
        if (victim instanceof Player killed) stack.getOrCreateTag().put("SkullOwner", NbtUtils.writeGameProfile(new CompoundTag(), killed.getGameProfile()));
        ItemEntity entity = new ItemEntity(victim.level(), victim.getX(), victim.getY(), victim.getZ(), stack);
        entity.setDefaultPickUpDelay();
        event.getDrops().add(entity);
    }

    /** Each strike has a 50 % chance to add a charge to every ender scythe the player carries. */
    private static void lightning(EntityStruckByLightningEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) return;
        if (player.getRandom().nextBoolean()) return;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof EnderScytheItem) EnderScytheItem.setCharges(stack, EnderScytheItem.charges(stack) + 1);
        }
    }

    /** Bone meal on end stone in the End, with air above, grows an ender flower. */
    private static void bonemeal(BonemealEvent event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!dev.oculifelis.ganys.config.GanysConfig.enabled("ender_flower")) return;
        if (level.dimension() != Level.END || !event.getBlock().is(GanysTags.ENDER_FLOWER_SOIL) || !level.getBlockState(pos.above()).isAir()) return;
        if (!level.isClientSide()) {
            level.setBlockAndUpdate(pos.above(), GanysBlocks.ENDER_FLOWER.get().defaultBlockState());
        }
        // Forge takes the bone meal itself on ALLOW
        event.setResult(Event.Result.ALLOW);
    }

    /** The endium chestplate keeps out fire and lava damage. */
    private static void fireproofChest(LivingAttackEvent event) {
        if (event.getSource().is(DamageTypeTags.IS_FIRE)
                && event.getEntity().getItemBySlot(EquipmentSlot.CHEST).is(GanysTags.FIREPROOF_CHEST_ARMOR)) {
            event.setCanceled(true);
        }
    }

    private GanysEvents() {
    }
}
