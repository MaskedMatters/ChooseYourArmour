package com.maskedmatters.chooseyourarmour.client.mixin;

import com.maskedmatters.chooseyourarmour.ArmourVisibilityAttachment;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HumanoidMobRenderer.class)
public abstract class HumanoidMobRendererMixin {
	@Inject(method = "getEquipmentIfRenderable", at = @At("HEAD"), cancellable = true)
	private static void chooseYourArmour$hideLocalPlayerArmour(
		LivingEntity entity,
		EquipmentSlot slot,
		CallbackInfoReturnable<ItemStack> cir
	) {
		if (entity instanceof Player player && ArmourVisibilityAttachment.isHidden(player, slot)) {
			cir.setReturnValue(ItemStack.EMPTY);
		}
	}
}
