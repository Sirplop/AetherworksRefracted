package net.sirplop.aetherworks.network;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.rekindled.embers.particle.GlowParticleOptions;
import com.rekindled.embers.util.Misc;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.sirplop.aetherworks.Aetherworks;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.function.Supplier;

public class MessageShieldParticle implements CustomPacketPayload {
    public final Vector3f point;
    public final float rotX;
    public final float rotY;
    public final byte numberOfParticles;
    public final int packedColor;

    public static final CustomPacketPayload.Type<MessageShieldParticle> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "shield_particle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessageShieldParticle> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VECTOR3F, msg -> msg.point,
            ByteBufCodecs.FLOAT, msg -> msg.rotX,
            ByteBufCodecs.FLOAT, msg -> msg.rotY,
            ByteBufCodecs.BYTE, msg -> msg.numberOfParticles,
            ByteBufCodecs.INT, msg -> msg.packedColor,
            MessageShieldParticle::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public MessageShieldParticle(Vector3f point, float rotX, float rotY, byte numberOfParticles, int packedColor) {
        this.numberOfParticles = numberOfParticles;
        this.packedColor = packedColor;
        this.point = point;
        this.rotX = rotX;
        this.rotY = rotY;
    }

    @OnlyIn(Dist.CLIENT)
    public static void handle(MessageShieldParticle msg, IPayloadContext ctx) {
        Level level = ctx.player().level();

        PoseStack poseStack = new PoseStack();
        poseStack.translate(msg.point.x, msg.point.y, msg.point.z);
        poseStack.mulPose(Axis.ZP.rotationDegrees(0));
        poseStack.mulPose(Axis.YP.rotation((float)-Math.toRadians(msg.rotY)));
        poseStack.mulPose(Axis.XP.rotation((float)Math.toRadians(msg.rotX)));
        Matrix4f matrix4f = poseStack.last().pose();

        Vector3f color = Misc.colorFromInt(msg.packedColor);
        GlowParticleOptions glow = new GlowParticleOptions(color, 1.25f, 10);
        double rotInc = (Math.PI * 2) / (double)msg.numberOfParticles;
        double randStart = level.random.nextFloat() * (0.087);

        for (int i = 0; i < msg.numberOfParticles; i++) {
            float x = (float)Math.cos((rotInc * i) + randStart);
            float y = (float)Math.sin((rotInc * i) + randStart);

            Vector3f point = matrix4f.transformPosition(new Vector3f(x, y,  0));
            Vector3f speed = matrix4f.transformDirection(new Vector3f(x * 0.25f, y, -0.5f));
            level.addParticle(glow, false, point.x, point.y, point.z,
                    speed.x, speed.y, speed.z);
        }
    }
}
