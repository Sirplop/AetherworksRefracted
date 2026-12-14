package net.sirplop.aetherworks.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.rekindled.embers.datagen.EmbersItemTags;
import com.rekindled.embers.gui.GuiCodex;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.sirplop.aetherworks.AWRegistry;
import net.sirplop.aetherworks.Aetherworks;
import net.sirplop.aetherworks.api.item.IHudFocus;
import net.sirplop.aetherworks.augment.AetherPlatingAugment;
import net.sirplop.aetherworks.blockentity.render.RenderLexiconReceptacle;
import net.sirplop.aetherworks.util.AetheriometerUtil;
import net.sirplop.aetherworks.util.Utils;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = Aetherworks.MODID, value = Dist.CLIENT)
public class AWClientEvents {

    public static final LayeredDraw.Layer INGAME_OVERLAY = AWClientEvents::renderIngameOverlay;
    public static final LayeredDraw.Layer PLATING_ARMOR_OVERLAY = AWClientEvents::renderPlatingArmorOverlay;

    public static ResourceLocation SHOVEL_SELECT = ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "textures/gui/shovel_overlay.png");
    public static ResourceLocation PLATING_ARMOR = ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "textures/gui/plating_armor.png");
    public static ResourceLocation PLATING_ARMOR_HALF = ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "textures/gui/plating_armor_half.png");

    public static ResourceLocation GAUGE = ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "textures/gui/aetheriometer_overlay.png");
    public static ResourceLocation GAUGE_COLOR = ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "textures/gui/aetheriometer_underlay.png");
    public static ResourceLocation GAUGE_POINTER = ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "textures/gui/aetheriometer_pointer.png");

    public static final ModelResourceLocation LEXICON_FILL_MODEL =
            ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "block/lexicon_receptacle_fill"));

    public static double gaugeAngle = 0;
    public static int ticks = 0;
    public static double prevT = 0;

    public static RandomSource random = RandomSource.create();

    public static Component overlayMessage = null;
    public static int overlayMessageTicks = 0;

    public static void setGlowingOverlayMessage(Component message) {
        overlayMessage = message;
        overlayMessageTicks = 100;
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "ingame_overlay"), INGAME_OVERLAY);
        event.registerAbove(VanillaGuiLayers.ARMOR_LEVEL, ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "plating_armor_overlay"), PLATING_ARMOR_OVERLAY);
    }

    @SubscribeEvent
    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(LEXICON_FILL_MODEL);
    }

    @SubscribeEvent
    public static void afterModelBake(ModelEvent.BakingCompleted event) {
        RenderLexiconReceptacle.lexicon = event.getModels().get(LEXICON_FILL_MODEL);
    }

    @SubscribeEvent
    public static void debugMeteorReport(PlayerInteractEvent.LeftClickEmpty event) {
        if (!event.getItemStack().is(AWRegistry.DEBUG_METEOR.get()))
            return;
        Player player = event.getEntity();
        ChunkPos pos = new ChunkPos(player.getOnPos());
        player.sendSystemMessage(Component.literal(
                "Aetheriometer data in chunk (" + pos.x + ", " + pos.z + "): " + AetheriometerUtil.getData(player.level(), pos)));
    }

    public static void renderIngameOverlay(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui)
            return;

        Player player = mc.player;
        if (player == null)
            return;

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
        ticks++;

        if (overlayMessage != null && overlayMessageTicks > 0) {
            overlayMessageTicks--;
            float fade = Math.min(1f, overlayMessageTicks / 20f);
            Font font = mc.font;
            int x = width / 2 - font.width(overlayMessage) / 2;
            int y = height - 68;
            int textColor = ((int) (0xA8 * fade) << 24) | 0xA8A8A8;
            graphics.drawString(font, overlayMessage, x, y, textColor, true);
            GuiCodex.drawTextGlowingAura(font, graphics, overlayMessage.getVisualOrderText(), x, y, fade);
        }

        if (!player.getMainHandItem().isEmpty() && player.getMainHandItem().getItem() instanceof IHudFocus held) {

            int x = width / 2 + 110;
            int y = height - 11;

            graphics.pose().pushPose();

            graphics.blit(SHOVEL_SELECT, x - 11, y - 11, 0, 0, 0, 22, 22, 22, 22);
            ItemStack focus = held.getFocus(player.getMainHandItem());
            if (focus != null && !focus.isEmpty()) {
                graphics.renderFakeItem(focus, x - 8, y - 8);
                if (held.showAmount()) {
                    Font fontRenderer = mc.font;
                    graphics.drawCenteredString(fontRenderer, Integer.toString(focus.getCount()), x, y - 20, 0xFFFFFF);
                }
            }

            graphics.pose().popPose(); // the original pushed here and never popped
        }

        if (player.getMainHandItem().getItem() == AWRegistry.AETHERIOMETER.get() || (player.getOffhandItem().getItem() == AWRegistry.AETHERIOMETER.get() && !player.getMainHandItem().is(EmbersItemTags.GAUGE_OVERLAY))) {
            renderAetheriometer(graphics, player, partialTicks, width, height);
        }
    }

    public static void renderPlatingArmorOverlay(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.gameMode == null || !mc.gameMode.canHurtPlayer())
            return;
        if (!(mc.getCameraEntity() instanceof Player player))
            return;

        AttributeInstance armorAttribute = player.getAttribute(Attributes.ARMOR);
        AttributeModifier platingModifier = armorAttribute != null ? armorAttribute.getModifier(AetherPlatingAugment.ARMOR) : null;
        int armor = player.getArmorValue();
        if (platingModifier == null || platingModifier.amount() <= 0 || armor <= 0)
            return;

        //plating is applied as an ADD_MULTIPLIED_TOTAL modifier; recover the unmultiplied value to get the plating share
        int platingArmor = armor - Math.round((float) (armor / (1.0 + platingModifier.amount())));
        if (platingArmor <= 0)
            return;

        int platingIcons = Math.min(10, Mth.ceil(platingArmor / 2.0));

        int x = graphics.guiWidth() / 2 - 91;
        int y = graphics.guiHeight() - mc.gui.leftHeight + 10;

        RenderSystem.enableBlend();
        for (int k = 0; k < platingIcons; k++) {
            boolean half = platingArmor - k * 2 == 1;
            graphics.blit(half ? PLATING_ARMOR_HALF : PLATING_ARMOR, x + k * 8, y, 0, 0, 0, 9, 9, 9, 9);
        }
        RenderSystem.disableBlend();
    }

    public static void renderAetheriometer(GuiGraphics graphics, Player player, float partialTicks, int width, int height) {
        if (player == null)
            return;

        int x = width / 2;
        int y = height / 2;

        double ratioRaw = AetheriometerUtil.getAverageInSurroundings(player.level(), player.getOnPos(), 4) / 60d;
        double ratio = Math.min(1, ratioRaw);
        if (gaugeAngle == 0) {
            gaugeAngle = 75.0 + 210.0 * ratio;
        } else {
            gaugeAngle = gaugeAngle * 0.99 + 0.01 * (75.0 + 210.0 * ratio);
            if (ratioRaw > 1.25d && gaugeAngle > 275) { //shake-a shake-a
                gaugeAngle += (random.nextFloat() - 0.4) * (ratio - 0.25) * 2.5;
                gaugeAngle = Math.max(275, Math.min(300, gaugeAngle));
            }
        }

        graphics.pose().pushPose();
        if (gaugeAngle > 0) { //90% of the time we don't even need to render the color background.
            Vec3 startColor = new Vec3(33f / 255f, 178 / 255f, 1f);
            Vec3 endColor = new Vec3(135f / 255f, 223 / 255f, 1f);

            double colorRatio = Math.clamp(gaugeAngle / 285d, 0, 1);
            double t = Math.abs((((ticks % 120) * 2) / 120d) - 1);
            double tChange = (t - prevT) * Utils.mix(0.01, 1, colorRatio);
            double tReal = Math.max(0, Math.min(1, prevT + tChange));
            Vec3 color = startColor.lerp(endColor, tReal);
            prevT = tReal;

            colorBlit(graphics, GAUGE_COLOR, x - 16, y - 16, 0, 32, 32, 0, 0, 32, 32, color, (float) colorRatio);
        }

        RenderSystem.enableBlend();
        graphics.blit(GAUGE, x - 16, y - 16, 0, 0, 0, 32, 32, 32, 32);
        
        graphics.pose().translate(x - 2, y, 0);
        graphics.pose().mulPose(Axis.ZP.rotationDegrees((float) gaugeAngle));
        graphics.pose().translate(-2.5, -2.5, 0);

        graphics.blit(GAUGE_POINTER, 0, 0, 0, 0, 0, 12, 5, 16, 16);

        RenderSystem.disableBlend();
        graphics.pose().popPose();
    }

    private static void colorBlit(GuiGraphics graphics, ResourceLocation pAtlasLocation, int pX, int pY, int pBlitOffset, int pUWidth, int pVHeight, float pUOffset, float pVOffset, int pTextureWidth, int pTextureHeight, Vec3 color, float alpha) {
        innerColorBlit(graphics, pAtlasLocation, pX, pX + pUWidth, pY, pY + pVHeight, pBlitOffset, (pUOffset + 0.0F) / (float) pTextureWidth, (pUOffset + (float) pUWidth) / (float) pTextureWidth, (pVOffset + 0.0F) / (float) pTextureHeight, (pVOffset + (float) pVHeight) / (float) pTextureHeight,
                (float) color.x, (float) color.y, (float) color.z, alpha);
    }

    private static void innerColorBlit(GuiGraphics graphics, ResourceLocation pAtlasLocation, int pX1, int pX2, int pY1, int pY2, int pBlitOffset, float pMinU, float pMaxU, float pMinV, float pMaxV, float r, float g, float b, float a) {
        VertexConsumer vertexconsumer = graphics.bufferSource().getBuffer(RenderType.text(pAtlasLocation));
        Matrix4f matrix4f = graphics.pose().last().pose();

        vertexconsumer.addVertex(matrix4f, (float) pX1, (float) pY1, (float) pBlitOffset).setColor(r, g, b, a).setUv(pMinU, pMinV).setUv2(240, 240);
        vertexconsumer.addVertex(matrix4f, (float) pX1, (float) pY2, (float) pBlitOffset).setColor(r, g, b, a).setUv(pMinU, pMaxV).setUv2(240, 240);
        vertexconsumer.addVertex(matrix4f, (float) pX2, (float) pY2, (float) pBlitOffset).setColor(r, g, b, a).setUv(pMaxU, pMaxV).setUv2(240, 240);
        vertexconsumer.addVertex(matrix4f, (float) pX2, (float) pY1, (float) pBlitOffset).setColor(r, g, b, a).setUv(pMaxU, pMinV).setUv2(240, 240);
        graphics.bufferSource().endBatch(RenderType.text(pAtlasLocation));
    }
}
