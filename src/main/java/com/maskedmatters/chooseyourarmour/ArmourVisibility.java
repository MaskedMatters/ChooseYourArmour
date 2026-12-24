package com.maskedmatters.chooseyourarmour;

import java.util.Objects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.EquipmentSlot;

public record ArmourVisibility(boolean showHead, boolean showChest, boolean showLegs, boolean showFeet) {
	public static final ArmourVisibility ALL_VISIBLE = new ArmourVisibility(true, true, true, true);
	public static final ArmourVisibility ALL_HIDDEN = new ArmourVisibility(false, false, false, false);
	public static final EquipmentSlot[] ARMOUR_SLOTS = {
		EquipmentSlot.HEAD,
		EquipmentSlot.CHEST,
		EquipmentSlot.LEGS,
		EquipmentSlot.FEET
	};

	private static final int HEAD_BIT = 1;
	private static final int CHEST_BIT = 1 << 1;
	private static final int LEGS_BIT = 1 << 2;
	private static final int FEET_BIT = 1 << 3;

	public static final Codec<ArmourVisibility> CODEC = Objects.requireNonNull(
		RecordCodecBuilder.<ArmourVisibility>create(instance -> instance.group(
			Codec.BOOL.optionalFieldOf("head", true).forGetter(v -> Objects.requireNonNull(v).showHead()),
			Codec.BOOL.optionalFieldOf("chest", true).forGetter(v -> Objects.requireNonNull(v).showChest()),
			Codec.BOOL.optionalFieldOf("legs", true).forGetter(v -> Objects.requireNonNull(v).showLegs()),
			Codec.BOOL.optionalFieldOf("feet", true).forGetter(v -> Objects.requireNonNull(v).showFeet())
		).apply(instance, (head, chest, legs, feet) -> new ArmourVisibility(
			Boolean.TRUE.equals(head),
			Boolean.TRUE.equals(chest),
			Boolean.TRUE.equals(legs),
			Boolean.TRUE.equals(feet)
		)))
	);

	public static final StreamCodec<ByteBuf, ArmourVisibility> STREAM_CODEC = StreamCodec.<ByteBuf, ArmourVisibility>of(
		(buf, value) -> ByteBufCodecs.VAR_INT.encode(buf, value.toMask()),
		buf -> fromMask(ByteBufCodecs.VAR_INT.decode(buf))
	);

	public static ArmourVisibility all(boolean visible) {
		return visible ? ALL_VISIBLE : ALL_HIDDEN;
	}

	public static boolean isArmourSlot(EquipmentSlot slot) {
		return slot == EquipmentSlot.HEAD
			|| slot == EquipmentSlot.CHEST
			|| slot == EquipmentSlot.LEGS
			|| slot == EquipmentSlot.FEET;
	}

	public boolean isVisible(EquipmentSlot slot) {
		return switch (slot) {
			case HEAD -> this.showHead;
			case CHEST -> this.showChest;
			case LEGS -> this.showLegs;
			case FEET -> this.showFeet;
			default -> true;
		};
	}

	public boolean isHidden(EquipmentSlot slot) {
		return !this.isVisible(slot);
	}

	public boolean isAllVisible() {
		return this.showHead && this.showChest && this.showLegs && this.showFeet;
	}

	public ArmourVisibility withToggled(EquipmentSlot slot) {
		return switch (slot) {
			case HEAD -> new ArmourVisibility(!this.showHead, this.showChest, this.showLegs, this.showFeet);
			case CHEST -> new ArmourVisibility(this.showHead, !this.showChest, this.showLegs, this.showFeet);
			case LEGS -> new ArmourVisibility(this.showHead, this.showChest, !this.showLegs, this.showFeet);
			case FEET -> new ArmourVisibility(this.showHead, this.showChest, this.showLegs, !this.showFeet);
			default -> this;
		};
	}

	public int toMask() {
		int mask = 0;
		if (this.showHead) mask |= HEAD_BIT;
		if (this.showChest) mask |= CHEST_BIT;
		if (this.showLegs) mask |= LEGS_BIT;
		if (this.showFeet) mask |= FEET_BIT;
		return mask;
	}

	public static ArmourVisibility fromMask(int mask) {
		return new ArmourVisibility(
			(mask & HEAD_BIT) != 0,
			(mask & CHEST_BIT) != 0,
			(mask & LEGS_BIT) != 0,
			(mask & FEET_BIT) != 0
		);
	}
}
