package net.sirplop.aetherworks.blockentity;

import com.rekindled.embers.api.capabilities.EmbersCapabilities;
import com.rekindled.embers.api.power.IEmberCapability;
import com.rekindled.embers.blockentity.FluidHandlerBlockEntity;
import com.rekindled.embers.power.DefaultEmberCapability;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.NotNull;

public class HeaterBaseBlockEntity extends FluidHandlerBlockEntity implements IForgePart {
    public HeaterBaseBlockEntity(BlockEntityType<?> pType, BlockPos pos, BlockState state,
                                 int heatPerOperation, int fluidPerOperation, @NotNull Fluid fluid, @NotNull TagKey<Block> belowBlocksAllowed,
                                 @NotNull TagKey<Fluid> belowFluidsAllowed, boolean consumeBelowBlock, double emberPerOperation,
                                 boolean instantHeat, double cooldown, SoundEvent sound) {
        super(pType, pos, state);
        this.heatPerOperation = heatPerOperation;
        this.fluidPerOperation = fluidPerOperation;
        this.tankFluid = fluid;
        this.belowBlocksAllowed = belowBlocksAllowed;
        this.belowFluidsAllowed = belowFluidsAllowed;
        this.consumesBelowBlock = consumeBelowBlock;
        this.emberPerOperation = emberPerOperation;
        this.instantHeat = instantHeat;
        this.sound = sound;
        this.cooldownSet =  cooldown;

        this.emberCapability.setEmberCapacity(1000);
        this.emberCapability.setEmber(0);

        this.tank.setCapacity(2000);
    }

    public final double emberPerOperation;
    public final int heatPerOperation;
    public final boolean consumesBelowBlock;
    public final TagKey<Block> belowBlocksAllowed;
    public final TagKey<Fluid> belowFluidsAllowed;
    public final int fluidPerOperation;
    public final Fluid tankFluid;
    public final boolean instantHeat;
    public final SoundEvent sound;
    public final double cooldownSet;

    protected double cooldown;
    public boolean active = false;

    protected Block currentBelowBlock;
    protected Fluid currentBelowFluid;
    protected boolean currentPasses;

    public IEmberCapability emberCapability = new DefaultEmberCapability() {
        @Override
        public void onContentsChanged() {
            super.onContentsChanged();
            HeaterBaseBlockEntity.this.setChanged();
        }
    };

    @Override
    public boolean isTopPart() {
        return false;
    }

    @Override
    public boolean isInvalid() {
        return (level != null ? level.getBlockEntity(getBlockPos()) : null) == null;
    }

    @Override
    public void onForgeTick(IForge forge) {
        if (getLevel().isClientSide())
            return;

        --this.cooldown;
        boolean ran = false;

        if (cooldown <= 0 && level.hasNeighborSignal(getBlockPos())) {
            Block belowBlock = level.getBlockState(getBlockPos().below()).getBlock();
            Fluid belowFluid = level.getFluidState(getBlockPos().below()).getType();

            if (belowBlock != currentBelowBlock || belowFluid != currentBelowFluid) {
                currentBelowFluid = belowFluid;
                currentBelowBlock = belowBlock;
                currentPasses = belowBlock.defaultBlockState().getTags().anyMatch((pred) -> pred == belowBlocksAllowed)
                        || belowFluid.defaultFluidState().getTags().anyMatch((pred) -> pred == belowFluidsAllowed);
            }

            if (currentPasses) {
                FluidStack tankReq = new FluidStack(tankFluid, fluidPerOperation);

                if (tank.drain(tankReq, IFluidHandler.FluidAction.SIMULATE).getAmount() == fluidPerOperation &&
                    emberCapability.removeAmount(emberPerOperation, false) == emberPerOperation)
                {
                    if (consumesBelowBlock)
                        level.setBlock(getBlockPos().below(), Blocks.AIR.defaultBlockState(), 1 | 2);

                    this.tank.drain(tankReq, IFluidHandler.FluidAction.EXECUTE);
                    this.emberCapability.removeAmount(emberPerOperation, true);
                    forge.transferHeat(heatPerOperation, instantHeat);
                    cooldown = cooldownSet;
                    ran = true;

                    if (sound != null) {
                        level.playSound(null, getBlockPos(), sound, SoundSource.BLOCKS, 0.1f, 0.25f + level.random.nextFloat() * 0.5f);
                    }

                    if (forge.getHeatCapability().getHeat() < 0)
                    {
                        forge.getHeatCapability().setHeat(0);
                    }
                }
            }
        }

        if (active != ran) {
            active = ran;
            if (level instanceof ServerLevel serverLevel)
                serverLevel.getChunkSource().blockChanged(getBlockPos());
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag nbt = super.getUpdateTag(registries);
        emberCapability.writeToNBT(nbt);
        nbt.putBoolean("active", active);
        return nbt;
    }
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        // Will get tag from #getUpdateTag
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.loadAdditional(nbt, registries);
        emberCapability.deserializeNBT(nbt);
        active = nbt.getBoolean("active");
    }

    @Override
    public void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
        super.saveAdditional(nbt, registries);
        emberCapability.writeToNBT(nbt);
    }
}
