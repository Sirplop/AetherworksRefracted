package net.sirplop.aetherworks.network;

import com.rekindled.embers.particle.GlowParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.sirplop.aetherworks.Aetherworks;
import org.joml.Vector3f;

public class MessageHarvestNode implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessageHarvestNode> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "harvest_node"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageHarvestNode> STREAM_CODEC =
            StreamCodec.ofMember(MessageHarvestNode::encode, MessageHarvestNode::decode);

    private final int stateID;
    private final BlockPos pos;

    public MessageHarvestNode(BlockState state, BlockPos pos) {
        this(Block.getId(state), pos);
    }

    public MessageHarvestNode(int stateID, BlockPos pos) {
        this.stateID = stateID;
        this.pos = pos;
    }

    public BlockPos getPos() { return pos; }
    public int getStateID() { return stateID; }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void encode(MessageHarvestNode msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.stateID);
        buf.writeBlockPos(msg.pos);
    }

    public static MessageHarvestNode decode(FriendlyByteBuf buf) {
        return new MessageHarvestNode(buf.readInt(), buf.readBlockPos());
    }

    private static final GlowParticleOptions GLOW = new GlowParticleOptions(new Vector3f(0, 0.72F, 0.95F), 1.0F, 100);

    // Clientbound only: ctx.player() is the client player, so its level is the client level.
    public static void handle(MessageHarvestNode msg, IPayloadContext ctx) {
        Level level = ctx.player().level();
        final BlockParticleOption block = new BlockParticleOption(ParticleTypes.BLOCK, Block.stateById(msg.getStateID()));
        for (int i = 0; i < 10; ++i) {
            level.addParticle(GLOW,
                    msg.getPos().getX() + level.random.nextFloat(),
                    msg.getPos().getY() + level.random.nextFloat(),
                    msg.getPos().getZ() + level.random.nextFloat(),
                    level.random.nextFloat() - level.random.nextFloat() / 10f,
                    level.random.nextFloat() - level.random.nextFloat() / 10f,
                    level.random.nextFloat() - level.random.nextFloat() / 10f);
            level.addParticle(block,
                    msg.getPos().getX() + level.random.nextFloat(),
                    msg.getPos().getY() + level.random.nextFloat(),
                    msg.getPos().getZ() + level.random.nextFloat(),
                    0, 0, 0);
        }
    }
}