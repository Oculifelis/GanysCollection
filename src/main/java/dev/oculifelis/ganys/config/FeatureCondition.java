package dev.oculifelis.ganys.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import dev.oculifelis.ganys.GanysCollection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

/** Load condition {@code {"type": "ganyscollection:feature", "feature": "<name>"}}: passes while that config switch is on. */
public record FeatureCondition(String feature) implements ICondition {
    public static final ResourceLocation ID = GanysCollection.id("feature");
    public static final IConditionSerializer<FeatureCondition> SERIALIZER = new IConditionSerializer<>() {
        @Override
        public void write(JsonObject json, FeatureCondition value) {
            json.addProperty("feature", value.feature());
        }

        @Override
        public FeatureCondition read(JsonObject json) {
            String feature = GsonHelper.getAsString(json, "feature");
            if (!GanysConfig.known(feature)) throw new JsonParseException("Unknown Gany's feature " + feature);
            return new FeatureCondition(feature);
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    };

    public static void register() {
        CraftingHelper.register(SERIALIZER);
    }

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(IContext context) {
        return GanysConfig.enabled(feature);
    }

    @Override
    public String toString() {
        return "ganyscollection:feature(\"" + feature + "\")";
    }
}
