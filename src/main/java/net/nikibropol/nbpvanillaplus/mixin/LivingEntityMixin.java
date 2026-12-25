package net.nikibropol.nbpvanillaplus.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.nikibropol.nbpvanillaplus.NBPVanillaPlus;
import net.nikibropol.nbpvanillaplus.config.ModConfig;
import net.nikibropol.nbpvanillaplus.item.ModItems;
import net.nikibropol.nbpvanillaplus.tags.ModTags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
    private void blockDarknessWithEchoChestplate(MobEffectInstance newEffect, CallbackInfoReturnable<Boolean> ci) {
        LivingEntity livingEntity = (LivingEntity) (Object) this;
        if (newEffect.is(MobEffects.DARKNESS)
                && livingEntity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ECHO_CHESTPLATE)) {
            ci.setReturnValue(false);
        }
    }
    @Unique
    private static final Identifier NBP_PATH_SPEED_ID =
            Identifier.fromNamespaceAndPath(NBPVanillaPlus.MOD_ID, "path_speed");
    @Unique
    private static final double NBP_PATH_SPEED_BONUS = 0.25;

    @Inject(method = "onChangedBlock", at = @At("TAIL"))
    private void nbp$pathSpeed(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        AttributeInstance speed = self.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;

        speed.removeModifier(NBP_PATH_SPEED_ID);
        ModConfig.Tweaks config = ModConfig.get().tweaks;

        // speed from Paths only for list below
        boolean canUsePaths = self instanceof Player
                || self instanceof AbstractVillager
                || self instanceof IronGolem
                || (self instanceof Mob mob && mob.isSaddled());
        if (!config.pathSpeedBoost || !canUsePaths) return;

        if (self.getBlockStateOn().is(ModTags.Blocks.SPEED_PATHS)) {
            speed.addTransientModifier(new AttributeModifier(NBP_PATH_SPEED_ID,
                    NBP_PATH_SPEED_BONUS, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }
}
