package net.sirplop.aetherworks.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import net.sirplop.aetherworks.AWRegistry;

import java.util.List;

public interface IAetheriumAnvilRecipe extends Recipe<AetheriumAnvilContext> {

    public ItemStack getOutput(RecipeWrapper context);

    @Override
    public default ItemStack getToastSymbol() {
        return new ItemStack(AWRegistry.FORGE_ANVIL.get());
    }

    @Override
    public default RecipeType<?> getType() {
        return AWRegistry.AETHERIUM_ANVIL.get();
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries);

    public List<ItemStack> getAllResults();

    public Ingredient getDisplayInput();

    public int getTemperatureMin();
    public int getTemperatureMax();
    public int getDifficulty();
    public int getEmberPerHit();
    public int getNumberOfHits();

    @Override
    @Deprecated
    public default boolean canCraftInDimensions(int width, int height) {
        return true;
    }
}
