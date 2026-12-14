package net.sirplop.aetherworks.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.item.PotionGemItem;
import org.jetbrains.annotations.NotNull;

public class PotionGemImbueRecipe implements CraftingRecipe {

    public static final PotionGemImbueRecipe INSTANCE = new PotionGemImbueRecipe();
    public static final Serializer SERIALIZER = new Serializer();

    public PotionGemImbueRecipe() { }

    @Override
    public boolean matches(CraftingInput container, @NotNull Level level) {
        ItemStack gem = ItemStack.EMPTY;
        ItemStack potion = ItemStack.EMPTY;
        for (int i = 0; i < container.size(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.getItem() instanceof PotionGemItem) {
                    if (!gem.isEmpty())
                        return false; //too many gems
                    gem = stack;
                } else if (stack.getItem() instanceof PotionItem) {
                    if (!potion.isEmpty())
                        return false; //too many potions
                    potion = stack;
                } else {
                    return false;
                }
            }
        }
        return !gem.isEmpty() && !potion.isEmpty();
    }

    @Override
    public @NotNull ItemStack assemble(CraftingInput container, @NotNull HolderLookup.Provider registryAccess) {
        ItemStack gem = ItemStack.EMPTY;

        for (int i = 0; i < container.size(); i++) {
            if (!container.getItem(i).isEmpty() && container.getItem(i).getItem() instanceof PotionGemItem) {
                gem = container.getItem(i).copyWithCount(1);
            }
        }
        if (!gem.isEmpty()) {
            for (int i = 0; i < container.size(); i++) {
                ItemStack stack = container.getItem(i);
                if (!stack.isEmpty() && stack.getItem() instanceof PotionItem) {
                    ((PotionGemItem)gem.getItem()).setEffects(stack, gem);
                }
            }
            return gem;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public @NotNull NonNullList<ItemStack> getRemainingItems(CraftingInput container) {
        NonNullList<ItemStack> bottles = NonNullList.withSize(container.size(), ItemStack.EMPTY);
        for (int i = 0; i < container.size(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof PotionItem potion) {
                bottles.set(i, new ItemStack(Items.GLASS_BOTTLE.asItem(), 1));
                break;
            }
        }
        return bottles;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public @NotNull ItemStack getResultItem(@NotNull HolderLookup.Provider registryAccess) {
        return new ItemStack(AWRegistry.AETHER_CROWN.get());
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public @NotNull CraftingBookCategory category() {
        return CraftingBookCategory.EQUIPMENT;
    }

    public static class Serializer implements RecipeSerializer<PotionGemImbueRecipe> {
        private static final MapCodec<PotionGemImbueRecipe> CODEC = MapCodec.unit(PotionGemImbueRecipe.INSTANCE);
        private static final StreamCodec<RegistryFriendlyByteBuf, PotionGemImbueRecipe> STREAM_CODEC =
                StreamCodec.unit(PotionGemImbueRecipe.INSTANCE);

        @Override
        public MapCodec<PotionGemImbueRecipe> codec() { return CODEC; }
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, PotionGemImbueRecipe> streamCodec() { return STREAM_CODEC; }
    }
}
