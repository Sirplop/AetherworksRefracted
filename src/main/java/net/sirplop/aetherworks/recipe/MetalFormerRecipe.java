package net.sirplop.aetherworks.recipe;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.*;
import com.rekindled.embers.recipe.FluidIngredient;
import com.rekindled.embers.recipe.RecipeSerialization;
import com.rekindled.embers.util.Misc;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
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
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

import javax.annotation.Nullable;

public class MetalFormerRecipe implements IMetalFormerRecipe{
    public static final Serializer SERIALIZER = new Serializer();

    public final Ingredient input;
    public final FluidIngredient fluid;
    public final int temperature;
    public final int craftTime;
    public final boolean matchExactly;

    public final Either<ItemStack, TagAmount> output;

    public MetalFormerRecipe(Ingredient input, FluidIngredient fluid, int temperature, int craftTime, TagAmount output,  boolean matchExactly) {
        this(input, fluid, temperature, craftTime, Either.right(output), matchExactly);
    }
    public MetalFormerRecipe(Ingredient input, FluidIngredient fluid, int temperature, int craftTime, ItemStack output, boolean matchExactly) {
        this(input, fluid, temperature, craftTime, Either.left(output), matchExactly);
    }
    public MetalFormerRecipe(Ingredient input, FluidIngredient fluid, int temperature, int craftTime, Either<ItemStack, TagAmount> output,  boolean matchExactly) {
        this.input = input;
        this.fluid = fluid;
        this.temperature = temperature;
        this.craftTime = craftTime;
        this.output = output;
        this.matchExactly = matchExactly;
    }

    @Override
    public boolean matches(MetalFormerContext context, Level pLevel) {
        if (context.temperature >= this.temperature && input.test(context.getItem(0))
                && (!matchExactly || ItemStack.isSameItemSameComponents(input.getItems()[0], context.getItem(0)))) {
            return fluid.test(context.fluids.getFluidInTank(0));
        }
        return false;
    }

    @Override
    public ItemStack getOutput(RecipeWrapper context) {
        return getResultItem();
    }

    @Override
    public ItemStack assemble(MetalFormerContext context, HolderLookup.Provider registry) {
        for (int i = 0; i < context.size(); i++) {
            if (input.test(context.getItem(i))) {
                context.getItem(i).shrink(1);
                break;
            }
        }
        for (FluidStack stack : fluid.getFluids()) {
            if (fluid.test(context.fluids.drain(stack, IFluidHandler.FluidAction.SIMULATE))) {
                context.fluids.drain(stack, IFluidHandler.FluidAction.EXECUTE);
                break;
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
        if (output.left().isPresent())
            return output.left().get().copy();
        return new ItemStack(Misc.getTaggedItem(output.right().get().tag), output.right().get().amount);
    }
    @Override
    public FluidIngredient getDisplayInputFluid() {
        return fluid;
    }

    @Override
    public Ingredient getDisplayInput() {
        return input;
    }

    @Override
    public int getTemperature() {
        return temperature;
    }
    @Override
    public int getCraftTime() {
        return craftTime;
    }

    public static class TagAmount {
        public TagKey<Item> tag;
        public int amount;

        public TagAmount(TagKey<Item> tag, int amount) {
            this.tag = tag;
            this.amount = amount;
        }
    }
    public static class Serializer implements RecipeSerializer<MetalFormerRecipe> {

        private static final MapCodec<MetalFormerRecipe> CODEC =
                MapCodec.assumeMapUnsafe(Codec.PASSTHROUGH.comapFlatMap(
                        Serializer::fromDynamic, Serializer::toDynamic));

        private static final StreamCodec<RegistryFriendlyByteBuf, MetalFormerRecipe> STREAM_CODEC =
                StreamCodec.of(Serializer::toNetwork, Serializer::fromNetwork);

        @Override
        public MapCodec<MetalFormerRecipe> codec() { return CODEC; }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, MetalFormerRecipe> streamCodec() { return STREAM_CODEC; }

        private static DataResult<MetalFormerRecipe> fromDynamic(Dynamic<?> dynamic) {
            JsonElement element = dynamic.convert(JsonOps.INSTANCE).getValue();
            return element.isJsonObject()
                    ? DataResult.success(fromJson(element.getAsJsonObject()))
                    : DataResult.error(() -> "Expected a recipe object");
        }

        private static Dynamic<?> toDynamic(MetalFormerRecipe recipe) {
            return new Dynamic<>(JsonOps.INSTANCE, toJson(recipe));
        }

        private static MetalFormerRecipe fromJson(JsonObject json) {
            Ingredient input = Ingredient.EMPTY;
            FluidIngredient fluid = FluidIngredient.EMPTY;
            if (json.has("input"))
                input = RecipeSerialization.readIngredient(json.get("input"));
            if (json.has("fluid"))
                fluid = FluidIngredient.deserialize(json, "fluid");

            int temperature = json.get("temperature").getAsInt();
            int craftTime = json.get("craft_time").getAsInt();
            boolean matchExactly = GsonHelper.getAsBoolean(json, "match_exactly", false);

            JsonObject outputJson = GsonHelper.getAsJsonObject(json, "output");
            if (outputJson.has("tag")) {
                TagAmount output = new TagAmount(
                        ItemTags.create(ResourceLocation.parse(GsonHelper.getAsString(outputJson, "tag"))),
                        GsonHelper.getAsInt(outputJson, "count", 1));
                return new MetalFormerRecipe(input, fluid, temperature, craftTime, output, matchExactly);
            }
            return new MetalFormerRecipe(input, fluid, temperature, craftTime,
                    RecipeSerialization.readItem(outputJson), matchExactly);
        }

        private static JsonObject toJson(MetalFormerRecipe recipe) {
            JsonObject json = new JsonObject();

            JsonObject outputJson;
            if (recipe.output.right().isPresent()) {
                outputJson = new JsonObject();
                outputJson.addProperty("tag", recipe.output.right().get().tag.location().toString());
                outputJson.addProperty("count", recipe.output.right().get().amount);
            } else {
                outputJson = RecipeSerialization.saveItem(recipe.output.left().get()).getAsJsonObject();
            }
            json.add("output", outputJson);

            if (!recipe.input.isEmpty())
                json.add("input", RecipeSerialization.saveIngredient(recipe.input));
            if (recipe.fluid != FluidIngredient.EMPTY)
                json.add("fluid", recipe.fluid.serialize());
            json.addProperty("temperature", recipe.temperature);
            json.addProperty("craft_time", recipe.craftTime);
            json.addProperty("match_exactly", recipe.matchExactly);
            return json;
        }

        private static MetalFormerRecipe fromNetwork(FriendlyByteBuf buffer) {
            boolean matchExactly = buffer.readBoolean();
            Ingredient input = RecipeSerialization.readIngredient(buffer);
            FluidIngredient fluid = FluidIngredient.read(buffer);
            int temperature = buffer.readInt();
            int craftTime = buffer.readInt();
            if (buffer.readBoolean()) {
                TagAmount output = new TagAmount(ItemTags.create(buffer.readResourceLocation()), buffer.readInt());
                return new MetalFormerRecipe(input, fluid, temperature, craftTime, output, matchExactly);
            }
            return new MetalFormerRecipe(input, fluid, temperature, craftTime,
                    RecipeSerialization.readItem(buffer), matchExactly);
        }

        private static void toNetwork(FriendlyByteBuf buffer, MetalFormerRecipe recipe) {
            buffer.writeBoolean(recipe.matchExactly);
            RecipeSerialization.writeIngredient(buffer, recipe.input);
            recipe.fluid.write(buffer);
            buffer.writeInt(recipe.temperature);
            buffer.writeInt(recipe.craftTime);
            if (recipe.output.right().isPresent()) {
                buffer.writeBoolean(true);
                buffer.writeResourceLocation(recipe.output.right().get().tag.location());
                buffer.writeInt(recipe.output.right().get().amount);
            } else {
                buffer.writeBoolean(false);
                RecipeSerialization.writeItem(buffer, recipe.output.left().get());
            }
        }
    }
}
