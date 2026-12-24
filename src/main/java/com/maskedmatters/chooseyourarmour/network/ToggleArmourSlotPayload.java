package com.maskedmatters.chooseyourarmour.network;

import com.maskedmatters.chooseyourarmour.ChooseYourArmour;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.EquipmentSlot;

public record ToggleArmourSlotPayload(EquipmentSlot slot, boolean applyToAll) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ToggleArmourSlotPayload> TYPE =
		new CustomPacketPayload.Type<>(ChooseYourArmour.id("toggle_armour_slot"));

	public static final StreamCodec<ByteBuf, ToggleArmourSlotPayload> STREAM_CODEC = StreamCodec.<ByteBuf, ToggleArmourSlotPayload>of(
		(buf, payload) -> {
			EquipmentSlot.STREAM_CODEC.encode(buf, payload.slot());
			buf.writeBoolean(payload.applyToAll());
		},
		buf -> {
			EquipmentSlot slot = EquipmentSlot.STREAM_CODEC.decode(buf);
			if (slot == null) {
				throw new IllegalStateException("Decoded null EquipmentSlot");
			}
			boolean applyToAll = buf.readBoolean();
			return new ToggleArmourSlotPayload(slot, applyToAll);
		}
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
