package net.sirplop.aetherworks.blockentity;

import com.rekindled.embers.datagen.EmbersSounds;
import com.rekindled.embers.util.sound.ISoundController;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.Aetherworks;
import net.sirplop.aetherworks.datagen.AWSounds;

import java.util.HashSet;

public class ForgeHeatVentBlockEntity extends BlockEntity implements IForgePart, ISoundController {
    public static final int SOUND_ACTIVE = 1;
    public static final int[] SOUND_IDS = new int[]{SOUND_ACTIVE};

    HashSet<Integer> soundsPlaying = new HashSet<>();
    public boolean venting = false;
    public float ventPitch = 1.0f;

    public ForgeHeatVentBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(AWRegistry.FORGE_VENT_BLOCK_ENTITY.get(), pPos, pBlockState);
    }

    @Override
    public boolean isInvalid() {
        return (level != null ? level.getBlockEntity(getBlockPos()) : null) == null;
    }

    @Override
    public void onForgeTick(IForge forge) {
        if (level.isClientSide()) {
            handleSound();
        } else {
            boolean prevActive = venting;
            venting = forge.getHeatCapability().getHeat() > 100 && level.hasNeighborSignal(getBlockPos());;
            if (venting != prevActive)
                setChanged();
        }
        if (venting) {
            if (level.isClientSide()) {
                BlockState state = level.getBlockState(getBlockPos());
                Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
                BlockPos pos = getBlockPos();
                double x, y, z, sx, sy, sz;
                switch (facing) {
                    case SOUTH -> {
                        x = pos.getX() + level.random.nextFloat();
                        y = pos.getY() + level.random.nextFloat();
                        z = pos.getZ() + 0.8f;
                        sx = 0;
                        sy = 0;
                        sz = -0.1f;
                    }
                    case NORTH -> {
                        x = pos.getX() + level.random.nextFloat();
                        y = pos.getY() + level.random.nextFloat();
                        z = pos.getZ() + 0.2f;
                        sx = 0;
                        sy = 0;
                        sz = 0.1f;
                    }
                    case EAST -> {
                        x = pos.getX() + 0.8f;
                        y = pos.getY() + level.random.nextFloat();
                        z = pos.getZ() + level.random.nextFloat();
                        sx = -0.1f;
                        sy = 0;
                        sz = 0;
                    }
                    default -> {
                        x = pos.getX() + 0.2f;
                        y = pos.getY() + level.random.nextFloat();
                        z = pos.getZ() + level.random.nextFloat();
                        sx = 0.1f;
                        sy = 0;
                        sz = 0;
                    }
                }
                level.addParticle(ParticleTypes.POOF, x, y, z, sx, sy, sz);
            } else {
                forge.getHeatCapability().removeAmount(0.5, true);
            }
        }
    }

    @Override
    public boolean isTopPart() {
        return false;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level instanceof ServerLevel serverLevel)
            serverLevel.getChunkSource().blockChanged(worldPosition);
    }

    @Override
    public void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        venting = nbt.getBoolean("venting");
    }

    @Override
    public void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);
        nbt.putBoolean("venting", venting);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag nbt = super.getUpdateTag(registries);
        nbt.putBoolean("venting", venting);
        return nbt;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }


    @Override
    public void playSound(int id) {
        float x = worldPosition.getX() + 0.5f;
        float y = worldPosition.getY() + 0.5f;
        float z = worldPosition.getZ() + 0.5f;
        ventPitch = 0.95f + level.random.nextFloat() * 0.1f;
        EmbersSounds.playMachineSound(this, SOUND_ACTIVE, AWSounds.FORGE_VENT_LOOP.get(), SoundSource.BLOCKS, true, 1.0f, ventPitch, x, y, z);
        level.playLocalSound(x, y, z, AWSounds.FORGE_VENT_START.get(), SoundSource.BLOCKS, 0.6f, 1.0f, false);
        soundsPlaying.add(id);
    }

    @Override
    public void stopSound(int id) {
        if (!shouldPlaySound(id) && soundsPlaying.remove(id)) {
            ventPitch = 0.95f + level.random.nextFloat() * 0.1f;
            level.playLocalSound(worldPosition, AWSounds.FORGE_VENT_STOP.get(), SoundSource.BLOCKS, 0.6f, 1.0f, false);
        }
    }

    @Override
    public boolean isSoundPlaying(int id) {
        return soundsPlaying.contains(id);
    }

    @Override
    public int[] getSoundIDs() {
        return SOUND_IDS;
    }

    @Override
    public boolean shouldPlaySound(int id) {
        return venting;
    }

    @Override
    public float getCurrentPitch(int id, float pitch) {
        return ventPitch;
    }
}
