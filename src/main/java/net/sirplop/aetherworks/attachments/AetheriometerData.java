package net.sirplop.aetherworks.attachments;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.network.PacketDistributor;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.Aetherworks;
import net.sirplop.aetherworks.network.MessageSyncAetheriometer;
import net.sirplop.aetherworks.worldgen.MeteorPlacer;

public final class AetheriometerData {
    private AetheriometerData() {}

    public static int get(LevelChunk chunk) {
        return chunk.getData(AWRegistry.AETHERIOMETER_DATA);
    }

    public static int get(Level level, BlockPos pos) {
        return get(level.getChunkAt(pos));
    }
    public static int get(Level level, ChunkPos pos) {
        return get(level.getChunk(pos.x, pos.z));
    }

    public static void adjust(Level level, BlockPos pos, int change) {
        if (!(level instanceof ServerLevel serverLevel))
            return;
        LevelChunk chunk = serverLevel.getChunkAt(pos);
        int value = Math.max(0, chunk.getData(AWRegistry.AETHERIOMETER_DATA) + change);
        chunk.setData(AWRegistry.AETHERIOMETER_DATA, value);   // also marks the chunk unsaved
        PacketDistributor.sendToPlayersTrackingChunk(serverLevel, chunk.getPos(),
                new MessageSyncAetheriometer(chunk.getPos(), value));
    }
}