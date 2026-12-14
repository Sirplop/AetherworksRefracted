package net.sirplop.aetherworks.blockentity;

import com.rekindled.embers.particle.VaporParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.datagen.AWBlockTags;
import net.sirplop.aetherworks.datagen.AWFluidTags;
import net.sirplop.aetherworks.datagen.AWSounds;

public class ForgeCoolerBlockEntity  extends HeaterBaseBlockEntity{
    public ForgeCoolerBlockEntity(BlockPos pos, BlockState state) {
        super(AWRegistry.FORGE_COOLER_BLOCK_ENTITY.get(), pos, state, -500, 1000,
                Fluids.WATER, AWBlockTags.FORGE_COOLER_BELOW, AWFluidTags.FORGE_COOLER_BELOW,
                true, 1000, true, 200, SoundEvents.LAVA_EXTINGUISH );
    }

    @Override
    public void onForgeTick(IForge forge) {
        boolean prevActive = active;
        super.onForgeTick(forge);
        if (active && !prevActive && level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(VaporParticleOptions.VAPOR,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 0.75, worldPosition.getZ() + 0.5,
                    48, 0.1, 0.25, 0.1, 0.3);
        }
    }
}
