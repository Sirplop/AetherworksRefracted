package net.sirplop.aetherworks.capabilities;

import com.rekindled.embers.api.capabilities.EmbersCapabilities;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.Aetherworks;
import net.sirplop.aetherworks.api.capabilities.IHeatCapability;
import net.sirplop.aetherworks.blockentity.AetherForgeBlockEntity;
import org.jspecify.annotations.Nullable;

public class AWCapabilities {
    public static final BlockCapability<IHeatCapability, @Nullable Direction> HEAT =
            BlockCapability.createSided(
                    ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "heat"),
                    IHeatCapability.class);

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                AWCapabilities.HEAT,
                AWRegistry.AETHER_FORGE_BLOCK_ENTITY.get(),
                (be, side) -> be.heatCapability);
        event.registerBlockEntity(
                EmbersCapabilities.EMBER_BLOCK_CAPABILITY,
                AWRegistry.AETHER_FORGE_BLOCK_ENTITY.get(),
                (be, side) -> be.emberCapability);


        // the top block delegates to the forge core below it
        event.registerBlockEntity(
                AWCapabilities.HEAT,
                AWRegistry.AETHER_FORGE_TOP_BLOCK_ENTITY.get(),
                (be, side) -> be.getAttachedBlockEntity() instanceof AetherForgeBlockEntity forge
                        ? forge.heatCapability : null);
        event.registerBlockEntity(
                EmbersCapabilities.EMBER_BLOCK_CAPABILITY,
                AWRegistry.AETHER_FORGE_TOP_BLOCK_ENTITY.get(),
                (be, side) -> be.getAttachedBlockEntity() instanceof AetherForgeBlockEntity forge
                        ? forge.getEmberCapability() : null);


        //forge heater
        event.registerBlockEntity(
                EmbersCapabilities.EMBER_BLOCK_CAPABILITY,
                AWRegistry.FORGE_HEATER_BLOCK_ENTITY.get(),
                (be, side) -> be.emberCapability);
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                AWRegistry.FORGE_HEATER_BLOCK_ENTITY.get(),
                (be, side) -> (side != Direction.UP && side != Direction.DOWN) ? be.tank : null);

        //forge cooler
        event.registerBlockEntity(
                EmbersCapabilities.EMBER_BLOCK_CAPABILITY,
                AWRegistry.FORGE_COOLER_BLOCK_ENTITY.get(),
                (be, side) -> be.emberCapability);
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                AWRegistry.FORGE_COOLER_BLOCK_ENTITY.get(),
                (be, side) -> (side != Direction.UP && side != Direction.DOWN) ? be.tank : null);

        //aetherium anvil
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                AWRegistry.AETHERIUM_ANVIL_BLOCK_ENTITY.get(),
                (be, side) -> be.inventory);

        //metal former
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                AWRegistry.METAL_FORMER_BLOCK_ENTITY.get(),
                (be, side) -> be.inventory);
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                AWRegistry.METAL_FORMER_BLOCK_ENTITY.get(),
                (be, side) -> be.tank);

        //tool forge
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                AWRegistry.TOOL_STATION_BLOCK_ENTITY.get(),
                (be, side) -> be.inventory);
    }
}
