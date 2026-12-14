package net.sirplop.aetherworks.datagen;

import com.rekindled.embers.RegistryManager;
import com.rekindled.embers.api.augment.IAugment;
import com.rekindled.embers.datagen.EmbersFluidTags;
import com.rekindled.embers.datagen.EmbersItemTags;

import com.rekindled.embers.recipe.*;
import com.rekindled.embers.util.FluidOutput;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.*;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.Aetherworks;
import net.sirplop.aetherworks.compat.curios.CuriosCompat;
import net.sirplop.aetherworks.item.PotionGemItem;
import net.sirplop.aetherworks.recipe.*;
import net.sirplop.aetherworks.util.Utils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import com.google.common.hash.Hashing;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.data.CachedOutput;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class AWRecipes extends RecipeProvider implements IConditionBuilder {

    //Embers Reignited doesn't expose its builders, and its codecs are old and decode-only, so we do it the reeeeally stupid way.
    private final Map<ResourceLocation, JsonObject> rawJsons = new LinkedHashMap<>();
    private static final Gson RAW_GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    @Override
    protected CompletableFuture<?> run(CachedOutput output, HolderLookup.Provider registries) {
        return super.run(output, registries).thenCompose(v -> CompletableFuture.allOf(
                rawJsons.entrySet().stream()
                        .map(e -> saveRaw(output, e.getValue(), this.recipePathProvider.json(e.getKey())))
                        .toArray(CompletableFuture[]::new)));
    }

    private static CompletableFuture<?> saveRaw(CachedOutput output, JsonObject json, Path path) {
        return CompletableFuture.runAsync(() -> {
            try {
                String s = RAW_GSON.toJson(json);
                output.writeIfNeeded(path, s.getBytes(StandardCharsets.UTF_8), Hashing.sha1().hashUnencodedChars(s));
            } catch (IOException e) {
                Aetherworks.LOGGER.error("Couldn't save recipe file {}", path, e);
            }
        });
    }


    public static String metalFormerFolder = "metal_former";
    public static String anvilFolder = "aetherium_anvil";
    public static String toolStationFolder = "tool_station";

    //embers reignited does not ship with recipe datagen for some reason, so we make do.
    public static String dawnstoneAnvilFolder = "dawnstone_anvil";
    public static String stampingFolder = "stamping";
    public static String mixingFolder = "mixing";
    public static String meltingFolder = "melting";
    public static String alchemyFolder = "alchemy";

    public static final int NUGGET_AMOUNT = 10;
    public static final int INGOT_AMOUNT = NUGGET_AMOUNT * 9;
    public static final int BLOCK_AMOUNT = INGOT_AMOUNT * 9;

    public AWRecipes(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> registries) {
        super(pOutput, registries);
    }

    @Override
    protected void buildRecipes(@NotNull RecipeOutput output) {
        //dawnstone anvil
        Ingredient projectileWeapons = CompoundIngredient.of(Ingredient.of(EmbersItemTags.AUGMENTABLE_PROJECTILE_WEAPONS),
                AugmentIngredient.of(Ingredient.of(EmbersItemTags.AUGMENTABLE_TOOLS), RegistryManager.CASTER_ORB_AUGMENT));
        augment(output, AWRegistry.TUNING_CYLINDER_AUGMENT, HeatIngredient.of(Ingredient.of(EmbersItemTags.AUGMENTABLE_TOOLS)), AWRegistry.TUNING_CYLINDER.get());
        augment(output, AWRegistry.VOLANT_CALCIFIER_AUGMENT, HeatIngredient.of(projectileWeapons), AWRegistry.VOLANT_CALCIFIER.get());
        augment(output, AWRegistry.AGRARIAN_LINERS_AUGMENT, HeatIngredient.of(Ingredient.of(EmbersItemTags.AUGMENTABLE_BOOTS)), AWRegistry.AGRARIAN_LINERS.get());
        augment(output, AWRegistry.AETHERIAL_PLATING_AUGMENT, HeatIngredient.of(Ingredient.of(EmbersItemTags.AUGMENTABLE_ARMORS)), AWRegistry.AETHERIAL_PLATING.get());

        //metal former
        MetalFormerRecipeBuilder.create(AWRegistry.INGOT_AETHER.get()).domain(Aetherworks.MODID).folder(metalFormerFolder).temperature(2100).craftTime(200).fluid(new FluidStack(AWRegistry.AETHERIUM_GAS.FLUID.get(), INGOT_AMOUNT)).input(Ingredient.of(EmbersItemTags.DAWNSTONE_INGOT)).save(output);
        MetalFormerRecipeBuilder.create(AWRegistry.GEM_AETHER.get()).domain(Aetherworks.MODID).folder(metalFormerFolder).temperature(2600).craftTime(300).fluid(new FluidStack(AWRegistry.AETHERIUM_GAS.FLUID.get(), INGOT_AMOUNT * 4)).input(Ingredient.of(Items.DIAMOND)).save(output);
        MetalFormerRecipeBuilder.create(AWRegistry.GEM_AETHER.get()).id(Aetherworks.MODID, "gem_aether_alt").folder(metalFormerFolder).temperature(2800).craftTime(300).fluid(new FluidStack(AWRegistry.AETHERIUM_GAS.FLUID.get(), INGOT_AMOUNT * 4)).input(Ingredient.of(Items.EMERALD)).save(output);
        MetalFormerRecipeBuilder.create(AWRegistry.PLATE_AETHER.get()).domain(Aetherworks.MODID).folder(metalFormerFolder).temperature(2400).craftTime(250).fluid(new FluidStack(AWRegistry.AETHERIUM_GAS.FLUID.get(), INGOT_AMOUNT * 2)).input(Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE)).save(output);

        ItemStack moonfireGemStack = new ItemStack(AWRegistry.POTION_GEM.get());
        PotionGemItem.setEffectsForRecipe(List.of(new MobEffectInstance(AWRegistry.EFFECT_MOONFIRE, 200, 0, true, true)), moonfireGemStack, Utils.AETHERIUM_PROJECTILE_COLOR.getRGB());
        MetalFormerRecipeBuilder.create(moonfireGemStack).id(Aetherworks.MODID, "moongaze_gem").folder(metalFormerFolder).temperature(2400).craftTime(600).fluid(new FluidStack(AWRegistry.AETHERIUM_GAS.FLUID.get(), BLOCK_AMOUNT)).input(Ingredient.of(AWRegistry.POTION_GEM.get())).mustMatchExactly().save(output);

        MetalFormerRecipeBuilder.create(AWRegistry.GLASS_AETHERIUM.get().asItem()).domain(Aetherworks.MODID).folder(metalFormerFolder).temperature(2550).craftTime(30).fluid(new FluidStack(AWRegistry.AETHERIUM_GAS.FLUID.get(), NUGGET_AMOUNT)).input(Ingredient.of(Blocks.GLASS)).save(output);

        //aetherium anvil
        AetheriumAnvilRecipeBuilder.create(AWRegistry.TOOL_ROD_CRUDE.get()).id(AWRegistry.TOOL_ROD.getId()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(2100, 3000).difficulty(2).hitInfo(15, 50).result(AWRegistry.TOOL_ROD.get(), 1).save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.PICKAXE_HEAD_CRUDE.get()).id(AWRegistry.PICKAXE_HEAD.getId()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(2400, 2900).difficulty(4).hitInfo(25, 60).result(AWRegistry.PICKAXE_HEAD.get(), 1).save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.AXE_HEAD_CRUDE.get()).id(AWRegistry.AXE_HEAD.getId()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(2400, 2900).difficulty(4).hitInfo(25, 60).result(AWRegistry.AXE_HEAD.get(), 1).save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.SHOVEL_HEAD_CRUDE.get()).id(AWRegistry.SHOVEL_HEAD.getId()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(2400, 2900).difficulty(4).hitInfo(25, 60).result(AWRegistry.SHOVEL_HEAD.get(), 1).save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.HOE_HEAD_CRUDE.get()).id(AWRegistry.HOE_HEAD.getId()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(2400, 2900).difficulty(4).hitInfo(25, 60).result(AWRegistry.HOE_HEAD.get(), 1).save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.CROSSBOW_FRAME_CRUDE.get()).id(AWRegistry.CROSSBOW_FRAME.getId()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(2600, 3000).difficulty(5).hitInfo(35, 70).result(AWRegistry.CROSSBOW_FRAME.get(), 1).save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.CROSSBOW_LIMBS_CRUDE.get()).id(AWRegistry.CROSSBOW_LIMBS.getId()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(2600, 3000).difficulty(5).hitInfo(35, 70).result(AWRegistry.CROSSBOW_LIMBS.get(), 1).save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.AETHER_CROWN_CRUDE.get()).id(AWRegistry.AETHER_CROWN_MUNDANE.getId()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(2500, 2900).difficulty(6).hitInfo(30, 80).result(AWRegistry.AETHER_CROWN_MUNDANE.get(), 1).save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.SHIELD_CORE_CRUDE.get()).id(AWRegistry.SHIELD_CORE.getId()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(2200, 2500).difficulty(5).hitInfo(25, 90).result(AWRegistry.SHIELD_CORE.get(), 1).save(output);

        AetheriumAnvilRecipeBuilder.create(AWRegistry.GEODE_BASIC.get()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(700, 2100).difficulty(1).hitInfo(1, 10)
                .result(Items.STONE, 10)
                .result(Items.CALCITE, 10)
                .result(Items.TUFF, 10)
                .result(Items.ANDESITE, 10)
                .result(Items.DIORITE, 10)
                .result(Items.GRANITE, 10)
                .result(AWRegistry.SUEVITE.get(), 10)
                .result(AWRegistry.AETHER_SHARD.get(), 5)
                .result(Items.COAL, 5)
                .result(Items.AMETHYST_SHARD, 5)
                .result(Items.RAW_IRON, 5)
                .result(Items.RAW_COPPER, 5)
                .result(Items.RAW_GOLD, 5)
                .result(RegistryManager.RAW_LEAD.get(), 5)
                .result(RegistryManager.RAW_SILVER.get(), 5)
                .result(Items.MOSS_BLOCK, 5)
                .result(Items.EMERALD, 0.5)
                .result(Items.DIAMOND, 0.5)
                .result(Items.BUDDING_AMETHYST, 0.25)
                .save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.GEODE_DEEP.get()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(700, 2100).difficulty(1).hitInfo(1, 10)
                .result(RegistryManager.EMBER_CRYSTAL.get(), 10)
                .result(RegistryManager.EMBER_SHARD.get(), 10)
                .result(RegistryManager.EMBER_GRIT.get(), 10)
                .result(Items.DEEPSLATE, 10)
                .result(Items.SCULK, 7.5)
                .result(Items.DRIPSTONE_BLOCK, 7.5)
                .result(AWRegistry.AETHER_SHARD.get(), 5)
                .result(new ItemStack(Items.LAPIS_LAZULI, 4), 5)
                .result(Items.POINTED_DRIPSTONE, 5)
                .result(new ItemStack(Items.REDSTONE, 4), 5)
                .result(Items.RAW_IRON, 5)
                .result(Items.RAW_COPPER, 5)
                .result(Items.RAW_GOLD, 5)
                .result(RegistryManager.RAW_LEAD.get(), 5)
                .result(RegistryManager.RAW_SILVER.get(), 5)
                .result(Items.DIAMOND, 1.5)
                .result(Items.ECHO_SHARD, 0.5)
                .save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.GEODE_HOT.get()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(700, 2100).difficulty(1).hitInfo(1, 10)
                .result(RegistryManager.RAW_LEAD.get(), 10)
                .result(RegistryManager.RAW_SILVER.get(), 10)
                .result(Items.SAND, 10)
                .result(Items.RED_SAND, 10)
                .result(Items.CLAY, 10)
                .result(Items.GRANITE, 10)
                .result(new ItemStack(Items.REDSTONE, 4), 7.5)
                .result(AWRegistry.AETHER_SHARD.get(), 5)
                .result(Items.RAW_GOLD_BLOCK, 5)
                .result(AWRegistry.AETHERIUM_SHARD_BLOCK.get(), 1)
                .save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.GEODE_COLD.get()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(700, 2100).difficulty(1).hitInfo(1, 10)
                .result(Items.RAW_GOLD, 10)
                .result(RegistryManager.RAW_SILVER.get(), 10)
                .result(Items.ICE, 10)
                .result(Items.PACKED_ICE, 10)
                .result(Items.SNOW_BLOCK, 10)
                .result(Items.DIORITE, 10)
                .result(AWRegistry.AETHER_SHARD.get(), 5)
                .result(Items.RAW_IRON_BLOCK, 5)
                .result(Items.BLUE_ICE, 5)
                .result(Items.EMERALD, 3)
                .result(AWRegistry.AETHERIUM_SHARD_BLOCK.get(), 1)
                .save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.GEODE_OCEAN.get()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(700, 2100).difficulty(1).hitInfo(1, 10)
                .result(Items.PRISMARINE_SHARD, 10)
                .result(Items.PRISMARINE_CRYSTALS, 10)
                .result(Items.RAW_IRON, 10)
                .result(Items.RAW_COPPER, 10)
                .result(Items.CLAY, 10)
                .result(Items.ANDESITE, 10)
                .result(Items.MUD, 10)
                .result(AWRegistry.AETHER_SHARD.get(), 5)
                .result(RegistryManager.RAW_LEAD_BLOCK.get(), 5)
                .result(Items.PRISMARINE, 5)
                .result(Items.SEA_LANTERN, 5)
                .result(Items.WET_SPONGE, 5)
                .result(Items.NAUTILUS_SHELL, 5)
                .result(Items.HEART_OF_THE_SEA, 1)
                .result(Items.SNIFFER_EGG, 1)
                .result(AWRegistry.AETHERIUM_SHARD_BLOCK.get(), 1)
                .save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.GEODE_MAGIC.get()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(700, 2100).difficulty(1).hitInfo(1, 10)
                .result(RegistryManager.RAW_LEAD.get(), 10)
                .result(Items.RAW_IRON, 10)
                .result(AWRegistry.AETHER_SHARD.get(), 5)
                .result(new ItemStack(AWRegistry.AETHER_SHARD.get(), 2), 2.5)
                .result(new ItemStack(AWRegistry.AETHER_SHARD.get(), 3), 2.5)
                .result(RegistryManager.RAW_SILVER_BLOCK.get(), 5)
                .result(new ItemStack(RegistryManager.DAWNSTONE_NUGGET.get(), 2), 5)
                .result(new ItemStack(RegistryManager.DAWNSTONE_NUGGET.get(), 3), 5)
                .result(new ItemStack(RegistryManager.DAWNSTONE_NUGGET.get(), 4), 5)
                .result(AWRegistry.AETHERIUM_SHARD_BLOCK.get(), 1)
                .save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.GEODE_NETHER.get()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(700, 2100).difficulty(1).hitInfo(1, 10)
                .result(Items.NETHERRACK, 10)
                .result(Items.BASALT, 10)
                .result(Items.BLACKSTONE, 10)
                .result(new ItemStack(Items.GOLD_NUGGET, 4), 2.5)
                .result(new ItemStack(Items.GOLD_NUGGET, 3), 2.5)
                .result(new ItemStack(Items.GOLD_NUGGET, 2), 2.5)
                .result(Items.GOLD_NUGGET, 2.5)
                .result(new ItemStack(Items.QUARTZ, 3), 2.5)
                .result(new ItemStack(Items.QUARTZ, 2), 5)
                .result(Items.QUARTZ, 2.5)
                .result(new ItemStack(Items.GLOWSTONE_DUST, 2), 5)
                .result(Items.GLOWSTONE_DUST, 5)
                .result(Items.BLAZE_POWDER, 10)
                .result(Items.SOUL_SOIL, 5)
                .result(Items.SOUL_SAND, 5)
                .result(Items.GILDED_BLACKSTONE, 5)
                .result(Items.MAGMA_BLOCK, 5)
                .result(Items.OBSIDIAN, 5)
                .result(Items.GLOWSTONE, 5)
                .result(Items.ANCIENT_DEBRIS, 0.33)
                .save(output);
        AetheriumAnvilRecipeBuilder.create(AWRegistry.GEODE_END.get()).domain(Aetherworks.MODID).folder(anvilFolder).temperatureRange(700, 2100).difficulty(1).hitInfo(1, 10)
                .result(Items.END_STONE, 10)
                .result(Items.OBSIDIAN, 10)
                .result(Items.CHORUS_FRUIT, 10)
                .result(Items.ENDER_PEARL, 10)
                .result(Items.CRYING_OBSIDIAN, 5)
                .result(Items.SHULKER_SHELL, 5)
                .result(Items.CHORUS_FLOWER, 2.5)
                .save(output);

        //tool forge
        ToolStationRecipeBuilder.create(AWRegistry.PICKAXE_AETHER.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2800).temperatureRate(10).input(null, Ingredient.of(AWRegistry.PICKAXE_HEAD_AETHER.get()), Ingredient.of(AWRegistry.AETHER_PEARL.get()), Ingredient.of(AWRegistry.TOOL_ROD_INFUSED.get()), null).save(output);
        ToolStationRecipeBuilder.create(AWRegistry.PICKAXE_EMBER.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2800).temperatureRate(10).input(null, Ingredient.of(AWRegistry.PICKAXE_HEAD_EMBER.get()), Ingredient.of(AWRegistry.AETHER_PEARL.get()), Ingredient.of(AWRegistry.TOOL_ROD_INFUSED.get()), null).save(output);
        ToolStationRecipeBuilder.create(AWRegistry.AXE_ENDER.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2800).temperatureRate(10).input(null, Ingredient.of(AWRegistry.AXE_HEAD_ENDER.get()), Ingredient.of(AWRegistry.AETHER_PEARL.get()), Ingredient.of(AWRegistry.TOOL_ROD_INFUSED.get()), null).save(output);
        ToolStationRecipeBuilder.create(AWRegistry.AXE_SCULK.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2800).temperatureRate(10).input(null, Ingredient.of(AWRegistry.AXE_HEAD_SCULK.get()), Ingredient.of(AWRegistry.AETHER_PEARL.get()), Ingredient.of(AWRegistry.TOOL_ROD_INFUSED.get()), null).save(output);
        ToolStationRecipeBuilder.create(AWRegistry.SHOVEL_PRISMARINE.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2800).temperatureRate(10).input(null, Ingredient.of(AWRegistry.SHOVEL_HEAD_PRISMARINE.get()), Ingredient.of(AWRegistry.AETHER_PEARL.get()), Ingredient.of(AWRegistry.TOOL_ROD_INFUSED.get()), null).save(output);
        ToolStationRecipeBuilder.create(AWRegistry.SHOVEL_SLIME.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2800).temperatureRate(10).input(null, Ingredient.of(AWRegistry.SHOVEL_HEAD_SLIME.get()), Ingredient.of(AWRegistry.AETHER_PEARL.get()), Ingredient.of(AWRegistry.TOOL_ROD_INFUSED.get()), null).save(output);
        ToolStationRecipeBuilder.create(AWRegistry.HOE_AMETHYST.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2800).temperatureRate(10).input(null, Ingredient.of(AWRegistry.HOE_HEAD_AMETHYST.get()), Ingredient.of(AWRegistry.AETHER_PEARL.get()), Ingredient.of(AWRegistry.TOOL_ROD_INFUSED.get()), null).save(output);
        ToolStationRecipeBuilder.create(AWRegistry.HOE_HONEY.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2800).temperatureRate(10).input(null, Ingredient.of(AWRegistry.HOE_HEAD_HONEY.get()), Ingredient.of(AWRegistry.AETHER_PEARL.get()), Ingredient.of(AWRegistry.TOOL_ROD_INFUSED.get()), null).save(output);
        ToolStationRecipeBuilder.create(AWRegistry.CROSSBOW_QUARTZ.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2900).temperatureRate(5).input(Ingredient.of(AWRegistry.CROSSBOW_LIMBS_QUARTZ.get()), Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE), Ingredient.of(AWRegistry.AETHER_PEARL.get()), Ingredient.of(Items.LEVER), Ingredient.of(AWRegistry.CROSSBOW_FRAME_INFUSED.get())).save(output);
        ToolStationRecipeBuilder.create(AWRegistry.CROSSBOW_MAGMA.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2900).temperatureRate(5).input(Ingredient.of(AWRegistry.CROSSBOW_LIMBS_MAGMA.get()), Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE), Ingredient.of(AWRegistry.AETHER_PEARL.get()), Ingredient.of(Items.LEVER), Ingredient.of(AWRegistry.CROSSBOW_FRAME_INFUSED.get())).save(output);
        ToolStationRecipeBuilder.create(AWRegistry.AETHER_SHIELD.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2850).temperatureRate(10).input(Ingredient.of(AWRegistry.AETHERIUM_LENS.get()), Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE), Ingredient.of(AWRegistry.AETHER_PEARL.get()), Ingredient.of(AWRegistry.SHIELD_CORE_INFUSED.get()), Ingredient.of(AWRegistry.AETHERIUM_LENS.get())).save(output);

        ToolStationRecipeBuilder.create(AWRegistry.AETHER_EMBER_JAR.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2500).temperatureRate(15).input(Ingredient.of(AWRegistry.AETHER_SHARD.get()), Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE), Ingredient.of(RegistryManager.EMBER_JAR.get()), Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE), Ingredient.of(AWRegistry.AETHER_SHARD.get())).save(output);
        ToolStationRecipeBuilder.create(AWRegistry.AETHER_EMBER_CARTRIDGE.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2500).temperatureRate(15).input(Ingredient.of(AWRegistry.AETHER_SHARD.get()), Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE), Ingredient.of(RegistryManager.EMBER_CARTRIDGE.get()), Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE), Ingredient.of(AWRegistry.AETHER_SHARD.get())).save(output);
        ToolStationRecipeBuilder.create(CuriosCompat.AETHER_EMBER_BULB.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2500).temperatureRate(15).input(Ingredient.of(AWRegistry.AETHER_SHARD.get()), Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE), Ingredient.of(com.rekindled.embers.compat.curios.CuriosCompat.EMBER_BULB.get()), Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE), Ingredient.of(AWRegistry.AETHER_SHARD.get()))
                .save(output.withConditions(new ModLoadedCondition("curios")));

        ToolStationRecipeBuilder.create(AWRegistry.LEXICON.get()).domain(Aetherworks.MODID).folder(toolStationFolder).temperature(2700).temperatureRate(30).input(Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE), Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE), Ingredient.of(AWRegistry.AETHER_PEARL.get()), Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE), Ingredient.of(EmbersItemTags.DAWNSTONE_PLATE)).save(output);

        //stamping
        stamping(output, AWRegistry.AETHER_SHARD.get(), RegistryManager.FLAT_STAMP.get(),
                FluidIngredient.of(AWRegistry.AETHERIUM_GAS_IMPURE.FLUID.get(), NUGGET_AMOUNT));
        stamping(output, AWRegistry.FOCUS_CRYSTAL.get(), RegistryManager.FLAT_STAMP.get(), AWRegistry.GEM_AETHER.get(),
                FluidIngredient.of(AWRegistry.ALCHEMIC_PRECURSOR.FLUID.get(), INGOT_AMOUNT));
        stamping(output, AWRegistry.AETHER_ASPECTUS.get(), RegistryManager.INGOT_STAMP.get(), RegistryManager.EMBER_SHARD.get(),
                FluidIngredient.of(AWRegistry.AETHERIUM_GAS.FLUID.get(), INGOT_AMOUNT));

        //mixing
        mixing(output, new FluidStack(AWRegistry.ALCHEMIC_PRECURSOR.FLUID.get(), NUGGET_AMOUNT),
                FluidIngredient.of(EmbersFluidTags.MOLTEN_GOLD, ceilToInt(NUGGET_AMOUNT * 0.4)),
                FluidIngredient.of(EmbersFluidTags.MOLTEN_LEAD, ceilToInt(NUGGET_AMOUNT * 0.4)),
                FluidIngredient.of(RegistryManager.DWARVEN_OIL.FLUID.get(), ceilToInt(NUGGET_AMOUNT * 0.2)));
        mixing(output, new FluidStack(AWRegistry.AETHERIUM_GAS.FLUID.get(), ceilToInt(NUGGET_AMOUNT * 0.3)),
                FluidIngredient.of(AWRegistry.AETHERIUM_GAS_IMPURE.FLUID.get(), ceilToInt(NUGGET_AMOUNT * 0.4)),
                FluidIngredient.of(AWRegistry.ALCHEMIC_PRECURSOR.FLUID.get(), ceilToInt(NUGGET_AMOUNT * 0.3)));

        //melting
        melting(output, AWRegistry.AETHER_SHARD.get(), new FluidStack(AWRegistry.AETHERIUM_GAS_IMPURE.FLUID.get(), NUGGET_AMOUNT));
        melting(output, AWRegistry.AETHERIUM_SHARD_BLOCK.get().asItem(), new FluidStack(AWRegistry.AETHERIUM_GAS_IMPURE.FLUID.get(), INGOT_AMOUNT));

        //special recipes
        generic(output, "crown_socket", PotionGemSocketRecipe.INSTANCE);
        generic(output, "crown_unsocket", PotionGemUnsocketRecipe.INSTANCE);
        generic(output, "potion_gem_imbue", PotionGemImbueRecipe.INSTANCE);
        generic(output, "drain_prismarine_shovel", DrainRecipe.INSTANCE);
        generic(output, "fill_aetherium_lexicon", LexiconRecipe.INSTANCE);

        //alchemy
        alchemy(output, AWRegistry.AETHER_AMALGAM.get(), RegistryManager.EMBER_CRYSTAL_CLUSTER.get(),
                List.of(EmbersItemTags.COPPER_ASPECTUS, EmbersItemTags.SILVER_ASPECTUS),
                AWRegistry.AETHER_SHARD.get(), AWRegistry.AETHER_SHARD.get(), AWRegistry.AETHER_SHARD.get(), AWRegistry.AETHER_SHARD.get(), AWRegistry.AETHER_SHARD.get());
        alchemy(output, AWRegistry.AETHER_PEARL.get(), AWRegistry.GEM_AETHER.get(),
                List.of(EmbersItemTags.SILVER_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS, EmbersItemTags.DAWNSTONE_ASPECTUS),
                AWRegistry.AETHER_AMALGAM.get(), AWRegistry.GEM_AETHER.get(), AWRegistry.AETHER_AMALGAM.get(), AWRegistry.AETHER_AMALGAM.get(), AWRegistry.GEM_AETHER.get());
        alchemy(output, AWRegistry.SEETHING_AETHERIUM.FLUID_BUCKET.get(), AWRegistry.AETHERIUM_GAS.FLUID_BUCKET.get(),
                List.of(EmbersItemTags.LEAD_ASPECTUS, EmbersItemTags.IRON_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS),
                RegistryManager.ALCHEMICAL_WASTE.get(), RegistryManager.ALCHEMICAL_WASTE.get(), RegistryManager.ALCHEMICAL_WASTE.get(), Items.GHAST_TEAR, Items.GHAST_TEAR, Items.GHAST_TEAR);
        alchemy(output, AWRegistry.AETHERIAL_PLATING.get(), AWRegistry.PLATE_AETHER.get(),
                List.of(EmbersItemTags.SILVER_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS, EmbersItemTags.LEAD_ASPECTUS),
                RegistryManager.ASHEN_FABRIC.get(), RegistryManager.ASHEN_FABRIC.get(), RegistryManager.ASHEN_FABRIC.get(), RegistryManager.ADHESIVE.get(), AWRegistry.AETHER_AMALGAM.get());


        alchemy(output, AWRegistry.TOOL_ROD_INFUSED.get(), AWRegistry.TOOL_ROD.get(),
                List.of(EmbersItemTags.COPPER_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS),
                RegistryManager.EMBER_GRIT.get(), RegistryManager.ASH.get(), RegistryManager.EMBER_GRIT.get(), RegistryManager.ASH.get());
        alchemy(output, AWRegistry.CROSSBOW_FRAME_INFUSED.get(), AWRegistry.CROSSBOW_FRAME.get(),
                List.of(EmbersItemTags.DAWNSTONE_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS),
                AWRegistry.SUEVITE.get(), AWRegistry.SUEVITE.get(), AWRegistry.SUEVITE.get(), RegistryManager.FOCAL_LENS.get(), AWRegistry.SUEVITE.get());

        alchemy(output, AWRegistry.PICKAXE_HEAD_AETHER.get(), AWRegistry.PICKAXE_HEAD.get(),
                List.of(EmbersItemTags.SILVER_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS, EmbersItemTags.COPPER_ASPECTUS),
                AWRegistry.AETHER_AMALGAM.get(), AWRegistry.AETHER_AMALGAM.get(), AWRegistry.AETHER_SHARD.get(), AWRegistry.AETHER_SHARD.get());
        alchemy(output, AWRegistry.PICKAXE_HEAD_EMBER.get(), AWRegistry.PICKAXE_HEAD.get(),
                List.of(EmbersItemTags.SILVER_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS, EmbersItemTags.COPPER_ASPECTUS),
                RegistryManager.EMBER_CRYSTAL_CLUSTER.get(), RegistryManager.EMBER_CRYSTAL_CLUSTER.get(), RegistryManager.EMBER_CRYSTAL.get(), RegistryManager.EMBER_CRYSTAL.get());
        alchemy(output, AWRegistry.AXE_HEAD_ENDER.get(), AWRegistry.AXE_HEAD.get(),
                List.of(EmbersItemTags.SILVER_ASPECTUS, EmbersItemTags.LEAD_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS),
                Ingredient.of(Tags.Items.OBSIDIANS), Ingredient.of(Tags.Items.OBSIDIANS), Items.ENDER_EYE, Items.ENDER_EYE);
        alchemy(output, AWRegistry.AXE_HEAD_SCULK.get(), AWRegistry.AXE_HEAD.get(),
                List.of(EmbersItemTags.SILVER_ASPECTUS, EmbersItemTags.LEAD_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS),
                Items.SCULK_SENSOR, Items.SCULK_SENSOR, Items.SCULK, Items.SCULK);
        alchemy(output, AWRegistry.SHOVEL_HEAD_SLIME.get(), AWRegistry.SHOVEL_HEAD.get(),
                List.of(EmbersItemTags.SILVER_ASPECTUS, EmbersItemTags.IRON_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS),
                Items.SLIME_BLOCK, Items.SLIME_BLOCK, Items.MAGMA_CREAM, Items.MAGMA_CREAM);
        alchemy(output, AWRegistry.SHOVEL_HEAD_PRISMARINE.get(), AWRegistry.SHOVEL_HEAD.get(),
                List.of(EmbersItemTags.SILVER_ASPECTUS, EmbersItemTags.IRON_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS),
                Items.PRISMARINE_SHARD, Items.PRISMARINE_SHARD, Items.PRISMARINE_CRYSTALS, Items.PRISMARINE_CRYSTALS);
        alchemy(output, AWRegistry.HOE_HEAD_AMETHYST.get(), AWRegistry.HOE_HEAD.get(),
                List.of(EmbersItemTags.LEAD_ASPECTUS, EmbersItemTags.DAWNSTONE_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS),
                Items.AMETHYST_CLUSTER, Items.AMETHYST_CLUSTER, Items.AMETHYST_BLOCK, Items.AMETHYST_BLOCK);
        alchemy(output, AWRegistry.HOE_HEAD_HONEY.get(), AWRegistry.HOE_HEAD.get(),
                List.of(EmbersItemTags.LEAD_ASPECTUS, EmbersItemTags.DAWNSTONE_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS),
                Items.HONEY_BLOCK, Items.HONEY_BLOCK, Items.HONEYCOMB_BLOCK, Items.HONEYCOMB_BLOCK);


        alchemy(output, AWRegistry.CROSSBOW_LIMBS_MAGMA.get(), AWRegistry.CROSSBOW_LIMBS.get(),
                List.of(EmbersItemTags.SILVER_ASPECTUS, EmbersItemTags.DAWNSTONE_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS),
                Ingredient.of(Tags.Items.NETHERRACKS), Ingredient.of(Tags.Items.NETHERRACKS), Items.MAGMA_BLOCK, Items.MAGMA_BLOCK);
        alchemy(output, AWRegistry.CROSSBOW_LIMBS_QUARTZ.get(), AWRegistry.CROSSBOW_LIMBS.get(),
                List.of(EmbersItemTags.SILVER_ASPECTUS, EmbersItemTags.DAWNSTONE_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS),
                Ingredient.of(Tags.Items.GEMS_QUARTZ), Ingredient.of(Tags.Items.GEMS_QUARTZ), Items.QUARTZ_BLOCK, Items.QUARTZ_BLOCK);
        alchemy(output, AWRegistry.AETHER_CROWN.get(), AWRegistry.AETHER_CROWN_MUNDANE.get(),
                List.of(EmbersItemTags.SILVER_ASPECTUS, EmbersItemTags.IRON_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS, EmbersItemTags.DAWNSTONE_ASPECTUS),
                AWRegistry.AETHER_AMALGAM.get(), AWRegistry.AETHER_AMALGAM.get(), AWRegistry.AETHER_PEARL.get(), RegistryManager.ELDRITCH_INSIGNIA.get(), AWRegistry.AETHER_AMALGAM.get());
        alchemy(output, AWRegistry.SHIELD_CORE_INFUSED.get(), AWRegistry.SHIELD_CORE.get(),
                List.of(EmbersItemTags.SILVER_ASPECTUS, EmbersItemTags.LEAD_ASPECTUS, AWItemTags.AETHERIUM_ASPECTUS),
                RegistryManager.DAWNSTONE_ASPECTUS.get(), RegistryManager.DAWNSTONE_ASPECTUS.get(), AWRegistry.FOCUS_CRYSTAL.get(), AWRegistry.FOCUS_CRYSTAL.get());

        //deco
        decoRecipes(AWRegistry.SUEVITE_COBBLE_DECO, output);
        decoRecipes(AWRegistry.SUEVITE_BRICKS_DECO, output);
        decoRecipes(AWRegistry.SUEVITE_BIG_TILE_DECO, output);
        decoRecipes(AWRegistry.SUEVITE_SMALL_BRICKS_DECO, output);
        decoRecipes(AWRegistry.SUEVITE_SMALL_TILE_DECO, output);

        //normal smelting
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(AWRegistry.SUEVITE_COBBLE.get()), RecipeCategory.MISC, AWRegistry.SUEVITE.get(), 0.1F, 200)
                .unlockedBy("has_suevite_cobble", has(AWRegistry.SUEVITE_COBBLE.get())).save(output, getResource("smooth_suevite"));

        //shaped crafting
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, AWRegistry.SUEVITE_BRICKS.get(), 4)
                .pattern("XX")
                .pattern("XX")
                .define('X', AWRegistry.SUEVITE.get())
                .unlockedBy("has_suevite", has(AWRegistry.SUEVITE.get()))
                .save(output, getResource("suevite_bricks"));

        blockCycle(output, RecipeCategory.BUILDING_BLOCKS, "has_suevite", has(AWRegistry.SUEVITE.get()), AWRegistry.SUEVITE_BRICKS, AWRegistry.SUEVITE_SMALL_BRICKS, AWRegistry.SUEVITE_BIG_TILE, AWRegistry.SUEVITE_SMALL_TILE);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.AETHERIUM_LENS.get())
                .pattern(" P ")
                .pattern("PSP")
                .pattern(" P ")
                .define('P', EmbersItemTags.DAWNSTONE_PLATE)
                .define('S', AWRegistry.AETHER_AMALGAM.get())
                .unlockedBy("has_aether_shard", has(AWRegistry.AETHER_SHARD.get()))
                .save(output, getResource("aetherium_lens"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.TOOL_ROD_CRUDE.get())
                .pattern("  X")
                .pattern(" X ")
                .pattern("X  ")
                .define('X', AWRegistry.INGOT_AETHER.get())
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("tool_rod_crude"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.PICKAXE_HEAD_CRUDE.get())
                .pattern("XGX")
                .define('X', AWRegistry.INGOT_AETHER.get())
                .define('G', AWRegistry.GEM_AETHER.get())
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("pick_head_crude"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.AXE_HEAD_CRUDE.get())
                .pattern("GX")
                .pattern("X ")
                .define('X', AWRegistry.INGOT_AETHER.get())
                .define('G', AWRegistry.GEM_AETHER.get())
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("axe_head_crude"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.SHOVEL_HEAD_CRUDE.get())
                .pattern("G")
                .pattern("P")
                .define('P', AWRegistry.PLATE_AETHER.get())
                .define('G', AWRegistry.GEM_AETHER.get())
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("shovel_head_crude"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.HOE_HEAD_CRUDE.get())
                .pattern(" XG")
                .pattern("X  ")
                .define('X', AWRegistry.INGOT_AETHER.get())
                .define('G', AWRegistry.GEM_AETHER.get())
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("hoe_head_crude"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.CROSSBOW_FRAME_CRUDE.get())
                .pattern("G  ")
                .pattern(" XP")
                .pattern("  G")
                .define('X', AWRegistry.INGOT_AETHER.get())
                .define('G', AWRegistry.GEM_AETHER.get())
                .define('P', AWRegistry.PLATE_AETHER.get())
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("crossbow_frame_crude"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.CROSSBOW_LIMBS_CRUDE.get())
                .pattern(" PX")
                .pattern("PG ")
                .pattern("X  ")
                .define('X', AWRegistry.INGOT_AETHER.get())
                .define('G', AWRegistry.GEM_AETHER.get())
                .define('P', AWRegistry.PLATE_AETHER.get())
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("crossbow_limbs_crude"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.AETHER_CROWN_CRUDE.get())
                .pattern("   ")
                .pattern("PGP")
                .pattern("X X")
                .define('X', AWRegistry.INGOT_AETHER.get())
                .define('G', AWRegistry.GEM_AETHER.get())
                .define('P', AWRegistry.PLATE_AETHER.get())
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("aether_crown_crude"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.SHIELD_CORE_CRUDE.get())
                .pattern("III")
                .pattern("IDI")
                .pattern(" I ")
                .define('I', AWRegistry.INGOT_AETHER.get())
                .define('D', AWRegistry.GEM_AETHER.get())
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("aether_shield_crude"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.CONTROL_MATRIX.get())
                .pattern("DFD")
                .pattern("DID")
                .pattern("AAA")
                .define('D', EmbersItemTags.DAWNSTONE_INGOT)
                .define('F', AWRegistry.FOCUS_CRYSTAL.get())
                .define('I', RegistryManager.INTELLIGENT_APPARATUS.get())
                .define('A', RegistryManager.ARCHAIC_BRICK.get())
                .unlockedBy("has_aether_shard", has(AWRegistry.AETHER_SHARD.get()))
                .save(output, getResource("control_matrix_block"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.MOONLIGHT_AMPLIFIER.get())
                .pattern("DLD")
                .pattern("DPL")
                .pattern("AAA")
                .define('D', EmbersItemTags.DAWNSTONE_INGOT)
                .define('L', AWRegistry.AETHERIUM_LENS.get())
                .define('P', Tags.Items.GLASS_PANES)
                .define('A', RegistryManager.ARCHAIC_BRICK.get())
                .unlockedBy("has_aether_shard", has(AWRegistry.AETHER_SHARD.get()))
                .save(output, getResource("moonlight_amp_block"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.PRISM_SUPPORT.get())
                .pattern("C C")
                .pattern("C C")
                .pattern("C C")
                .define('C', RegistryManager.CAMINITE_BRICKS_DECO.wallItem.get())
                .unlockedBy("has_aether_shard", has(AWRegistry.AETHER_SHARD.get()))
                .save(output, getResource("prism_support_block"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.PRISM.get())
                .pattern("DLD")
                .pattern("LCL")
                .pattern("DLD")
                .define('D', EmbersItemTags.DAWNSTONE_INGOT)
                .define('L', AWRegistry.AETHERIUM_LENS.get())
                .define('C', RegistryManager.ARCHAIC_CIRCUIT.get())
                .unlockedBy("has_aether_shard", has(AWRegistry.AETHER_SHARD.get()))
                .save(output, getResource("prism_block"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.AETHER_FORGE.get())
                .pattern("BWB")
                .pattern("BBB")
                .pattern("PCP")
                .define('B', EmbersItemTags.DAWNSTONE_BLOCK)
                .define('C', RegistryManager.CAMINITE_BRICKS.get())
                .define('W', RegistryManager.WILDFIRE_CORE.get())
                .define('P', Blocks.COPPER_BLOCK)
                .unlockedBy("has_wildfire_core", has(RegistryManager.WILDFIRE_CORE.get()))
                .save(output, getResource("aether_forge_block"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.FORGE_HEATER.get())
                .pattern(" S ")
                .pattern("HVH")
                .pattern("PCP")
                .define('V', RegistryManager.FLUID_VESSEL_ITEM.get())
                .define('H', RegistryManager.SUPERHEATER.get())
                .define('S', RegistryManager.WILDFIRE_CORE.get())
                .define('P', EmbersItemTags.DAWNSTONE_PLATE)
                .define('C', EmbersItemTags.COPPER_PLATE)
                .unlockedBy("has_ember_cluster", has(RegistryManager.EMBER_CRYSTAL_CLUSTER.get()))
                .save(output, getResource("forge_heater_block"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.FORGE_COOLER.get())
                .pattern(" S ")
                .pattern("HVH")
                .pattern("PCP")
                .define('V', RegistryManager.FLUID_VESSEL_ITEM.get())
                .define('H', EmbersItemTags.SILVER_PLATE)
                .define('S', RegistryManager.WILDFIRE_CORE.get())
                .define('P', EmbersItemTags.DAWNSTONE_PLATE)
                .define('C', RegistryManager.ARCHAIC_CIRCUIT.get())
                .unlockedBy("has_ember_cluster", has(RegistryManager.EMBER_CRYSTAL_CLUSTER.get()))
                .save(output, getResource("forge_cooler_block"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.FORGE_VENT.get())
                .pattern("PIP")
                .pattern("CBC")
                .pattern("PCP")
                .define('I', EmbersItemTags.IRON_PLATE)
                .define('C', EmbersItemTags.COPPER_PLATE)
                .define('B', Items.IRON_BARS)
                .define('P', EmbersItemTags.DAWNSTONE_PLATE)
                .unlockedBy("has_ember_cluster", has(RegistryManager.EMBER_CRYSTAL_CLUSTER.get()))
                .save(output, getResource("forge_vent_block"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.FORGE_METAL_FORMER.get())
                .pattern("BAB")
                .pattern("PPP")
                .define('A', RegistryManager.ASH.get())
                .define('B', RegistryManager.CAMINITE_BRICK.get())
                .define('P', RegistryManager.CAMINITE_PLATE.get())
                .unlockedBy("has_ember_cluster", has(RegistryManager.EMBER_CRYSTAL_CLUSTER.get()))
                .save(output, getResource("metal_former_block"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.FORGE_ANVIL.get())
                .pattern("PPP")
                .pattern("XDX")
                .define('X', AWRegistry.INGOT_AETHER.get())
                .define('P', AWRegistry.PLATE_AETHER.get())
                .define('D', EmbersItemTags.DAWNSTONE_BLOCK)
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("aetherium_anvil_block"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.FORGE_TOOL_STATION.get())
                .pattern("PDP")
                .pattern("SSS")
                .define('D', AWRegistry.GEM_AETHER.get())
                .define('P', EmbersItemTags.DAWNSTONE_PLATE)
                .define('S', EmbersItemTags.SILVER_BLOCK)
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("aetherium_tool_station"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.HEAT_DIAL.get())
                .pattern("B")
                .pattern("P")
                .define('B', Items.PAPER)
                .define('P', EmbersItemTags.DAWNSTONE_PLATE)
                .unlockedBy("has_ember_cluster", has(RegistryManager.EMBER_CRYSTAL_CLUSTER.get()))
                .save(output, getResource("heat_dial_block"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.LEXICON_RECEPTACLE.get())
                .pattern(" A ")
                .pattern("SCS")
                .pattern("BPB")
                .define('A', AWRegistry.PLATE_AETHER.get())
                .define('S', EmbersItemTags.SILVER_PLATE)
                .define('C', RegistryManager.ARCHAIC_CIRCUIT.get())
                .define('B', RegistryManager.CAMINITE_BRICKS.get())
                .define('P', RegistryManager.ITEM_PIPE.get())
                .unlockedBy("has_lexicon", has(AWRegistry.LEXICON.get()))
                .save(output, getResource("lexicon_receptacle"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.TUNING_CYLINDER.get())
                .pattern(" SP")
                .pattern("SLS")
                .pattern("PS ")
                .define('P', EmbersItemTags.DAWNSTONE_PLATE)
                .define('S', AWRegistry.AETHER_SHARD.get())
                .define('L', EmbersItemTags.SILVER_PLATE)
                .unlockedBy("has_aether_shard", has(AWRegistry.AETHER_SHARD.get()))
                .save(output, getResource("tuning_cylinder"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.VOLANT_CALCIFIER.get())
                .pattern("CIC")
                .pattern("CEC")
                .pattern("PAP")
                .define('I', RegistryManager.ISOLATED_MATERIA.get())
                .define('C', RegistryManager.CAMINITE_BLEND.get())
                .define('P', EmbersItemTags.DAWNSTONE_PLATE)
                .define('E', RegistryManager.EMBER_CRYSTAL.get())
                .define('A', RegistryManager.ARCHAIC_CIRCUIT.get())
                .unlockedBy("has_dawnstone", has(EmbersItemTags.DAWNSTONE_INGOT))
                .save(output, getResource("volant_calcifier"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.AGRARIAN_LINERS.get())
                .pattern("L L")
                .pattern("H H")
                .pattern("A A")
                .define('L', Items.LEATHER)
                .define('H', Items.HAY_BLOCK)
                .define('A', RegistryManager.ASHEN_FABRIC.get())
                .unlockedBy("has_fabric", has(RegistryManager.ASHEN_FABRIC.get()))
                .save(output, getResource("agrarian_liners"));
        ShapedRecipeBuilder.shaped(RecipeCategory.BREWING, AWRegistry.POTION_GEM.get())
                .pattern(" X ")
                .pattern("GIG")
                .pattern(" X ")
                .define('G', AWRegistry.GEM_AETHER.get())
                .define('X', AWRegistry.INGOT_AETHER.get())
                .define('I', RegistryManager.INFLICTOR_GEM.get())
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("potion_gem"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, AWRegistry.AETHERIOMETER.get())
                .pattern(" IC")
                .pattern("IGM")
                .pattern(" IC")
                .define('G', RegistryManager.ATMOSPHERIC_GAUGE_ITEM.get())
                .define('M', RegistryManager.EMBER_JAR.get())
                .define('I', Items.IRON_INGOT)
                .define('C', Items.COPPER_INGOT)
                .unlockedBy("has_redstone", has(itemTag("forge", "dusts/redstone")))
                .save(output, getResource("aetheriometer"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.AETHERIUM_BLOCK.get())
                .pattern("XXX")
                .pattern("XXX")
                .pattern("XXX")
                .define('X', AWRegistry.INGOT_AETHER.get())
                .unlockedBy("has_aether_ingot", has(AWRegistry.INGOT_AETHER.get()))
                .save(output, getResource("aetherium_ingot_to_block"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AWRegistry.INGOT_AETHER.get(), 9)
                .requires(AWRegistry.AETHERIUM_BLOCK.get())
                .unlockedBy("has_block", has(AWRegistry.AETHERIUM_BLOCK.get()))
                .save(output, getResource("aetherium_block_to_ingot"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AWRegistry.AETHERIUM_SHARD_BLOCK.get())
                .pattern("XXX")
                .pattern("XXX")
                .pattern("XXX")
                .define('X', AWRegistry.AETHER_SHARD.get())
                .unlockedBy("has_aether_shard", has(AWRegistry.AETHER_SHARD.get()))
                .save(output, getResource("aether_shard_to_block"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AWRegistry.AETHER_SHARD.get(), 9)
                .requires(AWRegistry.AETHERIUM_SHARD_BLOCK.get())
                .unlockedBy("has_block", has(AWRegistry.AETHERIUM_SHARD_BLOCK.get()))
                .save(output, getResource("raw_aetherium_block_to_shards"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AWRegistry.GLASS_AETHERIUM_BORDERLESS.get(), 1)
                .requires(AWRegistry.GLASS_AETHERIUM.get())
                .unlockedBy("has_glass", has(AWRegistry.GLASS_AETHERIUM.get()))
                .save(output, getResource("aether_glass_to_borderless"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AWRegistry.GLASS_AETHERIUM.get(), 1)
                .requires(AWRegistry.GLASS_AETHERIUM_BORDERLESS.get())
                .unlockedBy("has_glass", has(AWRegistry.GLASS_AETHERIUM.get()))
                .save(output, getResource("aether_glass_to_bordered"));
    }

    //stand-ins for Embers' datagen recipe builders, which are not shipped in the jar

    private void augment(RecipeOutput output, IAugment augment, Ingredient tool, ItemLike input) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "embers:tool_augment");
        json.addProperty("augment", augment.getName().toString());
        json.add("input", ingredientJson(Ingredient.of(input)));
        json.add("tool", ingredientJson(tool));
        rawJsons.put(getResource(dawnstoneAnvilFolder + "/" + augment.getName().getPath()), json);
    }

    private void stamping(RecipeOutput output, ItemLike result, ItemLike stamp, FluidIngredient fluid) {
        stamping(output, result, stamp, null, fluid);
    }

    private void stamping(RecipeOutput output, ItemLike result, ItemLike stamp, @Nullable ItemLike input, FluidIngredient fluid) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "embers:stamping");
        if (input != null)
            json.add("input", ingredientJson(Ingredient.of(input)));
        json.add("fluid", fluid.serialize());
        json.add("output", itemJson(result));
        json.add("stamp", ingredientJson(Ingredient.of(stamp)));
        rawJsons.put(getResource(stampingFolder + "/" + BuiltInRegistries.ITEM.getKey(result.asItem()).getPath()), json);
    }

    private void mixing(RecipeOutput output, FluidStack result, FluidIngredient... inputs) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "embers:mixing");
        JsonArray inputList = new JsonArray();
        for (FluidIngredient fluid : inputs)
            inputList.add(fluid.serialize());
        json.add("inputs", inputList);
        json.add("output", fluidJson(result));
        rawJsons.put(getResource(mixingFolder + "/" + BuiltInRegistries.FLUID.getKey(result.getFluid()).getPath()), json);
    }

    private void melting(RecipeOutput output, ItemLike input, FluidStack result) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "embers:melting");
        json.add("input", ingredientJson(Ingredient.of(input)));
        json.add("output", fluidJson(result));
        rawJsons.put(getResource(meltingFolder + "/" + BuiltInRegistries.ITEM.getKey(input.asItem()).getPath()), json);
    }

    private static void generic(RecipeOutput output, String name, Recipe<?> recipe) {
        output.accept(getResource(name), recipe, null);
    }

    private void alchemy(RecipeOutput output, ItemLike result, ItemLike tablet, List<TagKey<Item>> aspects, Object... inputs) {
        JsonObject json = new JsonObject();
        json.addProperty("type", "embers:alchemy");
        JsonArray aspectList = new JsonArray();
        for (TagKey<Item> aspect : aspects) {
            JsonObject tag = new JsonObject();
            tag.addProperty("tag", aspect.location().toString());
            aspectList.add(tag);
        }
        json.add("aspects", aspectList);
        JsonArray inputList = new JsonArray();
        for (Object input : inputs)
            inputList.add(ingredientJson(toIngredient(input)));
        json.add("inputs", inputList);
        json.add("output", itemJson(result));
        json.add("tablet", ingredientJson(Ingredient.of(tablet)));
        rawJsons.put(getResource(alchemyFolder + "/" + BuiltInRegistries.ITEM.getKey(result.asItem()).getPath()), json);
    }

    private static JsonElement ingredientJson(Ingredient ingredient) {
        return Ingredient.CODEC.encodeStart(JsonOps.INSTANCE, ingredient).getOrThrow();
    }
    private static JsonObject itemJson(ItemLike item) {
        JsonObject json = new JsonObject();
        json.addProperty("item", BuiltInRegistries.ITEM.getKey(item.asItem()).toString());
        return json;
    }
    private static JsonObject fluidJson(FluidStack stack) {
        JsonObject json = new JsonObject();
        json.addProperty("amount", stack.getAmount());
        json.addProperty("fluid", BuiltInRegistries.FLUID.getKey(stack.getFluid()).toString());
        return json;
    }

    private static Ingredient toIngredient(Object input) {
        if (input instanceof Ingredient ingredient)
            return ingredient;
        if (input instanceof ItemLike item)
            return Ingredient.of(item);
        if (input instanceof TagKey<?> tag)
            return Ingredient.of((TagKey<Item>) tag);
        throw new IllegalArgumentException("Unsupported ingredient type: " + input);
    }

    public TagKey<Item> itemTag(String modId, String name) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(modId, name));
    }

    public TagKey<Fluid> fluidTag(String modId, String name) {
        return TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath(modId, name));
    }

    public ICondition tagReal(TagKey<?> tag) {
        return new NotCondition(new TagEmptyCondition(tag.location()));
    }

    public static ResourceLocation getResource(String name) {
        return ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, name);
    }

    public final void decoRecipes(AWRegistry.StoneDecoBlocks deco, RecipeOutput consumer) {
        Item item = deco.block.get().asItem();

        if (deco.stairs != null) {
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, deco.stairs.get(), 4)
                    .pattern("X  ")
                    .pattern("XX ")
                    .pattern("XXX")
                    .define('X', item)
                    .unlockedBy("has_" + deco.name, has(item))
                    .save(consumer, deco.stairs.getId());

            stonecutterResultFromBase(consumer, RecipeCategory.DECORATIONS, deco.stairs.get(), item);
        }

        if (deco.slab != null) {
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, deco.slab.get(), 6)
                    .pattern("XXX")
                    .define('X', item)
                    .unlockedBy("has_" + deco.name, has(item))
                    .save(consumer, deco.slab.getId());

            stonecutterResultFromBase(consumer, RecipeCategory.DECORATIONS, deco.slab.get(), item, 2);
        }

        if (deco.wall != null) {
            ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, deco.wall.get(), 6)
                    .pattern("XXX")
                    .pattern("XXX")
                    .define('X', item)
                    .unlockedBy("has_" + deco.name, has(item))
                    .save(consumer, deco.wall.getId());

            stonecutterResultFromBase(consumer, RecipeCategory.DECORATIONS, deco.wall.get(), item);
        }
    }

    @SafeVarargs
    public final void blockCycle(RecipeOutput consumer, RecipeCategory category, String unlock, Criterion trigger, DeferredHolder<?, ? extends ItemLike>... cycle) {
        if (cycle.length < 2)
            return;
        for (int i = 0; i < cycle.length; i++) {
            var registerCur = cycle[i];
            var registerNext = i == cycle.length - 1 ? cycle[0] : cycle[i + 1];

            ShapedRecipeBuilder.shaped(category, registerNext.get(), 4)
                    .pattern("XX")
                    .pattern("XX")
                    .define('X', registerCur.get())
                    .unlockedBy(unlock, trigger)
                    .save(consumer, getResource(registerCur.getId().getPath()+"_convert"));
        }
    }

    private int ceilToInt(double val) {
        return (int)(Math.ceil(val));
    }
}
