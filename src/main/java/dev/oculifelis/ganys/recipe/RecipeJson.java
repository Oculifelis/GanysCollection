package dev.oculifelis.ganys.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.crafting.CraftingHelper;

/** JSON and network helpers shared by the mod's recipe serializers. */
public final class RecipeJson {
    private RecipeJson() {
    }

    /** Reads an item stack, taking either "item" or "id" for the item. */
    public static ItemStack stack(JsonElement element) {
        JsonObject json = GsonHelper.convertToJsonObject(element, "item stack");
        if (!json.has("item") && json.has("id")) {
            json = json.deepCopy();
            json.add("item", json.get("id"));
            json.remove("id");
        }
        ItemStack stack = CraftingHelper.getItemStack(json, true, false);
        if (stack.isEmpty()) throw new JsonParseException("Empty item stack");
        return stack;
    }

    public static List<ItemStack> stacks(JsonObject json, String key, int min, int max) {
        List<ItemStack> list = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(json, key)) list.add(stack(e));
        if (list.size() < min || list.size() > max)
            throw new JsonParseException(key + " needs " + min + " to " + max + " entries, got " + list.size());
        return List.copyOf(list);
    }

    public static int intRange(JsonObject json, String key, int fallback, int min, int max) {
        int v = GsonHelper.getAsInt(json, key, fallback);
        if (v < min || v > max) throw new JsonParseException(key + " must be " + min + " to " + max + ", got " + v);
        return v;
    }

    public interface JsonReader<T> {
        T read(ResourceLocation id, JsonObject json);
    }

    /** A serializer made of three functions. */
    public static <T extends Recipe<?>> RecipeSerializer<T> serializer(JsonReader<T> json, BiFunction<ResourceLocation, FriendlyByteBuf, T> read,
            BiConsumer<FriendlyByteBuf, T> write) {
        return new RecipeSerializer<>() {
            @Override
            public T fromJson(ResourceLocation id, JsonObject object) {
                return json.read(id, object);
            }

            @Override
            public T fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
                return read.apply(id, buf);
            }

            @Override
            public void toNetwork(FriendlyByteBuf buf, T recipe) {
                write.accept(buf, recipe);
            }
        };
    }
}
