package net.sirplop.aetherworks.compat.jei;

import com.mojang.datafixers.util.Either;
import com.rekindled.embers.datagen.EmbersFluidTags;
import com.rekindled.embers.util.FluidAmounts;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.neoforge.NeoForgeTypes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

public class IngotRichTooltipCallback implements IRecipeSlotRichTooltipCallback {
    public static IngotRichTooltipCallback INSTANCE = new IngotRichTooltipCallback();

    public IngotRichTooltipCallback() {
    }

    @Override
    public void onRichTooltip(IRecipeSlotView recipeSlotView, ITooltipBuilder tooltip) {
        FluidStack fluid = recipeSlotView.getDisplayedIngredient(NeoForgeTypes.FLUID_STACK).orElse(FluidStack.EMPTY);
        if (!fluid.getFluid().defaultFluidState().is(EmbersFluidTags.INGOT_TOOLTIP) || fluid.getAmount() < FluidAmounts.nuggetValue())
            return;

        List<Either<FormattedText, TooltipComponent>> lines = new ArrayList<>(tooltip.getLines());
        int index = -1;
        for (int i = 0; i < lines.size(); i++) {
            var left = lines.get(i).left();
            if (left.isPresent() && left.get() instanceof Component line
                    && line.getContents() instanceof TranslatableContents translatable
                    && translatable.getKey().equals("jei.tooltip.liquid.amount")) {
                index = i;
                break;
            }
        }
        if (index == -1)
            return;

        lines.add(index + 1, Either.left(FluidAmounts.getIngotTooltip(fluid.getAmount()).setStyle(Style.EMPTY.withColor(ChatFormatting.GRAY))));
        tooltip.clear();
        for (var line : lines)
            line.ifLeft(tooltip::add).ifRight(tooltip::add);
    }
}
