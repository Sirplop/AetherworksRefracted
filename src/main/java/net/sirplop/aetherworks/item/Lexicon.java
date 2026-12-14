package net.sirplop.aetherworks.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.sirplop.aetherworks.AWRegistry;

import java.util.List;

public class Lexicon extends Item {

    public Lexicon(Properties pProperties) {
        super(pProperties);
    }

    public record LexiconEntry(ItemStack item, int count) {
        public static final LexiconEntry EMPTY = new LexiconEntry(ItemStack.EMPTY, 0);
        public static final Codec<LexiconEntry> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                ItemStack.OPTIONAL_CODEC.fieldOf("item").forGetter(LexiconEntry::item),
                Codec.INT.fieldOf("count").forGetter(LexiconEntry::count)
        ).apply(inst, LexiconEntry::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, LexiconEntry> STREAM_CODEC = StreamCodec.composite(
                ItemStack.OPTIONAL_STREAM_CODEC, LexiconEntry::item,
                ByteBufCodecs.VAR_INT, LexiconEntry::count,
                LexiconEntry::new);
    }

    private static LexiconEntry getEntry(ItemStack stack) {
        return stack.getOrDefault(AWRegistry.LEXICON_COMPONENT, LexiconEntry.EMPTY);
    }

    public static ItemStack getStoredItem(ItemStack stack) {
        return getEntry(stack).item().copy();
    }
    public static int getStoredItemCount(ItemStack stack) {
        return getEntry(stack).count();
    }
    public static void setStoredItem(ItemStack lexicon, ItemStack toSet, int count) {
        lexicon.set(AWRegistry.LEXICON_COMPONENT, new LexiconEntry(toSet.copyWithCount(1), Math.max(0, count)));
    }
    public static int setStoredAmount(ItemStack lexicon, int count) {
        int val = Math.max(0, count);
        LexiconEntry entry = getEntry(lexicon);
        if (!entry.item().isEmpty())
            lexicon.set(AWRegistry.LEXICON_COMPONENT, new LexiconEntry(entry.item(), val));
        return val;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag isAdvanced) {
        super.appendHoverText(stack, context, tooltip, isAdvanced);
        ItemStack stored = getStoredItem(stack);
        if (stored.isEmpty())
            return;
        tooltip.add(stored.getDisplayName().copy().withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  x" + getStoredItemCount(stack)).withStyle(ChatFormatting.GRAY));
    }
}
