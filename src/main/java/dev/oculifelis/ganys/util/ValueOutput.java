package dev.oculifelis.ganys.util;

import com.mojang.serialization.Codec;
import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

/** Small writer over a compound tag, so block entity saving reads the same on every Minecraft version. */
public record ValueOutput(CompoundTag tag) {
    public <T> void store(String key, Codec<T> codec, T value) {
        codec.encodeStart(NbtOps.INSTANCE, value).result().ifPresent(t -> tag.put(key, t));
    }

    public <T> void storeNullable(String key, Codec<T> codec, @Nullable T value) {
        if (value != null) store(key, codec, value);
    }

    /** Writes a stack as a compound; an empty stack writes nothing. */
    public void storeStack(String key, ItemStack stack) {
        if (!stack.isEmpty()) tag.put(key, stack.save(new CompoundTag()));
    }

    public void putInt(String key, int value) {
        tag.putInt(key, value);
    }

    public void putBoolean(String key, boolean value) {
        tag.putBoolean(key, value);
    }

    public void putString(String key, String value) {
        tag.putString(key, value);
    }

    public ValueOutput child(String key) {
        CompoundTag child = new CompoundTag();
        tag.put(key, child);
        return new ValueOutput(child);
    }

    public <T> TypedOutputList<T> list(String key, Codec<T> codec) {
        ListTag list = new ListTag();
        tag.put(key, list);
        return value -> codec.encodeStart(NbtOps.INSTANCE, value).result().ifPresent(list::add);
    }

    public void saveAll(NonNullList<ItemStack> items) {
        ContainerHelper.saveAllItems(tag, items);
    }

    public interface TypedOutputList<T> {
        void add(T value);
    }
}
