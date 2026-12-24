package com.maskedmatters.chooseyourarmour.mixin;

import java.util.List;

import com.maskedmatters.chooseyourarmour.ArmourVisibilitySync;
import com.mojang.datafixers.util.Pair;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@ModifyVariable(method = "updatePlayersWithNewEquipment", at = @At("HEAD"), argsOnly = true)
	private List<Pair<EquipmentSlot, ItemStack>> chooseYourArmour$filterEquipmentUpdates(
		List<Pair<EquipmentSlot, ItemStack>> equipment
	) {
		if ((Object) this instanceof ServerPlayer player) {
			return ArmourVisibilitySync.filterEquipmentForTrackers(player, equipment);
		}
		return equipment;
	}
}
