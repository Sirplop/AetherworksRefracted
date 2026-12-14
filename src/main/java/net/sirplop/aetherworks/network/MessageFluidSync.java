package net.sirplop.aetherworks.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.Aetherworks;

public class MessageFluidSync implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageFluidSync> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "fluid_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageFluidSync> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, msg -> msg.held,
            FluidStack.OPTIONAL_STREAM_CODEC, msg -> msg.fluid,
            ByteBufCodecs.VAR_INT, msg -> msg.capacity,
            MessageFluidSync::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public final ItemStack held;
    public final FluidStack fluid;
    public final int capacity;

    public MessageFluidSync(ItemStack held, FluidStack focus, int capacity) {
        this.held = held;
        this.fluid = focus;
        this.capacity = capacity;
    }

    public static void handle(MessageFluidSync msg, IPayloadContext ctx) {
        FluidHandlerItemStack stack = new FluidHandlerItemStack(AWRegistry.FLUID_CONTENT_COMPONENT, msg.held, msg.capacity);
        setFluid(stack, msg.fluid);
    }

    public static void setFluid(FluidHandlerItemStack held, FluidStack focus) {
        if (!held.getContainer().isEmpty()) {
            if (focus.isEmpty()) {
                held.drain(held.getTankCapacity(0), IFluidHandler.FluidAction.EXECUTE);
            } else {
                held.drain(held.getFluidInTank(0).getAmount(), IFluidHandler.FluidAction.EXECUTE);
                held.fill(focus, IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }
}
