package com.maskedmatters.chooseyourarmour;

import java.util.ArrayList;
import java.util.List;

import com.mojang.datafixers.util.Pair;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ArmourVisibilitySync {
	private ArmourVisibilitySync() {
	}

	public static void syncSlotToTrackers(ServerPlayer player, EquipmentSlot slot) {
		if (!(player.level() instanceof ServerLevel level)) {
			return;
		}

		ItemStack visibleStack = ArmourVisibilityAttachment.isHidden(player, slot)
			? ItemStack.EMPTY
			: player.getItemBySlot(slot).copy();

		List<Pair<EquipmentSlot, ItemStack>> slots = new ArrayList<>(1);
		slots.add(new Pair<EquipmentSlot, ItemStack>(slot, visibleStack));
		ClientboundSetEquipmentPacket packet = new ClientboundSetEquipmentPacket(player.getId(), slots);
		level.getChunkSource().sendToTrackingPlayers(player, packet);
	}

	public static void syncAllArmourToTrackers(ServerPlayer player) {
		if (!(player.level() instanceof ServerLevel level)) {
			return;
		}

		ArmourVisibility visibility = ArmourVisibilityAttachment.get(player);
		List<Pair<EquipmentSlot, ItemStack>> slots = new ArrayList<>(ArmourVisibility.ARMOUR_SLOTS.length);
		for (EquipmentSlot slot : ArmourVisibility.ARMOUR_SLOTS) {
			if (slot == null) {
				continue;
			}
			ItemStack visibleStack = visibility.isHidden(slot)
				? ItemStack.EMPTY
				: player.getItemBySlot(slot).copy();
			slots.add(new Pair<EquipmentSlot, ItemStack>(slot, visibleStack));
		}
		ClientboundSetEquipmentPacket packet = new ClientboundSetEquipmentPacket(player.getId(), slots);
		level.getChunkSource().sendToTrackingPlayers(player, packet);
	}

	public static List<Pair<EquipmentSlot, ItemStack>> filterEquipmentForTrackers(
		ServerPlayer player,
		List<Pair<EquipmentSlot, ItemStack>> equipment
	) {
		ArmourVisibility visibility = ArmourVisibilityAttachment.get(player);
		if (visibility.isAllVisible()) {
			return equipment;
		}

		List<Pair<EquipmentSlot, ItemStack>> filtered = new ArrayList<>(equipment.size());
		for (Pair<EquipmentSlot, ItemStack> entry : equipment) {
			EquipmentSlot slot = entry.getFirst();
			if (slot != null && visibility.isHidden(slot)) {
				filtered.add(new Pair<EquipmentSlot, ItemStack>(slot, ItemStack.EMPTY));
			} else {
				filtered.add(entry);
			}
		}
		return filtered;
	}
}
