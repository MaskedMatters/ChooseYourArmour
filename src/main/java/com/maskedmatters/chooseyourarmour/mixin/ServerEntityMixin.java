package com.maskedmatters.chooseyourarmour.mixin;

import java.util.Objects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.maskedmatters.chooseyourarmour.ArmourVisibilityAttachment;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
	@WrapOperation(
		method = "sendPairingData",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/entity/LivingEntity;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"
		)
	)
	private ItemStack chooseYourArmour$hideArmourOnPairing(
		LivingEntity entity,
		EquipmentSlot slot,
		Operation<ItemStack> original
	) {
		if (entity instanceof ServerPlayer player && ArmourVisibilityAttachment.isHidden(player, slot)) {
			return ItemStack.EMPTY;
		}
		return Objects.requireNonNull(original.call(entity, slot));
	}
}
