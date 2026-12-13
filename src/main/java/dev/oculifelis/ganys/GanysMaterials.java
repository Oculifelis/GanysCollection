package dev.oculifelis.ganys;

import dev.oculifelis.ganys.reg.DeferredHolder;
import dev.oculifelis.ganys.reg.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;

/** Gany's End endium, Gany's Nether blaze and Gany's Surface wood materials, with the original numbers. */
public final class GanysMaterials {
    public static final TagKey<Item> ENDIUM_TOOL_MATERIALS = item("endium_tool_materials");
    public static final TagKey<Item> REPAIRS_ENDIUM_ARMOR = item("repairs_endium_armor");
    public static final TagKey<Item> REPAIRS_BLAZE_ARMOR = item("repairs_blaze_armor");
    public static final TagKey<Item> REPAIRS_WOODEN_ARMOR = item("repairs_wooden_armor");
    public static final TagKey<Item> IMPERVIOUSNESS_ITEMS = item("enchantable/imperviousness");

    /** Diamond level, 131 uses, speed 12, +1.5 damage. Enchantability 0, as in the original. */
    public static final Tier ENDIUM = new EndiumTier(131);
    public static final Tier REINFORCED_ENDIUM = new EndiumTier(1561);
    /** Endium sword and ender scythe: the tool stats with 500 uses, so the weapons last. */
    public static final Tier ENDIUM_WEAPON = new EndiumTier(500);

    /** Armour durability multipliers: durability is ArmorItem.Type's base times this. */
    public static final int ENDIUM_DURABILITY = 10;
    public static final int BLAZE_DURABILITY = 3;
    public static final int WOOD_DURABILITY = 8;

    public static final ArmorMaterial ENDIUM_ARMOR = new Material("endium", ENDIUM_DURABILITY, new int[] {2, 2, 4, 2}, 12,
            SoundEvents.ARMOR_EQUIP_IRON, REPAIRS_ENDIUM_ARMOR);
    public static final ArmorMaterial BLAZE_ARMOR = new Material("blaze", BLAZE_DURABILITY, new int[] {2, 5, 6, 2}, 25,
            SoundEvents.ARMOR_EQUIP_GOLD, REPAIRS_BLAZE_ARMOR);
    /** Gany's Surface wooden armour: durability 8, defence 2/4/3/2, enchantability 9, mended with logs. */
    public static final ArmorMaterial WOOD_ARMOR = new Material("wooden", WOOD_DURABILITY, new int[] {2, 3, 4, 2}, 9,
            SoundEvents.ARMOR_EQUIP_LEATHER, REPAIRS_WOODEN_ARMOR);

    public static final DeferredRegister<Enchantment> ENCHANTMENTS = DeferredRegister.create(Registries.ENCHANTMENT, GanysCollection.MOD_ID);
    /** Keeps water and rain from harming endium and blaze armour. Weight 5, cost 25 to 40, one level. */
    public static final DeferredHolder<Enchantment, Enchantment> IMPERVIOUSNESS = ENCHANTMENTS.register("imperviousness", Imperviousness::new);

    /** Vanilla's per-piece base durability (13/15/16/11) times the material's multiplier. */
    public static int durability(ArmorItem.Type type, int multiplier) {
        int base = switch (type) {
            case BOOTS -> 13;
            case LEGGINGS -> 15;
            case CHESTPLATE -> 16;
            case HELMET -> 11;
        };
        return base * multiplier;
    }

    private static TagKey<Item> item(String name) {
        return TagKey.create(Registries.ITEM, GanysCollection.id(name));
    }

    /** Defence is in boots, leggings, chestplate, helmet order, like ArmorItem.Type ordinals reversed. */
    private record Material(String name, int durability, int[] defence, int enchantability, SoundEvent sound, TagKey<Item> repair)
            implements ArmorMaterial {
        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return GanysMaterials.durability(type, durability);
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return switch (type) {
                case BOOTS -> defence[0];
                case LEGGINGS -> defence[1];
                case CHESTPLATE -> defence[2];
                case HELMET -> defence[3];
            };
        }

        @Override
        public int getEnchantmentValue() {
            return enchantability;
        }

        @Override
        public SoundEvent getEquipSound() {
            return sound;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(repair);
        }

        @Override
        public String getName() {
            return GanysCollection.MOD_ID + ":" + name;
        }

        @Override
        public float getToughness() {
            return 0.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.0F;
        }
    }

    private record EndiumTier(int uses) implements Tier {
        @Override
        public int getUses() {
            return uses;
        }

        @Override
        public float getSpeed() {
            return 12.0F;
        }

        @Override
        public float getAttackDamageBonus() {
            return 1.5F;
        }

        @Override
        public int getLevel() {
            return Tiers.DIAMOND.getLevel();
        }

        @Override
        public int getEnchantmentValue() {
            return 0;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ENDIUM_TOOL_MATERIALS);
        }
    }

    private static final class Imperviousness extends Enchantment {
        Imperviousness() {
            super(Rarity.UNCOMMON, EnchantmentCategory.ARMOR,
                    new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET});
        }

        @Override
        public int getMinCost(int level) {
            return 25;
        }

        @Override
        public int getMaxCost(int level) {
            return 40;
        }

        @Override
        public int getMaxLevel() {
            return 1;
        }

        @Override
        public boolean canEnchant(ItemStack stack) {
            return stack.is(IMPERVIOUSNESS_ITEMS);
        }

        @Override
        public boolean canApplyAtEnchantingTable(ItemStack stack) {
            return stack.is(IMPERVIOUSNESS_ITEMS);
        }
    }

    private GanysMaterials() {
    }
}
