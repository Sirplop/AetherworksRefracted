package net.sirplop.aetherworks.blockentity;

import com.rekindled.embers.datagen.EmbersSounds;
import com.rekindled.embers.particle.GlowParticleOptions;
import com.rekindled.embers.util.sound.ISoundController;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.datagen.AWBlockTags;
import net.sirplop.aetherworks.datagen.AWFluidTags;
import net.sirplop.aetherworks.datagen.AWSounds;

import java.util.HashSet;

public class ForgeHeaterBlockEntity extends HeaterBaseBlockEntity implements ISoundController {
    public static final int SOUND_ON = 1;
    public static final int[] SOUND_IDS = new int[]{SOUND_ON};

    HashSet<Integer> soundsPlaying = new HashSet<>();
    public float heaterPitch = 1.0f;

    public ForgeHeaterBlockEntity(BlockPos pos, BlockState state) {
        super(AWRegistry.FORGE_HEATER_BLOCK_ENTITY.get(), pos, state, 1, 1,
                Fluids.WATER, AWBlockTags.FORGE_HEATER_BELOW, AWFluidTags.FORGE_HEATER_BELOW,
                false, 1, false, 0, null);
    }

    @Override
    public void onForgeTick(IForge forge) {
        super.onForgeTick(forge);
        if (level.isClientSide()) {
            handleSound();
            final int particle_count = 3;
            if (active) {
                for (int i = 0; i < particle_count; i++) {
                    boolean flip = level.random.nextBoolean();
                    double x = worldPosition.getX() + 0.05 + (flip ? level.random.nextDouble() : (level.random.nextDouble() > 0.5 ? 0.9 : 0));
                    double y = worldPosition.getY() + 0.05;
                    double z = worldPosition.getZ() + 0.05 + (!flip ? level.random.nextDouble() : (level.random.nextDouble() > 0.5 ? 0.9 : 0));
                    level.addParticle(GlowParticleOptions.EMBER, x, y, z,
                            (level.random.nextDouble() - 0.5) * 0.01, 0.08 + level.random.nextDouble() * 0.02, (level.random.nextDouble() - 0.5) * 0.01);
                }
            }
        }
    }

    @Override
    public void playSound(int id) {
        float x = worldPosition.getX() + 0.5f;
        float y = worldPosition.getY() + 0.5f;
        float z = worldPosition.getZ() + 0.5f;
        if (soundsPlaying.add(id) && id == SOUND_ON) {
            heaterPitch = 0.95f + level.random.nextFloat() * 0.1f;
            EmbersSounds.playMachineSound(this, SOUND_ON, AWSounds.FORGE_HEATER.get(), SoundSource.BLOCKS, true, 1.0f, heaterPitch, x, y, z);
        }
    }

    @Override
    public void stopSound(int id) {
        if (!shouldPlaySound(id))
            soundsPlaying.remove(id);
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
        return id == SOUND_ON && active;
    }

    @Override
    public float getCurrentPitch(int id, float pitch) {
        return heaterPitch;
    }
}
