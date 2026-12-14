package net.sirplop.aetherworks.recipe;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import com.rekindled.embers.recipe.FluidIngredient;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

public class MetalFormerRecipeBuilder {

    public ResourceLocation id;
    public Ingredient input = Ingredient.EMPTY;
    public FluidIngredient fluid = FluidIngredient.EMPTY;
    public int temperature = 0;
    public int craftTime = 300;
    public Either<ItemStack, MetalFormerRecipe.TagAmount> output;
    public boolean matchExactly = false;

    public static MetalFormerRecipeBuilder create(ItemStack itemStack) {
        MetalFormerRecipeBuilder builder = new MetalFormerRecipeBuilder();
        builder.output = Either.left(itemStack);
        builder.id = BuiltInRegistries.ITEM.getKey(itemStack.getItem());
        return builder;
    }
    public static MetalFormerRecipeBuilder create(Item item) {
        return create(new ItemStack(item));
    }
    public static MetalFormerRecipeBuilder create(TagKey<Item> tag, int amount) {
        MetalFormerRecipeBuilder builder = new MetalFormerRecipeBuilder();
        builder.output = Either.right(new MetalFormerRecipe.TagAmount(tag, amount));
        builder.id = tag.location();
        return builder;
    }

    public static MetalFormerRecipeBuilder create(TagKey<Item> tag) {
        return create(tag, 1);
    }
    public MetalFormerRecipeBuilder id(ResourceLocation id) {
        this.id = id;
        return this;
    }

    public MetalFormerRecipeBuilder domain(String domain) {
        this.id = ResourceLocation.fromNamespaceAndPath(domain, this.id.getPath());
        return this;
    }

    public MetalFormerRecipeBuilder id(String domain, String id) {
        this.id = ResourceLocation.fromNamespaceAndPath(domain, id);
        return this;
    }

    public MetalFormerRecipeBuilder folder(String folder) {
        this.id = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), folder + "/" + id.getPath());
        return this;
    }

    public MetalFormerRecipeBuilder input(Ingredient input) {
        this.input = input;
        return this;
    }

    public MetalFormerRecipeBuilder input(ItemLike... input) {
        input(Ingredient.of(input));
        return this;
    }

    public MetalFormerRecipeBuilder input(TagKey<Item> tag) {
        input(Ingredient.of(tag));
        return this;
    }

    public MetalFormerRecipeBuilder mustMatchExactly() {
        matchExactly = true;
        return this;
    }

    public MetalFormerRecipeBuilder fluid(FluidIngredient fluid) {
        this.fluid = fluid;
        return this;
    }

    public MetalFormerRecipeBuilder fluid(Fluid fluid, int amount) {
        fluid(FluidIngredient.of(fluid, amount));
        return this;
    }

    public MetalFormerRecipeBuilder fluid(FluidStack stack) {
        fluid(FluidIngredient.of(stack));
        return this;
    }

    public MetalFormerRecipeBuilder fluid(TagKey<Fluid> fluid, int amount) {
        fluid(FluidIngredient.of(fluid, amount));
        return this;
    }

    public MetalFormerRecipeBuilder fluid(FluidIngredient... ingredients) {
        fluid(FluidIngredient.of(ingredients));
        return this;
    }

    public MetalFormerRecipeBuilder temperature(int temperature) {
        this.temperature = temperature;
        return this;
    }
    public MetalFormerRecipeBuilder craftTime(int craftTime) {
        this.craftTime = craftTime;
        return this;
    }
    public MetalFormerRecipe build() {
        return new MetalFormerRecipe(input, fluid, temperature, craftTime, output, matchExactly);
    }

    public void save(RecipeOutput consumer) {
        consumer.accept(id, build(), null);
    }
}
