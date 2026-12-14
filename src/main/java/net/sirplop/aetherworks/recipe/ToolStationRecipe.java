package net.sirplop.aetherworks.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.*;
import com.rekindled.embers.recipe.RecipeSerialization;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ToolStationRecipe implements IToolStationRecipe{
    public static final Serializer SERIALIZER = new Serializer();

    public final List<Ingredient> inputs;
    public final int temperature;
    public final double temperatureRate;

    public final ItemStack output;

    public ToolStationRecipe(List<Ingredient> inputs,  int temperature, double temperatureRate, ItemStack output) {
        this.inputs = inputs;
        this.temperature = temperature;
        this.temperatureRate = temperatureRate;
        this.output = output;
    }

    @Override
    public boolean matches(RecipeWrapper context, Level level) {
        for (int i = 0; i < inputs.size(); i++) {
            if (!inputs.get(i).test(context.getItem(i)))
                return false;
        }
        return true;
    }

    @Override
    public ItemStack getOutput(RecipeWrapper context) {
        return getResultItem();
    }

    @Override
    public ItemStack assemble(RecipeWrapper context, HolderLookup.Provider registry) {
        for (int i = 0; i < inputs.size(); i++) {
            if (inputs.get(i).test(context.getItem(i))) {
                context.getItem(i).setCount(0);
            }
        }
        return this.getOutput(context);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
    @Override
    public ItemStack getResultItem() {
        return output.copy();
    }

    @Override
    public List<Ingredient> getDisplayInputs() {
        return inputs;
    }

    @Override
    public int getTemperature() {
        return temperature;
    }
    @Override
    public double getTemperatureRate() {
        return temperatureRate;
    }

    public static class Serializer implements RecipeSerializer<ToolStationRecipe> {

        private static final MapCodec<ToolStationRecipe> CODEC =
                MapCodec.assumeMapUnsafe(Codec.PASSTHROUGH.comapFlatMap(
                        Serializer::fromDynamic, Serializer::toDynamic));

        private static final StreamCodec<RegistryFriendlyByteBuf, ToolStationRecipe> STREAM_CODEC =
                StreamCodec.of(Serializer::toNetwork, Serializer::fromNetwork);

        @Override
        public MapCodec<ToolStationRecipe> codec() { return CODEC; }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ToolStationRecipe> streamCodec() { return STREAM_CODEC; }

        private static DataResult<ToolStationRecipe> fromDynamic(Dynamic<?> dynamic) {
            JsonElement element = dynamic.convert(JsonOps.INSTANCE).getValue();
            return element.isJsonObject()
                    ? DataResult.success(fromJson(element.getAsJsonObject()))
                    : DataResult.error(() -> "Expected a recipe object");
        }

        private static Dynamic<?> toDynamic(ToolStationRecipe recipe) {
            return new Dynamic<>(JsonOps.INSTANCE, toJson(recipe));
        }

        private static ToolStationRecipe fromJson(JsonObject json) {
            List<Ingredient> inputs = new ArrayList<>();
            if (json.has("inputs")) {
                for (JsonElement element : json.getAsJsonArray("inputs"))
                    inputs.add(RecipeSerialization.readIngredient(element));
            }

            int temperature = json.get("temperature").getAsInt();
            double temperatureRate = json.get("temperature_rate").getAsDouble();

            ItemStack output = RecipeSerialization.readItem(GsonHelper.getAsJsonObject(json, "output"));
            return new ToolStationRecipe(inputs, temperature, temperatureRate, output);
        }

        private static JsonObject toJson(ToolStationRecipe recipe) {
            JsonObject json = new JsonObject();

            json.add("output", RecipeSerialization.saveItem(recipe.output));

            JsonArray inputs = new JsonArray();
            for (Ingredient input : recipe.inputs)
                inputs.add(RecipeSerialization.saveIngredient(input));
            json.add("inputs", inputs);

            json.addProperty("temperature", recipe.temperature);
            json.addProperty("temperature_rate", recipe.temperatureRate);
            return json;
        }

        private static ToolStationRecipe fromNetwork(FriendlyByteBuf buffer) {
            int size = buffer.readInt();
            List<Ingredient> inputs = new ArrayList<>(size);
            for (int i = 0; i < size; i++)
                inputs.add(RecipeSerialization.readIngredient(buffer));
            int temperature = buffer.readInt();
            double temperatureRate = buffer.readDouble();

            ItemStack output = RecipeSerialization.readItem(buffer);
            return new ToolStationRecipe(inputs, temperature, temperatureRate, output);
        }

        private static void toNetwork(FriendlyByteBuf buffer, ToolStationRecipe recipe) {
            buffer.writeInt(recipe.inputs.size());
            for (Ingredient input : recipe.inputs)
                RecipeSerialization.writeIngredient(buffer, input);
            buffer.writeInt(recipe.temperature);
            buffer.writeDouble(recipe.temperatureRate);
            RecipeSerialization.writeItem(buffer, recipe.output);
        }
    }
}
