package dev.oculifelis.ganys;

import javax.annotation.Nullable;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Item stack data kept in the stack's NBT. */
public final class GanysComponents {
    /** The inventory an endium tool sends its drops to (and an endium bow takes arrows from). */
    public static final String TAGGED_INVENTORY = "ganyscollection:tagged_inventory";
    /** Head drops an ender scythe has left, charged by lightning. */
    public static final String SCYTHE_CHARGES = "ganyscollection:scythe_charges";

    public static boolean hasTaggedInventory(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(TAGGED_INVENTORY);
    }

    public static @Nullable GlobalPos taggedInventory(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAGGED_INVENTORY)) return null;
        return GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.get(TAGGED_INVENTORY)).result().orElse(null);
    }

    public static void setTaggedInventory(ItemStack stack, GlobalPos pos) {
        GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, pos).result().ifPresent(t -> stack.getOrCreateTag().put(TAGGED_INVENTORY, t));
    }

    public static int scytheCharges(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0 : Math.max(0, tag.getInt(SCYTHE_CHARGES));
    }

    public static void setScytheCharges(ItemStack stack, int charges) {
        if (charges <= 0) {
            stack.removeTagKey(SCYTHE_CHARGES);
        } else {
            stack.getOrCreateTag().putInt(SCYTHE_CHARGES, charges);
        }
    }

    /** The item a storage case holds; the case stands for eight of it. */
    public static final String STORED_ITEM = "ganyscollection:stored_item";
    /** The mob an extended spawner item places, kept when a silky spawner is broken. */
    public static final String SPAWNER_MOB = "ganyscollection:spawner_mob";

    public static @Nullable ItemStack storedItem(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(STORED_ITEM, 10)) return null;
        ItemStack inner = ItemStack.of(tag.getCompound(STORED_ITEM));
        return inner.isEmpty() ? null : inner;
    }

    public static void setStoredItem(ItemStack stack, ItemStack inner) {
        stack.getOrCreateTag().put(STORED_ITEM, inner.copyWithCount(1).save(new CompoundTag()));
    }

    public static @Nullable ResourceLocation spawnerMob(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(SPAWNER_MOB, 8)) return null;
        return ResourceLocation.tryParse(tag.getString(SPAWNER_MOB));
    }

    public static void setSpawnerMob(ItemStack stack, ResourceLocation mob) {
        stack.getOrCreateTag().putString(SPAWNER_MOB, mob.toString());
    }

    private GanysComponents() {
    }
}
