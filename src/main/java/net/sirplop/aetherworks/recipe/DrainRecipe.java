package net.sirplop.aetherworks.recipe;

import com.google.gson.JsonObject;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.sirplop.aetherworks.AWConfig;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.item.tool.PrismarineShovel;
import net.sirplop.aetherworks.network.MessageFluidSync;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class DrainRecipe implements CraftingRecipe {
    public static final DrainRecipe INSTANCE = new DrainRecipe();
    public static final Serializer SERIALIZER = new Serializer();

    public DrainRecipe() { }


    @Override
    public @NotNull CraftingBookCategory category() {
        return CraftingBookCategory.EQUIPMENT;
    }

    @Override
    public boolean matches(CraftingInput container, Level level) {
        ItemStack shovel = ItemStack.EMPTY;
        for (int i = 0; i < container.size(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                if (stack.getItem() instanceof PrismarineShovel) {
                    if (!shovel.isEmpty())
                        return false; //too many gems
                    shovel = stack;
                } else {
                    return false;
                }
            }
        }
        return !shovel.isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput container, HolderLookup.Provider registryAccess) {
        ItemStack shovel = ItemStack.EMPTY;

        for (int i = 0; i < container.size(); i++) {
            if (!container.getItem(i).isEmpty() && container.getItem(i).getItem() instanceof PrismarineShovel) {
                shovel = container.getItem(i).copyWithCount(1);
                break;
            }
        }
        if (!shovel.isEmpty()) {
            MessageFluidSync.setFluid(new FluidHandlerItemStack(AWRegistry.FLUID_CONTENT_COMPONENT, shovel, AWConfig.PRISMARINE_SHOVEL_CAPACITY.get() * 1000), FluidStack.EMPTY);
            return shovel;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return true;
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.Provider pRegistryAccess) {
        return new ItemStack(AWRegistry.SHOVEL_PRISMARINE.get());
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
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    public static class Serializer implements RecipeSerializer<DrainRecipe> {
        private static final MapCodec<DrainRecipe> CODEC = MapCodec.unit(DrainRecipe.INSTANCE);
        private static final StreamCodec<RegistryFriendlyByteBuf, DrainRecipe> STREAM_CODEC =
                StreamCodec.unit(DrainRecipe.INSTANCE);

        @Override
        public MapCodec<DrainRecipe> codec() { return CODEC; }
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DrainRecipe> streamCodec() { return STREAM_CODEC; }
    }
}
