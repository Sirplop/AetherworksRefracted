package net.sirplop.aetherworks.recipe;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.sirplop.aetherworks.util.WeightedList;

public class AetheriumAnvilRecipeBuilder {
    public ResourceLocation id;
    public Ingredient input = Ingredient.EMPTY;
    public int temperatureMin;
    public int temperatureMax;
    public int difficulty;
    public int emberPerHit;
    public int numberOfHits;
    public WeightedList<Either<ItemStack, TagKey<Item>>> output;

    public static AetheriumAnvilRecipeBuilder create(ItemStack input) {
        AetheriumAnvilRecipeBuilder builder = new AetheriumAnvilRecipeBuilder();
        builder.output = new WeightedList<>();
        builder.input = Ingredient.of(input);
        builder.id = BuiltInRegistries.ITEM.getKey(input.getItem());
        return builder;
    }
    public static AetheriumAnvilRecipeBuilder create(ItemLike item) {
        return create(new ItemStack(item));
    }
    public static AetheriumAnvilRecipeBuilder create(TagKey<Item> tag) {
        AetheriumAnvilRecipeBuilder builder = new AetheriumAnvilRecipeBuilder();
        builder.input = Ingredient.of(tag);
        builder.id = tag.location();
        return builder;
    }
    public AetheriumAnvilRecipeBuilder id(ResourceLocation id) {
        this.id = id;
        return this;
    }

    public AetheriumAnvilRecipeBuilder domain(String domain) {
        this.id = ResourceLocation.fromNamespaceAndPath(domain, this.id.getPath());
        return this;
    }

    public AetheriumAnvilRecipeBuilder id(String domain, String id) {
        this.id = ResourceLocation.fromNamespaceAndPath(domain, id);
        return this;
    }
    public AetheriumAnvilRecipeBuilder folder(String folder) {
        this.id = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), folder + "/" + id.getPath());
        return this;
    }

    public AetheriumAnvilRecipeBuilder temperatureRange(int min, int max) {
        this.temperatureMin = min;
        this.temperatureMax = max;
        return this;
    }
    public AetheriumAnvilRecipeBuilder hitInfo(int numberOfHits, int emberPerHit) {
        this.numberOfHits = numberOfHits;
        this.emberPerHit = emberPerHit;
        return this;
    }
    public AetheriumAnvilRecipeBuilder difficulty(int difficulty) {
        this.difficulty = difficulty;
        return this;
    }

    public AetheriumAnvilRecipeBuilder result(ItemStack stack, double chance) {
        this.output.add(Either.left(stack), chance);
        return this;
    }
    public AetheriumAnvilRecipeBuilder result(ItemLike item, double chance) {
        this.output.add(Either.left(new ItemStack(item)), chance);
        return this;
    }
    public AetheriumAnvilRecipeBuilder result(TagKey<Item> tag, double chance) {
        this.output.add(Either.right(tag), chance);
        return this;
    }

    public AetheriumAnvilRecipe build() {
        return new AetheriumAnvilRecipe(input, temperatureMin, temperatureMax, difficulty, emberPerHit, numberOfHits, output);
    }

    public void save(RecipeOutput consumer) {
        consumer.accept(id, build(), null);
    }
}
