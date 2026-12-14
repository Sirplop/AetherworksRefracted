package net.sirplop.aetherworks.fluid;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.rekindled.embers.fluidtypes.MoltenMetalFluidType;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.sirplop.aetherworks.Aetherworks;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.function.Consumer;

public class AWMoltenMetalFluidType extends MoltenMetalFluidType {
    public AWMoltenMetalFluidType(Properties properties, FluidInfo info) {
        super(properties, info);
        this.RENDER_OVERLAY = ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "textures/overlay/" + info.name + ".png");
        this.TEXTURE_STILL = ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "block/fluid/" + info.name + "_still");
        this.TEXTURE_FLOW = ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "block/fluid/" + info.name + "_flow");
        this.TEXTURE_OVERLAY = ResourceLocation.fromNamespaceAndPath(Aetherworks.MODID, "block/fluid/" + info.name + "_overlay");
    }

    public final ResourceLocation RENDER_OVERLAY;
    public final ResourceLocation TEXTURE_STILL;
    public final ResourceLocation TEXTURE_FLOW;
    public final ResourceLocation TEXTURE_OVERLAY;

    @Override
    public IClientFluidTypeExtensions createClientExtensions() {
        return new IClientFluidTypeExtensions() {
            @Override public @NotNull ResourceLocation getStillTexture() {
                return TEXTURE_STILL;
            }

            @Override public @NotNull ResourceLocation getFlowingTexture() {
                return TEXTURE_FLOW;
            }

            @Override
            public @NotNull Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor) {
                return FOG_COLOR;
            }

            @Override
            public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance, float partialTick, float nearDistance, float farDistance, FogShape shape) {
                RenderSystem.setShaderFogStart(fogStart);
                RenderSystem.setShaderFogEnd(fogEnd);
            }
        };
    }
}
