package net.sirplop.aetherworks.item;

import net.minecraft.ChatFormatting;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.sirplop.aetherworks.AWConfig;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.Aetherworks;

import java.util.*;

public class PotionGemItem extends Item {
    public PotionGemItem(Properties pProperties) {
        super(pProperties);
    }
    public static final int DEFAULT_COLOR = 0x0b618f;

    private static PotionContents contents(ItemStack stack) {
        return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
    }

    public static int getColor(ItemStack stack) {
        return contents(stack).customColor().orElse(DEFAULT_COLOR) | 0xFF000000;
    }

    public static List<MobEffectInstance> getEffects(ItemStack stack) {
        List<MobEffectInstance> effects = new ArrayList<>();
        contents(stack).getAllEffects().forEach(effects::add);
        return effects;
    }

    public void setEffects(ItemStack potion, ItemStack stack) {
        Map<MobEffect, MobEffect> repl = AWConfig.getPotionGemReplacements();
        List<MobEffectInstance> all = new ArrayList<>();
        contents(potion).getAllEffects().forEach(all::add);

        setEffects(replaceEffects(all, repl), stack);
    }

    public void setEffects(List<MobEffectInstance> effects, ItemStack stack) {
        List<MobEffectInstance> resized = new ArrayList<>(effects.size());
        for (MobEffectInstance inst : effects) {
            resized.add(new MobEffectInstance(inst.getEffect(), 200,
                    inst.getAmplifier(), true, inst.isVisible(), inst.showIcon()));
        }
        stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(),
                Optional.of(PotionContents.getColor(resized)), resized));
    }

    public static void setEffectsForRecipe(List<MobEffectInstance> effects, ItemStack stack, int color) {
        stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(),
                Optional.of(color), effects));
    }

    public boolean hasEffect(ItemStack stack) {
        return !getEffects(stack).isEmpty();
    }

    private static class EffectHelper {
        List<Holder<MobEffect>> effects;
        List<Integer> levels;

        public EffectHelper(List<MobEffectInstance> instance) {
            effects= new ArrayList<>();
            levels = new ArrayList<>();
            for (MobEffectInstance eff : instance) {
                effects.add(eff.getEffect());
                levels.add(eff.getAmplifier());
            }
        }
        public boolean isEmpty() {
            return effects.isEmpty();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof EffectHelper that)) return false;
            return Objects.equals(effects, that.effects) && Objects.equals(levels, that.levels);
        }

        @Override
        public int hashCode() {
            return Objects.hash(effects, levels);
        }
    }

    public static void getAllPotionGems(CreativeModeTab.Output output) {
        Map<MobEffect, MobEffect> repl = AWConfig.getPotionGemReplacements();
        Set<EffectHelper> dupeCheck = new HashSet<>();
        for (Potion pot : BuiltInRegistries.POTION) {
            List<MobEffectInstance> effects = replaceEffects(pot.getEffects(), repl);
            //check for duplicate (aka same effect level, different duration
            EffectHelper help = new EffectHelper(effects);
            if (help.isEmpty() || dupeCheck.contains(help)) {
                continue;
            }
            dupeCheck.add(help);

            ItemStack stack = new ItemStack(AWRegistry.POTION_GEM.get());
            ((PotionGemItem)stack.getItem()).setEffects(effects, stack);
            output.accept(stack);
        }
    }

    private static List<MobEffectInstance> replaceEffects(List<MobEffectInstance> list, Map<MobEffect, MobEffect> replacementEffects) {
        List<MobEffectInstance> repl = new ArrayList<>();
        for (MobEffectInstance inst : list) {
            MobEffect replacement = replacementEffects.get(inst.getEffect().value());
            if (replacement != null) {
                repl.add(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(replacement), 200, inst.getAmplifier(), inst.isAmbient(), inst.isVisible(), inst.showIcon()));
            }
            else
                repl.add(inst);
        }
        return repl;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag isAdvanced) {
        super.appendHoverText(stack, context, tooltip, isAdvanced);
        tooltip.add(Component.translatable(Aetherworks.MODID + ".tooltip.gem_effect").withStyle(ChatFormatting.GRAY));
        addTooltip(getEffects(stack), tooltip);
    }

    public static final MutableComponent NO_EFFECT = Component.literal("  ").append(Component.translatable("effect.none").withStyle(ChatFormatting.GRAY));

    public static void addTooltip(List<MobEffectInstance> effects, List<Component> tooltip) {
        MutableComponent component;
        MobEffect effect;
        if (effects.isEmpty()) {
            tooltip.add(NO_EFFECT);
        } else {
            for(Iterator<MobEffectInstance> iter = effects.iterator(); iter.hasNext(); tooltip.add(component.withStyle(effect.getCategory().getTooltipFormatting()))) {
                MobEffectInstance curEffect = iter.next();
                component = Component.literal("  ").append(Component.translatable(curEffect.getDescriptionId()));
                effect = curEffect.getEffect().value();
                if (curEffect.getAmplifier() > 0) {
                    component = Component.translatable("potion.withAmplifier", component, Component.translatable("potion.potency." + curEffect.getAmplifier()));
                }
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class ColorHandler implements ItemColor {
        @Override
        public int getColor(ItemStack itemStack, int i) {
            if (i == 0) {
                return contents(itemStack).customColor().orElse(0xFFFFFFFF) | 0xFF000000;
            }
            return 0xFFFFFFFF;
        }
    }
}
