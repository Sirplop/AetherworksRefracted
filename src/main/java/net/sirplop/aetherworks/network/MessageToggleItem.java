package net.sirplop.aetherworks.network;

import com.rekindled.embers.util.EmberInventoryUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.sirplop.aetherworks.Aetherworks;
import net.sirplop.aetherworks.api.item.IToggleItem;
import net.sirplop.aetherworks.api.item.IToggleEmberItem;
import net.sirplop.aetherworks.AWConfig;
import net.sirplop.aetherworks.item.ToggleMode;

public class MessageToggleItem implements CustomPacketPayload {
    public byte stateFlag;

    public MessageToggleItem(byte stateFlag)
    {
        this.stateFlag = stateFlag;
    }

    public static final CustomPacketPayload.Type<MessageToggleItem> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "toggle_item"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageToggleItem> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BYTE, msg -> msg.stateFlag,
            MessageToggleItem::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // Server -> client
    public static void handleClient(MessageToggleItem msg, IPayloadContext ctx) {
        Player player = ctx.player();
        toggleItem(player.getMainHandItem(), player, msg.stateFlag);
    }

    // Client -> server
    public static void handleServer(MessageToggleItem msg, IPayloadContext ctx) {
        if (!(ctx.player() instanceof ServerPlayer player))
            return;
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof IToggleItem toggle) {
            toggle.toggleItem(stack, player, (byte) 0);
            PacketDistributor.sendToPlayer(player, new MessageToggleItem(msg.stateFlag));
        }
    }

    public static void toggleItem(ItemStack stack, Player player, byte stateFlag) {
        if (!stack.isEmpty() && stack.getItem() instanceof IToggleItem item) {
            Level level = player.level();
            if (stack.getItem() instanceof IToggleEmberItem) { //toggle and check min ember use config.
                if (!ToggleMode.isSet(stack)) {
                    byte val = (byte) (EmberInventoryUtil.getEmberTotal(player) >= AWConfig.TOOL_EMBER_USE.get() ? 1 : 0);
                    ToggleMode.set(stack, val);
                    if (level.isClientSide)
                        item.clientModeChanged(stack, player, (byte) 0, val, (byte) 0);
                } else {
                    byte oldVal = ToggleMode.get(stack);
                    byte val = (byte) (oldVal + 1);
                    boolean ember = EmberInventoryUtil.getEmberTotal(player) < AWConfig.TOOL_EMBER_USE.get();
                    if (val > item.getToggleMax() || ember)
                        val = 0;
                    ToggleMode.set(stack, val);
                    if (level.isClientSide)
                        item.clientModeChanged(stack, player, oldVal, val, (byte) (ember ? 1 : stateFlag));
                }
            } else if (!ToggleMode.isSet(stack)) {
                ToggleMode.set(stack, (byte) 1);
                if (level.isClientSide)
                    item.clientModeChanged(stack, player, (byte) 0, (byte) 1, stateFlag);
            } else {
                byte oldVal = ToggleMode.get(stack);
                byte val = (byte) (oldVal + 1);
                if (val > item.getToggleMax())
                    val = 0;
                ToggleMode.set(stack, val);
                if (level.isClientSide)
                    item.clientModeChanged(stack, player, oldVal, val, stateFlag);
            }
        }
    }

    public static void sendToServer() {
        PacketDistributor.sendToServer(new MessageToggleItem((byte) 0));
    }
}
