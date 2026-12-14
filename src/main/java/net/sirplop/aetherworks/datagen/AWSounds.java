package net.sirplop.aetherworks.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.Aetherworks;

public class AWSounds extends SoundDefinitionsProvider {
    public AWSounds(PackOutput output, ExistingFileHelper helper) {
        super(output, Aetherworks.MODID, helper);
    }

    //this is just here so the class loads, nothing else needs to happen here
    public static void init() {}

    //Sounds
    public static final DeferredHolder<SoundEvent, SoundEvent> FORGE_GROAN = registerSoundEvent("block.forge_groan");
    public static final DeferredHolder<SoundEvent, SoundEvent> AETHER_SHIELD_RAISE_1 = registerSoundEvent("item.aethershield.raise1");
    public static final DeferredHolder<SoundEvent, SoundEvent> AETHER_SHIELD_RAISE_2 = registerSoundEvent("item.aethershield.raise2");
    public static final DeferredHolder<SoundEvent, SoundEvent> AETHER_SHIELD_LOWER = registerSoundEvent("item.aethershield.lower");
    public static final DeferredHolder<SoundEvent, SoundEvent> TOOL_MODE_CHANGE = registerSoundEvent("item.tool_mode_change");
    public static final DeferredHolder<SoundEvent, SoundEvent> FORGE_VENT_START = registerSoundEvent("block.forge_vent_start");
    public static final DeferredHolder<SoundEvent, SoundEvent> FORGE_VENT_LOOP = registerSoundEvent("block.forge_vent_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> FORGE_VENT_STOP = registerSoundEvent("block.forge_vent_stop");
    public static final DeferredHolder<SoundEvent, SoundEvent> FORGE_LOW_LOOP = registerSoundEvent("block.forge_low_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> FORGE_MID_LOOP = registerSoundEvent("block.forge_mid_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> FORGE_HIGH_LOOP = registerSoundEvent("block.forge_high_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> FORGE_DANGER_LOOP = registerSoundEvent("block.forge_danger_loop");
    public static final DeferredHolder<SoundEvent, SoundEvent> FORGE_HEATER = registerSoundEvent("block.forge_heater");

    public static DeferredHolder<SoundEvent, SoundEvent> registerSoundEvent(String name) {
        return AWRegistry.SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, name)));
    }
    @Override
    public void registerSounds() {
        withSubtitle(FORGE_GROAN, definition().with(
                sound(resource("forge_groan"))));
        withSubtitle(TOOL_MODE_CHANGE, definition().with(
                sound(resource("tool_mode_change"))));
        withSubtitle(AETHER_SHIELD_RAISE_1, definition().with(
                sound(resource("shield_raise_1"))), "item.aethershield.raise");
        withSubtitle(AETHER_SHIELD_RAISE_2, definition().with(
                sound(resource("shield_raise_2"))), "item.aethershield.raise");
        withSubtitle(AETHER_SHIELD_LOWER, definition().with(
                sound(resource("shield_lower"))));
        withSubtitle(FORGE_VENT_START, definition().with(
                sound(resource("vent_start"))));
        withSubtitle(FORGE_VENT_LOOP, definition().with(
                sound(resource("vent_loop"))));
        withSubtitle(FORGE_VENT_STOP, definition().with(
                sound(resource("vent_stop"))));
        withSubtitle(FORGE_LOW_LOOP, definition().with(
                sound(resource("forge_low_loop"))));
        withSubtitle(FORGE_MID_LOOP, definition().with(
                sound(resource("forge_mid_loop"))));
        withSubtitle(FORGE_HIGH_LOOP, definition().with(
                sound(resource("forge_high_loop"))));
        withSubtitle(FORGE_DANGER_LOOP, definition().with(
                sound(resource("forge_danger_loop"))));
        withSubtitle(FORGE_HEATER, definition().with(
                sound(resource("forge_heater"))));
    }


    public void withSubtitle(DeferredHolder<SoundEvent, SoundEvent> soundEvent, SoundDefinition definition) {
        add(soundEvent, definition.subtitle("subtitles." + Aetherworks.MODID + "." + soundEvent.getId().getPath()));
    }
    public void withSubtitle(DeferredHolder<SoundEvent, SoundEvent> soundEvent, SoundDefinition definition, String overridePath) {
        add(soundEvent, definition.subtitle("subtitles." + Aetherworks.MODID + "." + overridePath));
    }
    public ResourceLocation resource(String path) {
        return ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, path);
    }
}
