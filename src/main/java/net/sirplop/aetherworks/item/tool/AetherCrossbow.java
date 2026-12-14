package net.sirplop.aetherworks.item.tool;

import com.rekindled.embers.api.item.IProjectileWeapon;
import com.rekindled.embers.util.EmberInventoryUtil;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.sirplop.aetherworks.AWConfig;
import net.sirplop.aetherworks.util.MoonlightRepair;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class AetherCrossbow extends CrossbowItem implements IProjectileWeapon {
    public AetherCrossbow(Properties pProperties) {
        super(pProperties);
    }
    /** Set to {@code true} when the crossbow is 20% charged. */
    private boolean startSoundPlayed = false;
    /** Set to {@code true} when the crossbow is 50% charged. */
    private boolean midLoadSoundPlayed = false;

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        MoonlightRepair.tryRepair(stack, world, entity, AWConfig.AETHERIC_STRENGTH.get());
        super.inventoryTick(stack, world, entity, slot, selected);
    }

    public @NotNull InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);
        if (isCharged(itemstack)) {
            performShooting(pLevel, pPlayer, itemstack, pHand);
            return InteractionResultHolder.consume(itemstack);
        } else if (pPlayer.getAbilities().instabuild || EmberInventoryUtil.getEmberTotal(pPlayer) > AWConfig.CROSSBOW_EMBER_USE.get()) {
            if (!isCharged(itemstack)) {
                this.startSoundPlayed = false;
                this.midLoadSoundPlayed = false;
                pPlayer.startUsingItem(pHand);
            }

            return InteractionResultHolder.consume(itemstack);
        } else {
            return InteractionResultHolder.fail(itemstack);
        }
    }
    @Override
    public void releaseUsing(ItemStack pStack, Level pLevel, LivingEntity pEntityLiving, int pTimeLeft) {
        int i = this.getUseDuration(pStack, pEntityLiving) - pTimeLeft;
        float f = getPowerForTime(i, pStack, pEntityLiving);
        if (f >= 1.0F && !isCharged(pStack) && tryLoadProjectiles(pEntityLiving, pStack)) {
            SoundSource soundsource = pEntityLiving instanceof Player ? SoundSource.PLAYERS : SoundSource.HOSTILE;
            pLevel.playSound(null, pEntityLiving.getX(), pEntityLiving.getY(), pEntityLiving.getZ(),
                    SoundEvents.CROSSBOW_LOADING_END, soundsource, 1.0F, 1.0F / (pLevel.getRandom().nextFloat() * 0.5F + 1.0F) + 0.2F);
        }
    }

    protected boolean tryLoadProjectiles(LivingEntity pShooter, ItemStack pCrossbowStack) {
        int i = 1;
        if (pShooter.level() instanceof ServerLevel serverLevel)
        {
            i = EnchantmentHelper.processProjectileCount(serverLevel, pCrossbowStack, pShooter, 1);
        }
        boolean playerFlag = pShooter instanceof Player;
        boolean creativeFlag = pShooter instanceof Player && ((Player)pShooter).getAbilities().instabuild;
        if (playerFlag && !loadProjectile(pShooter, AWConfig.CROSSBOW_EMBER_USE.get() * i,
                EmberInventoryUtil.getEmberTotal((Player)pShooter) > AWConfig.CROSSBOW_EMBER_USE.get() * i, creativeFlag))
            return false;
        else if (!loadProjectile(pShooter, 0,true, creativeFlag))
            return false; //hostiles don't require ember to shoot.

        List<ItemStack> projectiles = new ArrayList<>();
        for (int n = 0; n < i; n++)
            projectiles.add(new ItemStack(Items.ARROW));
        pCrossbowStack.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(projectiles));
        return true;
    }

    private static boolean loadProjectile(LivingEntity pShooter, double drain, boolean pHasAmmo, boolean pIsCreative) {
        if (!pHasAmmo && !pIsCreative)
            return false;

        if (pShooter instanceof Player player && !pIsCreative)
            EmberInventoryUtil.removeEmber(player, drain);
        return true;
    }

    private static float getPowerForTime(int pUseTime, ItemStack pCrossbowStack, LivingEntity pShooter) {
        float f = (float)pUseTime / (float)getChargeDuration(pCrossbowStack, pShooter);
        if (f > 1.0F) {
            f = 1.0F;
        }
        return f;
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int count) {
        if (!level.isClientSide) {
            ChargingSounds crossbowitem$chargingsounds = this.getChargingSounds(stack);
            float f = (float)(stack.getUseDuration(livingEntity) - count) / (float)getChargeDuration(stack, livingEntity);
            if (f < 0.2F) {
                this.startSoundPlayed = false;
                this.midLoadSoundPlayed = false;
            }

            if (f >= 0.2F && !this.startSoundPlayed) {
                this.startSoundPlayed = true;
                crossbowitem$chargingsounds.start().ifPresent((p_352849_) -> {
                    level.playSound((Player)null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), (SoundEvent)p_352849_.value(), SoundSource.PLAYERS, 0.5F, 1.0F);
                });
            }

            if (f >= 0.5F && !this.midLoadSoundPlayed) {
                this.midLoadSoundPlayed = true;
                crossbowitem$chargingsounds.mid().ifPresent((p_352855_) -> {
                    level.playSound((Player)null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), (SoundEvent)p_352855_.value(), SoundSource.PLAYERS, 0.5F, 1.0F);
                });
            }
        }
    }

    //Implemented in child classes.
    public void shootProjectile(Level level, LivingEntity entity, ItemStack stack, InteractionHand hand, float pSoundPitch, float rotation) {

    }

    public static void performShooting(Level pLevel, LivingEntity pShooter, ItemStack pCrossbowStack, InteractionHand hand) {

        ChargedProjectiles chargedprojectiles = (ChargedProjectiles)pCrossbowStack.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        if (chargedprojectiles != null && !chargedprojectiles.isEmpty()) {
            int count = chargedprojectiles.getItems().size();
            int start = (count / 2) * -10;
            for (int i = 0; i < count; i++)
            {
                int angle = start + (i * 10);
                ((AetherCrossbow)pCrossbowStack.getItem()).shootProjectile(pLevel, pShooter, pCrossbowStack, hand,0.0F, angle);
            }
        }
        onCrossbowShot(pLevel, pShooter, pCrossbowStack);
    }

    private static void onCrossbowShot(Level pLevel, LivingEntity pShooter, ItemStack pCrossbowStack) {
        if (pShooter instanceof ServerPlayer serverplayer) {
            CriteriaTriggers.SHOT_CROSSBOW.trigger(serverplayer, pCrossbowStack);
            serverplayer.awardStat(Stats.ITEM_USED.get(pCrossbowStack.getItem()));
        }
    }
    @Override
    public boolean isEnchantable(ItemStack pStack) {
        return true;
    }

    //Piercing does not work with ember projectiles, so disable the enchantment.
    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        if (enchantment.is(Enchantments.PIERCING))
            return false;
        return super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        for (Holder<Enchantment> holder : EnchantmentHelper.getEnchantmentsForCrafting(book).keySet())
            if (holder.is(Enchantments.PIERCING))
                return false;
        return super.isBookEnchantable(stack, book);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.matches(oldStack, newStack);
    }

    //hide the loaded projectiles; they're ember charges, not real arrows.
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag isAdvanced) {
    }

}
