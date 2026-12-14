package net.sirplop.aetherworks.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.Aetherworks;

public record MessageSyncAetheriometer(ChunkPos pos, int set) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageSyncAetheriometer> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "sync_aetheriometer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageSyncAetheriometer> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG.map(ChunkPos::new, ChunkPos::toLong), MessageSyncAetheriometer::pos,
            ByteBufCodecs.VAR_INT, MessageSyncAetheriometer::set,
            MessageSyncAetheriometer::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // Clientbound only.
    public static void handle(MessageSyncAetheriometer msg, IPayloadContext ctx) {
        LevelChunk chunk = ctx.player().level().getChunkSource().getChunkNow(msg.pos.x, msg.pos.z);
        if (chunk != null) {
            chunk.setData(AWRegistry.AETHERIOMETER_DATA, msg.set);
        }
    }
}