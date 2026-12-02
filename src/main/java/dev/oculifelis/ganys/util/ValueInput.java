package dev.oculifelis.ganys.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

/** Small reader over a compound tag, the counterpart of {@link ValueOutput}. */
public record ValueInput(CompoundTag tag, HolderLookup.Provider registries) {
    public DynamicOps<Tag> ops() {
        return registries.createSerializationContext(NbtOps.INSTANCE);
    }

    public <T> Optional<T> read(String key, Codec<T> codec) {
        Tag value = tag.get(key);
        return value == null ? Optional.empty() : codec.parse(ops(), value).result();
    }

    public int getIntOr(String key, int fallback) {
        return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? tag.getInt(key) : fallback;
    }

    public boolean getBooleanOr(String key, boolean fallback) {
        return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? tag.getBoolean(key) : fallback;
    }

    public String getStringOr(String key, String fallback) {
        return tag.contains(key, Tag.TAG_STRING) ? tag.getString(key) : fallback;
    }

    public Optional<ValueInput> child(String key) {
        return tag.contains(key, Tag.TAG_COMPOUND) ? Optional.of(new ValueInput(tag.getCompound(key), registries)) : Optional.empty();
    }

    public <T> List<T> listOrEmpty(String key, Codec<T> codec) {
        List<T> out = new ArrayList<>();
        if (tag.get(key) instanceof net.minecraft.nbt.ListTag list) {
            for (Tag t : list) codec.parse(ops(), t).result().ifPresent(out::add);
        }
        return out;
    }

    public void loadAll(NonNullList<ItemStack> items) {
        ContainerHelper.loadAllItems(tag, items, registries);
    }
}
