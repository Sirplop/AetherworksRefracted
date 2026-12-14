package net.sirplop.aetherworks.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.Aetherworks;

import java.util.List;

public class MessageFocusedStack implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageFocusedStack> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "focus_stack"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageFocusedStack> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, msg -> msg.held,
            ItemStack.OPTIONAL_STREAM_CODEC, msg -> msg.focus,
            MessageFocusedStack::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public ItemStack held;
    public ItemStack focus;
    public MessageFocusedStack(ItemStack held, ItemStack focus)
    {
        this.held = held;
        this.focus = focus;
    }

    public static void handle(MessageFocusedStack msg, IPayloadContext ctx) {
        setFocus(msg.held, msg.focus);
    }

    public static void setFocus(ItemStack held, ItemStack focus) {
        if (!held.isEmpty()) {
            if (focus.isEmpty())
                held.remove(AWRegistry.ITEM_FOCUS_COMPONENT);
            else
                held.set(AWRegistry.ITEM_FOCUS_COMPONENT, ItemContainerContents.fromItems(List.of(focus)));
        }
    }
}
