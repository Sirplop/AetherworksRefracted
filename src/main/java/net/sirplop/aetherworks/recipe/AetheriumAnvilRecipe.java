package net.sirplop.aetherworks.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.*;
import com.rekindled.embers.recipe.RecipeSerialization;
import com.rekindled.embers.util.Misc;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import net.sirplop.aetherworks.util.WeightedList;

import java.util.ArrayList;
import java.util.List;

public class AetheriumAnvilRecipe implements IAetheriumAnvilRecipe {
    public static final Serializer SERIALIZER = new Serializer();

    public final Ingredient input;
    public final int temperatureMin;
    public final int temperatureMax;
    public final int difficulty;
    public final int emberPerHit;
    public final int numberOfHits;

    public final WeightedList<Either<ItemStack, TagKey<Item>>> output;

    public AetheriumAnvilRecipe(Ingredient input, int temperatureMin, int temperatureMax,
                                int difficulty, int emberPerHit, int numberOfHits, WeightedList<Either<ItemStack, TagKey<Item>>> list) {
        this.input = input;
        this.output = list;

        this.temperatureMin = temperatureMin;
        this.temperatureMax = temperatureMax;
        this.difficulty = difficulty;
        this.emberPerHit = emberPerHit;
        this.numberOfHits = numberOfHits;
    }

    @Override
    public ItemStack getOutput(RecipeWrapper context) {
        return getResultItem();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return getResultItem();
    }
    public ItemStack getResultItem() {
        var result = output.choose();
        if (result.left().isPresent())
            return result.left().get().copy();
        return new ItemStack(Misc.getTaggedItem(result.right().get()), 1);
    }

    @Override
    public List<ItemStack> getAllResults() {
        List<ItemStack> ret = new ArrayList<>();
        for (var pair : output.internalList) {
            if (pair.getFirst().right().isPresent()) {
                ret.add(new ItemStack(Misc.getTaggedItem(pair.getFirst().right().get())));
            } else {
                ret.add(pair.getFirst().left().get());
            }
        }
        return ret;
    }

    @Override
    public Ingredient getDisplayInput() {
        return input;
    }

    @Override
    public int getTemperatureMin() {
        return temperatureMin;
    }

    @Override
    public int getTemperatureMax() {
        return temperatureMax;
    }

    @Override
    public int getDifficulty() {
        return difficulty;
    }

    @Override
    public int getEmberPerHit() {
        return emberPerHit;
    }

    @Override
    public int getNumberOfHits() {
        return numberOfHits;
    }

    @Override
    public boolean matches(AetheriumAnvilContext context, Level level) {
        for (int i = 0; i < context.size(); i++) {
            if (input.test(context.getItem(i))) {
                if (context.temperature >= this.temperatureMin &&
                    context.temperature <= this.temperatureMax) {
                        return true;
                }
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(AetheriumAnvilContext context, HolderLookup.Provider registryAccess) {
        for (int i = 0; i < context.size(); i++) {
            if (input.test(context.getItem(i))) {
                context.getItem(i).shrink(1);
                break;
            }
        }
        return this.getOutput(context);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }
    public static class Serializer implements RecipeSerializer<AetheriumAnvilRecipe> {

        private static final MapCodec<AetheriumAnvilRecipe> CODEC =
                MapCodec.assumeMapUnsafe(Codec.PASSTHROUGH.comapFlatMap(
                        Serializer::fromDynamic, Serializer::toDynamic));

        private static final StreamCodec<RegistryFriendlyByteBuf, AetheriumAnvilRecipe> STREAM_CODEC =
                StreamCodec.of(Serializer::toNetwork, Serializer::fromNetwork);

        @Override public MapCodec<AetheriumAnvilRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, AetheriumAnvilRecipe> streamCodec() { return STREAM_CODEC; }

        private static DataResult<AetheriumAnvilRecipe> fromDynamic(Dynamic<?> dynamic) {
            JsonElement element = dynamic.convert(JsonOps.INSTANCE).getValue();
            return element.isJsonObject()
                    ? DataResult.success(fromJson(element.getAsJsonObject()))
                    : DataResult.error(() -> "Expected a recipe object");
        }

        private static Dynamic<?> toDynamic(AetheriumAnvilRecipe recipe) {
            return new Dynamic<>(JsonOps.INSTANCE, toJson(recipe));
        }

        private static AetheriumAnvilRecipe fromJson(JsonObject json) {
            Ingredient input = json.has("input")
                    ? RecipeSerialization.readIngredient(json.get("input"))
                    : Ingredient.EMPTY;

            int temperatureMin = json.get("temperatureMin").getAsInt();
            int temperatureMax = json.get("temperatureMax").getAsInt();
            int difficulty = json.get("difficulty").getAsInt();
            int emberPerHit = json.get("emberPerHit").getAsInt();
            int numberOfHits = json.get("numberOfHits").getAsInt();

            WeightedList<Either<ItemStack, TagKey<Item>>> result = new WeightedList<>();
            for (JsonElement element : GsonHelper.getAsJsonArray(json, "result")) {
                JsonObject stackObj = element.getAsJsonObject();
                double chance = stackObj.getAsJsonPrimitive("chance").getAsDouble();
                if (stackObj.has("tag"))
                    result.add(Either.right(ItemTags.create(
                            ResourceLocation.parse(GsonHelper.getAsString(stackObj, "tag")))), chance);
                else
                    result.add(Either.left(RecipeSerialization.readItem(stackObj.get("item"))), chance);
            }
            return new AetheriumAnvilRecipe(input, temperatureMin, temperatureMax,
                    difficulty, emberPerHit, numberOfHits, result);
        }

        private static JsonObject toJson(AetheriumAnvilRecipe recipe) {
            JsonObject json = new JsonObject();

            JsonArray outputJson = new JsonArray();
            for (Pair<Either<ItemStack, TagKey<Item>>, Double> pair : recipe.output.internalList) {
                JsonObject entry = new JsonObject();
                if (pair.getFirst().right().isPresent())
                    entry.addProperty("tag", pair.getFirst().right().get().location().toString());
                else
                    entry.add("item", RecipeSerialization.saveItem(pair.getFirst().left().get()));
                entry.addProperty("chance", pair.getSecond());
                outputJson.add(entry);
            }
            json.add("result", outputJson);

            if (!recipe.input.isEmpty())
                json.add("input", RecipeSerialization.saveIngredient(recipe.input));

            json.addProperty("temperatureMin", recipe.temperatureMin);
            json.addProperty("temperatureMax", recipe.temperatureMax);
            json.addProperty("difficulty", recipe.difficulty);
            json.addProperty("emberPerHit", recipe.emberPerHit);
            json.addProperty("numberOfHits", recipe.numberOfHits);
            return json;
        }

        private static AetheriumAnvilRecipe fromNetwork(FriendlyByteBuf buffer) {
            Ingredient input = RecipeSerialization.readIngredient(buffer);
            int temperatureMin = buffer.readInt();
            int temperatureMax = buffer.readInt();
            int difficulty = buffer.readInt();
            int emberPerHit = buffer.readInt();
            int numberOfHits = buffer.readInt();

            int size = buffer.readInt();
            WeightedList<Either<ItemStack, TagKey<Item>>> result = new WeightedList<>();
            for (int i = 0; i < size; i++) {
                if (buffer.readBoolean())
                    result.add(Either.right(ItemTags.create(buffer.readResourceLocation())), buffer.readDouble());
                else
                    result.add(Either.left(RecipeSerialization.readItem(buffer)), buffer.readDouble());
            }
            return new AetheriumAnvilRecipe(input, temperatureMin, temperatureMax,
                    difficulty, emberPerHit, numberOfHits, result);
        }

        private static void toNetwork(FriendlyByteBuf buffer, AetheriumAnvilRecipe recipe) {
            RecipeSerialization.writeIngredient(buffer, recipe.input);
            buffer.writeInt(recipe.temperatureMin);
            buffer.writeInt(recipe.temperatureMax);
            buffer.writeInt(recipe.difficulty);
            buffer.writeInt(recipe.emberPerHit);
            buffer.writeInt(recipe.numberOfHits);
            buffer.writeInt(recipe.output.internalList.size());

            for (Pair<Either<ItemStack, TagKey<Item>>, Double> stack : recipe.output.internalList) {
                if (stack.getFirst().right().isPresent()) {
                    buffer.writeBoolean(true);
                    buffer.writeResourceLocation(stack.getFirst().right().get().location());
                } else {
                    buffer.writeBoolean(false);
                    RecipeSerialization.writeItem(buffer, stack.getFirst().left().get());
                }
                buffer.writeDouble(stack.getSecond());
            }
        }
    }
}