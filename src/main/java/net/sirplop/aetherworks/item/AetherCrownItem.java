package net.sirplop.aetherworks.item;

import com.rekindled.embers.Embers;
import net.minecraft.ChatFormatting;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Npc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.sirplop.aetherworks.AWConfig;
import net.sirplop.aetherworks.client.AWClientEvents;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.Aetherworks;
import net.sirplop.aetherworks.api.item.IToggleItem;
import net.sirplop.aetherworks.datagen.AWSounds;
import net.sirplop.aetherworks.model.AetherCrownModel;
import net.sirplop.aetherworks.util.MoonlightRepair;
import net.sirplop.aetherworks.util.Utils;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AetherCrownItem extends ArmorItem implements IToggleItem {
    public AetherCrownItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public byte getToggleMax() { return 2; }

    @Override
    public void clientModeChanged(ItemStack stack, Player player, byte oldValue, byte newValue, byte stateFlag) {
        player.getCommandSenderWorld().playSound(player, player.getOnPos(),
                AWSounds.TOOL_MODE_CHANGE.get(),
                SoundSource.PLAYERS, 0.8f, 0.8F + (0.1f * newValue));
        MutableComponent message = null;
        if (newValue == 0) { //self
            message = Component.translatable(Aetherworks.MODID + ".tooltip.crown_target.self");
        } else if (newValue == 1) {
            message = Component.translatable(Aetherworks.MODID + ".tooltip.crown_target.friends");
        } else {
            message = Component.translatable(Aetherworks.MODID + ".tooltip.crown_target.hostiles");
        }
        if (!Utils.isFakePlayer(player))
            AWClientEvents.setGlowingOverlayMessage(message);
    }

    private int ticks = 0;
    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);
        if (world.isClientSide())
            return;
        MoonlightRepair.tryRepair(stack, world, entity, AWConfig.AETHERIC_STRENGTH.get());
        if (entity instanceof ArmorStand || !(entity instanceof LivingEntity liv))
            return;
        if (liv.getItemBySlot(EquipmentSlot.HEAD) != stack)
            return;
        //try to apply potions once a second.
        if (++ticks < 20)
            return;
        ticks = 0;

        if (!hasAttachedGem(stack))
            return;

        int toggle = getToggled(stack);
        List<LivingEntity> targets;
        switch (toggle) {
            default -> { //self
                targets = new ArrayList<>();
                targets.add(liv);
            }
            case 1 -> { //self and friends
                targets = world.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(AWConfig.AETHER_CROWN_EFFECT_RADIUS.get()),
                        ent -> ent instanceof Animal || ent instanceof Player || ent instanceof Npc);
            }
            case 2 -> { //hostiles
                targets = world.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(AWConfig.AETHER_CROWN_EFFECT_RADIUS.get()),
                        ent -> ent instanceof Enemy);
            }
        }
        List<MobEffectInstance> effects = PotionGemItem.getEffects(getAttachedGem(stack));
        for (LivingEntity ent : targets) {
            if (!ent.isAffectedByPotions())
                continue;
            for (MobEffectInstance effect : effects) {
                ent.addEffect(new MobEffectInstance(effect), entity);
            }
        }
    }
    public static boolean hasAttachedGem(ItemStack holder) {
        return !getAttachedGem(holder).isEmpty();
    }

    public static void attachGem(ItemStack holder, ItemStack gem) {
        holder.set(AWRegistry.GEM_COMPONENT, ItemContainerContents.fromItems(List.of(gem)));
    }

    public static ItemStack detachGem(ItemStack holder) {
        ItemStack gem = getAttachedGem(holder);
        if (!gem.isEmpty()) {
            holder.remove(AWRegistry.GEM_COMPONENT);
            return gem;
        }
        return ItemStack.EMPTY;
    }

    public static ItemStack getAttachedGem(ItemStack holder) {
        return holder.getOrDefault(AWRegistry.GEM_COMPONENT, ItemContainerContents.EMPTY).copyOne();
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        if (layer.dyeable()) {
            return ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "textures/models/armor/aether_crown_colorable.png");
        }
        return ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "textures/models/armor/aether_crown.png");
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        if (isBroken(stack)) {
            return ItemAttributeModifiers.EMPTY;
        }
        return super.getDefaultAttributeModifiers(stack);
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        super.setDamage(stack, Math.min(damage, getMaxDamage(stack) - 1));
    }

    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<Item> onBroken) {
        return isBroken(stack) ? 0 : amount;
    }

    public boolean isBroken(ItemStack armor) {
        return armor.getDamageValue() >= armor.getMaxDamage() - 1;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag isAdvanced) {
        super.appendHoverText(stack, context, tooltip, isAdvanced);
        tooltip.add(Component.translatable("aetherworks.tooltip.cycle_mode", Component.keybind("key.aetherworks.mode_change")).withStyle(ChatFormatting.GOLD));

        byte target = getToggled(stack);
        if (target == 0) { //self
            tooltip.add(Component.translatable(Aetherworks.MODID + ".tooltip.crown_target.self").withStyle(ChatFormatting.GRAY));
        } else if (target == 1) {
            tooltip.add(Component.translatable(Aetherworks.MODID + ".tooltip.crown_target.friends").withStyle(ChatFormatting.GRAY));
        } else if (target == 2) {
            tooltip.add(Component.translatable(Aetherworks.MODID + ".tooltip.crown_target.hostiles").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable(Aetherworks.MODID + ".tooltip.crown_gem").withStyle(ChatFormatting.GRAY));
        if (hasAttachedGem(stack)) {
            PotionGemItem.addTooltip(PotionGemItem.getEffects(getAttachedGem(stack)), tooltip);
        } else
            tooltip.add(PotionGemItem.NO_EFFECT);
        if (isBroken(stack)) {
            tooltip.add(Component.translatable(Embers.MODID + ".tooltip.broken").withStyle(ChatFormatting.GRAY));
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class ColorHandler implements ItemColor {
        @Override
        public int getColor(ItemStack itemStack, int i) {
            if (i == 1 && AetherCrownItem.hasAttachedGem(itemStack)) {
                return PotionGemItem.getColor(AetherCrownItem.getAttachedGem(itemStack));
            }
            else if (i == 0)
                return 0xFFFFFFFF;
            return 0xFF21B2FF;
        }
    }
}