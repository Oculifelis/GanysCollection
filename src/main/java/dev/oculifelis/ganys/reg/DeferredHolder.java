package dev.oculifelis.ganys.reg;

import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.RegistryObject;

/** A registered object, looked up once the registry is filled. */
public class DeferredHolder<R, T extends R> implements Supplier<T> {
    private final RegistryObject<T> object;
    private final ResourceKey<Registry<R>> registry;

    DeferredHolder(ResourceKey<Registry<R>> registry, RegistryObject<T> object) {
        this.registry = registry;
        this.object = object;
    }

    @Override
    public T get() {
        return object.get();
    }

    public T value() {
        return object.get();
    }

    public ResourceLocation getId() {
        return object.getId();
    }

    public ResourceKey<R> getKey() {
        return ResourceKey.create(registry, object.getId());
    }

    public boolean isBound() {
        return object.isPresent();
    }
}
