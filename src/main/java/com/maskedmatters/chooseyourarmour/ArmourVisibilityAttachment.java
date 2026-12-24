package com.maskedmatters.chooseyourarmour;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public final class ArmourVisibilityAttachment {
	public static final AttachmentType<ArmourVisibility> TYPE = AttachmentRegistry.<ArmourVisibility>create(
		ChooseYourArmour.id("armour_visibility"),
		builder -> builder
			.initializer(() -> ArmourVisibility.ALL_VISIBLE)
			.persistent(ArmourVisibility.CODEC)
			.copyOnDeath()
			.syncWith(ArmourVisibility.STREAM_CODEC, AttachmentSyncPredicate.targetOnly())
	);

	private ArmourVisibilityAttachment() {
	}

	public static void register() {
		// Triggers static initialization of the attachment type.
	}

	public static ArmourVisibility get(Player player) {
		@Nullable ArmourVisibility attached = player.getAttached(TYPE);
		return attached != null ? attached : ArmourVisibility.ALL_VISIBLE;
	}

	public static boolean isHidden(Player player, EquipmentSlot slot) {
		return ArmourVisibility.isArmourSlot(slot) && get(player).isHidden(slot);
	}

	public static ArmourVisibility setAll(Player player, boolean visible) {
		ArmourVisibility updated = ArmourVisibility.all(visible);
		player.setAttached(TYPE, updated);
		return updated;
	}

	public static ArmourVisibility toggle(Player player, EquipmentSlot slot) {
		ArmourVisibility updated = get(player).withToggled(slot);
		player.setAttached(TYPE, updated);
		return updated;
	}

	public static ArmourVisibility toggle(Player player, EquipmentSlot slot, boolean applyToAll) {
		if (applyToAll) {
			return setAll(player, !get(player).isVisible(slot));
		}
		return toggle(player, slot);
	}
}
