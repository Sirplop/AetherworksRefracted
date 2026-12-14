package net.sirplop.aetherworks.item.tool;

import com.rekindled.embers.particle.GlowParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.sirplop.aetherworks.util.AetheriumTiers;
import net.sirplop.aetherworks.util.Utils;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

public class HoneyHoe extends AOEEmberHoeItem {
    public HoneyHoe(Properties pProperties) {
        super(-2f, 0, AetheriumTiers.AETHERIUM, BlockTags.MINEABLE_WITH_HOE, pProperties);
    }

    private final GlowParticleOptions particle = new GlowParticleOptions(getParticleColor(), 1, 15);

    @Override
    public Vector3f getParticleColor() {
        return new Vector3f(0.90f, 0.70F, 0.26F);
    }

    @Override
    public @NotNull InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target.level() instanceof ServerLevel level) {
            if (hand == InteractionHand.MAIN_HAND && target instanceof Animal animal) {
                if (animal.getAge() == 0 && animal.canFallInLove() && Utils.hasEnoughDurability(stack, 5)) {
                    animal.setInLove(player);
                    if (!player.isCreative())
                        stack.hurtAndBreak(5, (ServerPlayer) player, EquipmentSlot.MAINHAND);
                    Vec3 pos = target.position();
                    level.sendParticles(particle,
                            pos.x,
                            pos.y + (animal.getBoundingBox().getYsize() * 0.5),
                            pos.z,
                            32, 0.5f, 0.5f, 0.5f, 0.5f);

                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }

    //Hits on animals are handled by AWEvents.honeyHoePacify, which cancels the damage
    //entirely so the animal doesn't flash, get knocked back, or panic.
}
