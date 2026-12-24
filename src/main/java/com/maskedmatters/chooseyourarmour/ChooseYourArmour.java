package com.maskedmatters.chooseyourarmour;

import com.maskedmatters.chooseyourarmour.network.ToggleArmourSlotPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;

public class ChooseYourArmour implements ModInitializer {
	public static final String MOD_ID = "choose-your-armour";

	@Override
	public void onInitialize() {
		ArmourVisibilityAttachment.register();

		PayloadTypeRegistry.serverboundPlay().register(
			ToggleArmourSlotPayload.TYPE,
			ToggleArmourSlotPayload.STREAM_CODEC
		);

		ServerPlayNetworking.registerGlobalReceiver(ToggleArmourSlotPayload.TYPE, (payload, context) -> {
			EquipmentSlot slot = payload.slot();
			if (!ArmourVisibility.isArmourSlot(slot)) {
				return;
			}

			ServerPlayer player = context.player();
			ArmourVisibilityAttachment.toggle(player, slot, payload.applyToAll());
			if (payload.applyToAll()) {
				ArmourVisibilitySync.syncAllArmourToTrackers(player);
			} else {
				ArmourVisibilitySync.syncSlotToTrackers(player, slot);
			}
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
