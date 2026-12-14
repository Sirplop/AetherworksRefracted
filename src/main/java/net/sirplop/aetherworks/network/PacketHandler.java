package net.sirplop.aetherworks.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.sirplop.aetherworks.Aetherworks;

@EventBusSubscriber(modid = Aetherworks.MODID)
public class PacketHandler {

    private static final String PROTOCOL_VERSION = "2";

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        registrar.playToClient(MessageHarvestNode.TYPE, MessageHarvestNode.STREAM_CODEC, MessageHarvestNode::handle);
        registrar.playToClient(MessageFluidSync.TYPE, MessageFluidSync.STREAM_CODEC, MessageFluidSync::handle);
        registrar.playToClient(MessageFocusedStack.TYPE, MessageFocusedStack.STREAM_CODEC, MessageFocusedStack::handle);
        registrar.playToClient(MessageShieldParticle.TYPE, MessageShieldParticle.STREAM_CODEC, MessageShieldParticle::handle);
        registrar.playToClient(MessageSurroundWithParticles.TYPE, MessageSurroundWithParticles.STREAM_CODEC, MessageSurroundWithParticles::handle);
        registrar.playToClient(MessageSyncAetheriometer.TYPE, MessageSyncAetheriometer.STREAM_CODEC, MessageSyncAetheriometer::handle);
        registrar.playToClient(MessageSyncEntityMotion.TYPE, MessageSyncEntityMotion.STREAM_CODEC, MessageSyncEntityMotion::handle);

        registrar.playBidirectional(MessageToggleItem.TYPE, MessageToggleItem.STREAM_CODEC,
                new DirectionalPayloadHandler<>(MessageToggleItem::handleClient, MessageToggleItem::handleServer));
    }
}
