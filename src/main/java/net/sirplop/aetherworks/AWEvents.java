package net.sirplop.aetherworks;

import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.sirplop.aetherworks.attachments.AetheriometerData;
import net.sirplop.aetherworks.network.MessageSyncAetheriometer;
import net.sirplop.aetherworks.worldgen.MeteorPlacer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.sirplop.aetherworks.item.tool.AmethystHoe;
import net.sirplop.aetherworks.item.tool.HoneyHoe;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.phys.Vec3;

@EventBusSubscriber(modid = Aetherworks.MODID)
public class AWEvents {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    //we need to do this in a very high priority event because right-click-harvest mods
    //would break the hoe otherwise because they cancel the event.
    public static void amethystHoeHandler(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().getMainHandItem().is(AWRegistry.HOE_AMETHYST.get())
                && ((AmethystHoe)event.getEntity().getMainHandItem().getItem()).useOnBlock(event)) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    //honey hoe heals animals instead of hurting them; cancelling before damage
    //applies also prevents the hurt animation, knockback, and panic.
    @SubscribeEvent
    public static void honeyHoePacify(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Animal animal
                && event.getSource().getEntity() instanceof LivingEntity attacker
                && attacker.getMainHandItem().getItem() instanceof HoneyHoe honeyHoe) {
            event.setCanceled(true);
            animal.heal(6);
            animal.setLastHurtByMob(null);
            animal.setLastHurtByPlayer(null);
            animal.hurtTime = 0;
            animal.hurtDuration = 0;
            animal.hurtMarked = false;
            animal.knockback(0.4, Mth.sin(attacker.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(attacker.getYRot() * Mth.DEG_TO_RAD));
            if (animal.level() instanceof ServerLevel level) {
                Vec3 pos = animal.position();
                level.sendParticles(honeyHoe.getParticle(),
                        pos.x, pos.y + (animal.getBoundingBox().getYsize() * 0.5), pos.z,
                        32, 0.5f, 0.5f, 0.5f, 0.5f);
            }
        }
    }

    //Aetheriometer events
    @SubscribeEvent
    public static void aetheriometerLoad(ChunkEvent.Load event) {
        if (event.getLevel().isClientSide())
            return;
        //if a useOn block-snapshot capture is in progress, leave the entry for the tick drain
        //so replayed onPlace callbacks stay suppressed.
        if (event.getLevel() instanceof ServerLevel sl && sl.captureBlockSnapshots)
            return;
        ChunkAccess chunk = event.getChunk();
        Integer seed = MeteorPlacer.map.remove(chunk.getPos());
        if (seed != null)
            chunk.setData(AWRegistry.AETHERIOMETER_DATA, seed);
    }

    //apply pending meteor counts to chunks that are already loaded
    //(aetheriometerLoad only covers chunks still generating).
    @SubscribeEvent
    public static void aetheriometerCommit(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel server) || MeteorPlacer.map.isEmpty())
            return;
        for (var entry : MeteorPlacer.map.entrySet()) {
            ChunkPos pos = entry.getKey();
            if (server.getChunkSource().getChunkNow(pos.x, pos.z) != null
                    && MeteorPlacer.map.remove(pos, entry.getValue()))
                AetheriometerData.adjust(server, pos.getMiddleBlockPosition(server.getMinBuildHeight() + 1), entry.getValue());
        }
    }

    @SubscribeEvent
    public static void aetheriometerSent(ChunkWatchEvent.Sent event) {
        int data = event.getChunk().getData(AWRegistry.AETHERIOMETER_DATA);
        if (data > 0)   // a freshly received client chunk already defaults to 0
            PacketDistributor.sendToPlayer(event.getPlayer(), new MessageSyncAetheriometer(event.getPos(), data));
    }
}
