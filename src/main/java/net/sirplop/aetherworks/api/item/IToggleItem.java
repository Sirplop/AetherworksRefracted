package net.sirplop.aetherworks.api.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.sirplop.aetherworks.network.MessageToggleItem;
import net.sirplop.aetherworks.item.ToggleMode;

public interface IToggleItem {

    byte getToggleMax();

    default void toggleItem(ItemStack stack, Player player, byte stateFlag) {
        MessageToggleItem.toggleItem(stack, player, stateFlag);
    }

    default byte getToggled(ItemStack stack) {
        return ToggleMode.get(stack);
    }

    @OnlyIn(Dist.CLIENT)
    void clientModeChanged(ItemStack stack, Player player, byte oldValue, byte newVal, byte stateFlag);
}

