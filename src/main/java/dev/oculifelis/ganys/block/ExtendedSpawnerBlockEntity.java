package dev.oculifelis.ganys.block;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import dev.oculifelis.ganys.GanysComponents;
import dev.oculifelis.ganys.GanysMachines;
import dev.oculifelis.ganys.GanysTags;
import dev.oculifelis.ganys.SpawnerUpgrade;
import dev.oculifelis.ganys.SpawnerUpgrade.Kind;
import dev.oculifelis.ganys.item.SkeletonSpawnerItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gameevent.GameEvent;
import dev.oculifelis.ganys.util.ValueInput;
import dev.oculifelis.ganys.util.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

/**
 * Gany's Nether extended spawner. It keeps every upgrade item applied to it, works out its tier and options from them,
 * and runs its own spawn loop (BaseSpawner's, with the upgrade numbers): spawn count 4 plus quantity upgrades, range 4
 * plus range upgrades, at most 6 + quantity + 2 x range mobs nearby, delay 200 - 2^tier to 800 - 4 x 2^tier ticks.
 */
public class ExtendedSpawnerBlockEntity extends BlockEntity {
    public static final int MAX_EGGS = 3;
    private @Nullable ResourceLocation mob;
    private final List<ItemStack> upgrades = new ArrayList<>();
    private final List<ItemStack> eggs = new ArrayList<>();
    private int delay = 20;

    public ExtendedSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(GanysMachines.EXTENDED_SPAWNER_ENTITY.get(), pos, state);
    }

    public @Nullable ResourceLocation mob() {
        return mob;
    }

    public void setMob(@Nullable ResourceLocation mob) {
        this.mob = mob;
        setChanged();
    }

    public List<ItemStack> upgrades() {
        return upgrades;
    }

    public List<ItemStack> eggs() {
        return eggs;
    }

    public int count(Kind kind) {
        int n = 0;
        for (ItemStack s : upgrades) if (SpawnerUpgrade.of(s) == kind) n++;
        return n;
    }

    public boolean has(Kind kind) {
        return count(kind) > 0;
    }

    public int tier() {
        int t = 0;
        for (ItemStack s : upgrades) {
            Kind k = SpawnerUpgrade.of(s);
            if (k != null && k.tier > t) t = k.tier;
        }
        return t;
    }

    public int slots() {
        return tier() * 2;
    }

    public int slotsUsed() {
        int n = 0;
        for (ItemStack s : upgrades) {
            Kind k = SpawnerUpgrade.of(s);
            if (k != null && !k.isTier()) n++;
        }
        return n;
    }

    public int spawnCount() {
        return 4 + count(Kind.QUANTITY);
    }

    public int spawnRange() {
        return 4 + count(Kind.RANGE);
    }

    public int maxNearby() {
        return 6 + count(Kind.QUANTITY) + 2 * count(Kind.RANGE);
    }

    /** Adds one upgrade if it fits: a tier only right after the one below it, an option only into a free slot. */
    public boolean apply(Kind kind, ItemStack stack) {
        if (kind.isTier()) {
            if (kind.tier != tier() + 1) return false;
        } else {
            if (slotsUsed() >= slots()) return false;
            if (!kind.stacks() && has(kind)) return false;
        }
        upgrades.add(stack.copyWithCount(1));
        setChanged();
        return true;
    }

    /** At tier 7 the spawner holds up to three eggs, first in first out, and spawns a random one of them. */
    public boolean addEgg(ItemStack egg) {
        if (tier() < Kind.TIER_7.tier || typeOf(egg) == null) return false;
        if (eggs.size() >= MAX_EGGS && level != null) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), eggs.removeFirst());
        }
        eggs.add(egg.copyWithCount(1));
        setChanged();
        return true;
    }

    public static @Nullable EntityType<?> typeOf(ItemStack egg) {
        if (egg.getItem() instanceof SkeletonSpawnerItem skeleton) return skeleton.type();
        return egg.getItem() instanceof SpawnEggItem spawnEgg ? spawnEgg.getType(egg) : null;
    }

    private @Nullable EntityType<?> pickType(RandomSource random) {
        if (tier() >= Kind.TIER_7.tier && !eggs.isEmpty()) {
            EntityType<?> type = typeOf(eggs.get(random.nextInt(eggs.size())));
            if (type != null) return type;
        }
        return mob == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(mob).orElse(null);
    }

    public boolean active(ServerLevel level) {
        BlockPos p = worldPosition;
        boolean redstone = !has(Kind.REDSTONE) || !level.hasNeighborSignal(p);
        boolean player = has(Kind.NO_PLAYER) || level.hasNearbyAlivePlayer(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 16.0);
        return redstone && player;
    }

    private void resetDelay(RandomSource random) {
        int t = tier();
        int min = (int) (200 - Math.pow(2, t));
        int max = (int) (800 - 4 * Math.pow(2, t));
        delay = min + random.nextInt(max - min);
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ExtendedSpawnerBlockEntity be) {
        if (!(level instanceof ServerLevel server) || !be.active(server)) return;
        RandomSource random = server.getRandom();
        if (be.delay < 0) be.resetDelay(random);
        if (be.delay > 0) {
            be.delay--;
            return;
        }
        be.spawn(server, random);
    }

    /** One spawn attempt, as the original ran it when the delay hit zero. Returns how many mobs came out. */
    public int spawn(ServerLevel level, RandomSource random) {
        BlockPos pos = worldPosition;
        int range = spawnRange();
        boolean ignore = has(Kind.IGNORE_CONDITIONS);
        int spawned = 0;
        for (int i = 0; i < spawnCount(); i++) {
            EntityType<?> type = pickType(random);
            if (type == null) return spawned;
            double x = pos.getX() + (random.nextDouble() - random.nextDouble()) * range + 0.5;
            double y = pos.getY() + random.nextInt(3) - 1;
            double z = pos.getZ() + (random.nextDouble() - random.nextDouble()) * range + 0.5;
            AABB box = type.getSpawnAABB(x, y, z);
            if (!level.noCollision(box)) continue;
            BlockPos at = BlockPos.containing(x, y, z);
            if (ignore) {
                if (level.containsAnyLiquid(box)) continue;
            } else {
                if (!SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.SPAWNER, at, random)) continue;
                if (type.builtInRegistryHolder().is(GanysTags.NETHER_ONLY_SPAWNER_MOBS) && level.dimension() != Level.NETHER) continue;
            }
            Entity entity = type.create(level);
            if (entity == null) return spawned;
            entity.moveTo(x, y, z, random.nextFloat() * 360.0F, 0.0F);
            int nearby = level.getEntities(EntityTypeTest.forExactClass(entity.getClass()),
                    new AABB(pos).inflate(range * 2, 4.0, range * 2), EntitySelector.NO_SPECTATORS).size();
            if (nearby >= maxNearby()) {
                resetDelay(random);
                return spawned;
            }
            if (entity instanceof Mob m) {
                if (!ignore && !EventHooks.checkSpawnPosition(m, level, MobSpawnType.SPAWNER)) continue;
                EventHooks.finalizeMobSpawn(m, level, level.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.SPAWNER, null);
            }
            if (!level.tryAddFreshEntityWithPassengers(entity)) {
                resetDelay(random);
                return spawned;
            }
            level.levelEvent(2004, pos, 0);
            level.gameEvent(entity, GameEvent.ENTITY_PLACE, at);
            if (entity instanceof Mob m) m.spawnAnim();
            spawned++;
        }
        if (spawned > 0) resetDelay(random);
        return spawned;
    }

    /** What the spawner gives back when broken. A silky spawner drops itself and keeps its first coal upgrade. */
    public List<ItemStack> drops() {
        List<ItemStack> out = new ArrayList<>();
        boolean silky = has(Kind.SILKY);
        boolean keptCoal = false;
        if (silky) {
            ItemStack spawner = new ItemStack(GanysMachines.EXTENDED_SPAWNER_ITEM.get());
            if (mob != null) spawner.set(GanysComponents.SPAWNER_MOB.get(), mob);
            out.add(spawner);
        }
        for (ItemStack s : upgrades) {
            if (silky && !keptCoal && SpawnerUpgrade.of(s) == Kind.TIER_0) {
                keptCoal = true;
                continue;
            }
            out.add(s.copy());
        }
        for (ItemStack e : eggs) out.add(e.copy());
        return out;
    }

    public void dropContents(BlockPos pos) {
        if (level != null) {
            for (ItemStack s : drops()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s);
        }
        upgrades.clear();
        eggs.clear();
    }

    public List<Component> describe() {
        List<Component> lines = new ArrayList<>();
        String k = "block.ganyscollection.extended_spawner.";
        lines.add(Component.translatable(k + "tier", tier()).withStyle(ChatFormatting.BOLD));
        lines.add(Component.translatable(k + "slots", slots(), slots() - slotsUsed()));
        lines.add(Component.translatable(k + "quantity", spawnCount()));
        int r = spawnRange();
        lines.add(Component.translatable(k + "range", r, r * 4 + 1, 9, r * 4 + 1));
        for (Kind kind : new Kind[]{Kind.REDSTONE, Kind.NO_PLAYER, Kind.IGNORE_CONDITIONS, Kind.SILKY}) {
            if (has(kind)) lines.add(Component.translatable(k + kind.getSerializedName()).withStyle(ChatFormatting.ITALIC));
        }
        EntityType<?> base = mob == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(mob).orElse(null);
        if (base != null) lines.add(Component.translatable(k + "mob", base.getDescription()));
        for (ItemStack e : eggs) {
            EntityType<?> t = typeOf(e);
            if (t != null) lines.add(Component.translatable(k + "egg", t.getDescription()));
        }
        return lines;
    }

    @Override
    protected void loadAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.loadAdditional(nbtTag, nbtRegistries);
        ValueInput input = new ValueInput(nbtTag, nbtRegistries);
        mob = input.read("mob", ResourceLocation.CODEC).orElse(null);
        upgrades.clear();
        upgrades.addAll(input.read("upgrades", ItemStack.CODEC.listOf()).orElse(List.of()));
        eggs.clear();
        eggs.addAll(input.read("eggs", ItemStack.CODEC.listOf()).orElse(List.of()));
        delay = input.getIntOr("delay", 20);
    }

    @Override
    protected void saveAdditional(CompoundTag nbtTag, HolderLookup.Provider nbtRegistries) {
        super.saveAdditional(nbtTag, nbtRegistries);
        ValueOutput output = new ValueOutput(nbtTag, nbtRegistries);
        output.storeNullable("mob", ResourceLocation.CODEC, mob);
        output.store("upgrades", ItemStack.CODEC.listOf(), upgrades);
        output.store("eggs", ItemStack.CODEC.listOf(), eggs);
        output.putInt("delay", delay);
    }
}
