package dev.oculifelis.ganys.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.oculifelis.ganys.GanysCollection;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

/** Loads, resolves and syncs every data map the mod reads. */
public final class DataMaps {
    private static final Logger LOG = LogUtils.getLogger();
    private static final List<DataMapType<?, ?>> ALL = new ArrayList<>();
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(GanysCollection.id("data_maps"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public record Compostable(float chance) {
        public static final Codec<Compostable> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(Compostable::chance)).apply(i, Compostable::new));
    }

    public record FurnaceFuel(int burnTime) {
        public static final Codec<FurnaceFuel> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(0, Integer.MAX_VALUE).fieldOf("burn_time").forGetter(FurnaceFuel::burnTime)).apply(i, FurnaceFuel::new));
    }

    /** Composter chances, item data map {@code ganyscollection:compostables}. */
    public static final DataMapType<Item, Compostable> COMPOSTABLES = DataMapType.builder(
            GanysCollection.id("compostables"), Registries.ITEM, Compostable.CODEC).build();
    /** Furnace burn times, item data map {@code ganyscollection:furnace_fuels}. */
    public static final DataMapType<Item, FurnaceFuel> FURNACE_FUELS = DataMapType.builder(
            GanysCollection.id("furnace_fuels"), Registries.ITEM, FurnaceFuel.CODEC).synced(FurnaceFuel.CODEC, false).build();

    private static Map<ResourceLocation, List<JsonObject>> pending = Map.of();
    /** Composter entries this mod put in, with what was there before, so a reload can take them back out. */
    private static final Map<ItemLike, Float> compostBefore = new HashMap<>();

    public static void register(DataMapType<?, ?>... types) {
        for (DataMapType<?, ?> t : types) ALL.add(t);
    }

    public static void init() {
        register(COMPOSTABLES, FURNACE_FUELS);
        CHANNEL.registerMessage(0, SyncMessage.class, SyncMessage::write, SyncMessage::read, DataMaps::handle);
        var bus = MinecraftForge.EVENT_BUS;
        bus.addListener((AddReloadListenerEvent e) -> e.addListener(new Loader()));
        bus.addListener((TagsUpdatedEvent e) -> {
            if (e.getUpdateCause() == TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) build(e.getRegistryAccess());
        });
        bus.addListener((OnDatapackSyncEvent e) -> {
            SyncMessage msg = SyncMessage.capture();
            if (e.getPlayer() != null) CHANNEL.send(PacketDistributor.PLAYER.with(e::getPlayer), msg);
            else CHANNEL.send(PacketDistributor.ALL.noArg(), msg);
        });
        bus.addListener((FurnaceFuelBurnTimeEvent e) -> {
            FurnaceFuel fuel = FURNACE_FUELS.get(e.getItemStack().getItem());
            if (fuel != null) e.setBurnTime(fuel.burnTime());
        });
    }

    private static final class Loader extends SimplePreparableReloadListener<Map<ResourceLocation, List<JsonObject>>> {
        @Override
        protected Map<ResourceLocation, List<JsonObject>> prepare(ResourceManager manager, ProfilerFiller profiler) {
            Map<ResourceLocation, List<JsonObject>> out = new HashMap<>();
            for (DataMapType<?, ?> type : ALL) {
                List<JsonObject> files = new ArrayList<>();
                for (Resource res : manager.getResourceStack(new ResourceLocation(type.id().getNamespace(), type.folder()))) {
                    try (Reader reader = res.openAsReader()) {
                        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                        if (json.has("forge:conditions") && !net.minecraftforge.common.crafting.CraftingHelper.processConditions(json,
                                "forge:conditions", net.minecraftforge.common.crafting.conditions.ICondition.IContext.EMPTY)) continue;
                        files.add(json);
                    } catch (Exception ex) {
                        LOG.error("Could not read data map {} from pack {}", type.id(), res.sourcePackId(), ex);
                    }
                }
                out.put(type.id(), files);
            }
            return out;
        }

        @Override
        protected void apply(Map<ResourceLocation, List<JsonObject>> files, ResourceManager manager, ProfilerFiller profiler) {
            pending = files;
        }
    }

    private static void build(RegistryAccess access) {
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, access);
        for (DataMapType<?, ?> type : ALL) build(type, pending.getOrDefault(type.id(), List.of()), ops);
        applyCompost();
    }

    private static <R, T> void build(DataMapType<R, T> type, List<JsonObject> files, RegistryOps<JsonElement> ops) {
        Registry<R> registry = type.registry();
        Map<R, T> map = new LinkedHashMap<>();
        for (JsonObject file : files) {
            if (file.has("replace") && file.get("replace").getAsBoolean()) map.clear();
            if (file.has("values")) {
                for (var entry : file.getAsJsonObject("values").entrySet()) {
                    JsonElement raw = entry.getValue();
                    if (raw.isJsonObject() && raw.getAsJsonObject().has("value") && onlyWrapperKeys(raw.getAsJsonObject())) {
                        raw = raw.getAsJsonObject().get("value");
                    }
                    var value = type.codec().parse(ops, raw)
                            .resultOrPartial(err -> LOG.error("Bad value for {} in data map {}: {}", entry.getKey(), type.id(), err));
                    if (value.isEmpty()) continue;
                    for (R key : keys(registry, entry.getKey(), type)) map.put(key, value.get());
                }
            }
            if (file.has("remove")) {
                for (JsonElement e : file.getAsJsonArray("remove")) for (R key : keys(registry, e.getAsString(), type)) map.remove(key);
            }
        }
        Map<R, T> fin = DataMapType.newMap();
        fin.putAll(map);
        type.set(fin);
    }

    private static boolean onlyWrapperKeys(JsonObject o) {
        for (String k : o.keySet()) if (!k.equals("value") && !k.equals("replace")) return false;
        return true;
    }

    private static <R> List<R> keys(Registry<R> registry, String key, DataMapType<R, ?> type) {
        List<R> out = new ArrayList<>();
        if (key.startsWith("#")) {
            TagKey<R> tag = TagKey.create(registry.key(), new ResourceLocation(key.substring(1)));
            registry.getTag(tag).ifPresent(set -> set.forEach(h -> out.add(h.value())));
        } else {
            ResourceLocation id = new ResourceLocation(key);
            registry.getOptional(id).ifPresentOrElse(out::add, () -> LOG.debug("Data map {} names unknown entry {}", type.id(), id));
        }
        return out;
    }

    private static void applyCompost() {
        compostBefore.forEach((item, chance) -> {
            if (chance == null) ComposterBlock.COMPOSTABLES.removeFloat(item);
            else ComposterBlock.COMPOSTABLES.put(item, chance.floatValue());
        });
        compostBefore.clear();
        COMPOSTABLES.values().forEach((item, c) -> {
            compostBefore.put(item, ComposterBlock.COMPOSTABLES.containsKey(item) ? ComposterBlock.COMPOSTABLES.getFloat(item) : null);
            ComposterBlock.COMPOSTABLES.put(item, c.chance());
        });
    }

    /** Every synced map as NBT, keyed by registry id. */
    public record SyncMessage(Map<ResourceLocation, Tag> maps) {
        static SyncMessage capture() {
            Map<ResourceLocation, Tag> maps = new LinkedHashMap<>();
            for (DataMapType<?, ?> type : ALL) {
                Tag tag = encode(type);
                if (tag != null) maps.put(type.id(), tag);
            }
            return new SyncMessage(maps);
        }

        private static <R, T> Tag encode(DataMapType<R, T> type) {
            if (type.networkCodec() == null) return null;
            Registry<R> registry = type.registry();
            Map<ResourceLocation, T> byId = new LinkedHashMap<>();
            type.values().forEach((k, v) -> byId.put(registry.getKey(k), v));
            return Codec.unboundedMap(ResourceLocation.CODEC, type.networkCodec()).encodeStart(NbtOps.INSTANCE, byId)
                    .resultOrPartial(err -> LOG.error("Could not sync data map {}: {}", type.id(), err)).orElse(null);
        }

        void write(FriendlyByteBuf buf) {
            CompoundTag root = new CompoundTag();
            maps.forEach((id, tag) -> root.put(id.toString(), tag));
            buf.writeNbt(root);
        }

        static SyncMessage read(FriendlyByteBuf buf) {
            CompoundTag root = buf.readNbt();
            Map<ResourceLocation, Tag> maps = new LinkedHashMap<>();
            if (root != null) for (String k : root.getAllKeys()) maps.put(new ResourceLocation(k), root.get(k));
            return new SyncMessage(maps);
        }
    }

    private static void handle(SyncMessage msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // a game hosted in this process already holds the server's tables
            if (ServerLifecycleHooks.getCurrentServer() != null) return;
            for (DataMapType<?, ?> type : ALL) {
                Tag tag = msg.maps().get(type.id());
                if (tag != null) receive(type, tag);
            }
        });
        ctx.get().setPacketHandled(true);
    }

    private static <R, T> void receive(DataMapType<R, T> type, Tag tag) {
        if (type.networkCodec() == null) return;
        Registry<R> registry = type.registry();
        Codec.unboundedMap(ResourceLocation.CODEC, type.networkCodec()).parse(NbtOps.INSTANCE, tag)
                .resultOrPartial(err -> LOG.error("Bad synced data map {}: {}", type.id(), err))
                .ifPresent(byId -> {
                    Map<R, T> map = DataMapType.newMap();
                    byId.forEach((id, v) -> registry.getOptional(id).ifPresent(k -> map.put(k, v)));
                    type.set(map);
                });
    }

    private DataMaps() {
    }
}
