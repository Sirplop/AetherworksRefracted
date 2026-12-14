package net.sirplop.aetherworks.item;

import net.minecraft.world.item.ItemStack;
import net.sirplop.aetherworks.AWRegistry;

public final class ToggleMode {
    private ToggleMode() {}

    public static boolean isSet(ItemStack stack) {
        return stack.has(AWRegistry.TOGGLE_MODE);
    }

    public static byte get(ItemStack stack) {
        return stack.getOrDefault(AWRegistry.TOGGLE_MODE, (byte) 0);
    }

    public static void set(ItemStack stack, byte value) {
        stack.set(AWRegistry.TOGGLE_MODE, value);
    }
}
