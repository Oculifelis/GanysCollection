package dev.oculifelis.ganys.data;

import com.mojang.serialization.Codec;
import java.util.IdentityHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * A table keyed by registry entries, read from {@code data/<ns>/data_maps/<registry>/<path>.json} in every data pack.
 * Later packs add to or override earlier ones entry by entry; {@code "replace": true} starts over and {@code "remove"}
 * drops entries.
 */
public final class DataMapType<R, T> {
    private final ResourceLocation id;
    private final ResourceKey<? extends Registry<R>> registryKey;
    private final Codec<T> codec;
    private final @Nullable Codec<T> networkCodec;
    private volatile Map<R, T> values = Map.of();

    private DataMapType(ResourceLocation id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec, @Nullable Codec<T> networkCodec) {
        this.id = id;
        this.registryKey = registryKey;
        this.codec = codec;
        this.networkCodec = networkCodec;
    }

    public static <R, T> Builder<R, T> builder(ResourceLocation id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec) {
        return new Builder<>(id, registryKey, codec);
    }

    public @Nullable T get(R key) {
        return values.get(key);
    }

    public Map<R, T> values() {
        return values;
    }

    void set(Map<R, T> map) {
        values = map;
    }

    public ResourceLocation id() {
        return id;
    }

    public ResourceKey<? extends Registry<R>> registryKey() {
        return registryKey;
    }

    @SuppressWarnings("unchecked")
    public Registry<R> registry() {
        return (Registry<R>) BuiltInRegistries.REGISTRY.get(registryKey.location());
    }

    public Codec<T> codec() {
        return codec;
    }

    public @Nullable Codec<T> networkCodec() {
        return networkCodec;
    }

    /** The folder below {@code data_maps/}: the registry path, with its namespace in front when it is not minecraft. */
    public String folder() {
        ResourceLocation r = registryKey.location();
        String reg = r.getNamespace().equals("minecraft") ? r.getPath() : r.getNamespace() + "/" + r.getPath();
        return "data_maps/" + reg + "/" + id.getPath() + ".json";
    }

    static <R, T> Map<R, T> newMap() {
        return new IdentityHashMap<>();
    }

    public static final class Builder<R, T> {
        private final ResourceLocation id;
        private final ResourceKey<? extends Registry<R>> registryKey;
        private final Codec<T> codec;
        private @Nullable Codec<T> networkCodec;

        private Builder(ResourceLocation id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec) {
            this.id = id;
            this.registryKey = registryKey;
            this.codec = codec;
        }

        public Builder<R, T> synced(Codec<T> networkCodec, boolean required) {
            this.networkCodec = networkCodec;
            return this;
        }

        public DataMapType<R, T> build() {
            return new DataMapType<>(id, registryKey, codec, networkCodec);
        }
    }
}
