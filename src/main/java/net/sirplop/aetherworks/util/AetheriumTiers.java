package net.sirplop.aetherworks.util;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;
import net.sirplop.aetherworks.datagen.AWBlockTags;
import net.sirplop.aetherworks.datagen.AWItemTags;

public class AetheriumTiers {
    public static final Tier AETHERIUM = new SimpleTier(
            AWBlockTags.NEEDS_AETHERIUM_TOOL, 3841, 9.5f, 2f, 18,
            () -> Ingredient.of(AWItemTags.AETHERIUM_INGOT));
}
