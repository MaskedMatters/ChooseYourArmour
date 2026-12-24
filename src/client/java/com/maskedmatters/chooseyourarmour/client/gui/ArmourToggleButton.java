package com.maskedmatters.chooseyourarmour.client.gui;

import com.maskedmatters.chooseyourarmour.ArmourVisibilityAttachment;
import com.maskedmatters.chooseyourarmour.ChooseYourArmour;
import com.maskedmatters.chooseyourarmour.network.ToggleArmourSlotPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import org.jspecify.annotations.Nullable;

public class ArmourToggleButton extends Button {
	public static final int STANDARD_WIDTH = 11;
	public static final int STANDARD_HEIGHT = 9;
	public static final int BADGE_WIDTH = 9;
	public static final int BADGE_HEIGHT = 7;

	private static final WidgetSprites VISIBLE_SPRITES = new WidgetSprites(
		ChooseYourArmour.id("widget/armour_visible"),
		ChooseYourArmour.id("widget/armour_visible"),
		ChooseYourArmour.id("widget/armour_visible_highlighted"),
		ChooseYourArmour.id("widget/armour_visible_highlighted")
	);

	private static final WidgetSprites HIDDEN_SPRITES = new WidgetSprites(
		ChooseYourArmour.id("widget/armour_hidden"),
		ChooseYourArmour.id("widget/armour_hidden"),
		ChooseYourArmour.id("widget/armour_hidden_highlighted"),
		ChooseYourArmour.id("widget/armour_hidden_highlighted")
	);

	private static final WidgetSprites BADGE_VISIBLE_SPRITES = new WidgetSprites(
		ChooseYourArmour.id("widget/armour_badge_visible"),
		ChooseYourArmour.id("widget/armour_badge_visible"),
		ChooseYourArmour.id("widget/armour_badge_visible_highlighted"),
		ChooseYourArmour.id("widget/armour_badge_visible_highlighted")
	);

	private static final WidgetSprites BADGE_HIDDEN_SPRITES = new WidgetSprites(
		ChooseYourArmour.id("widget/armour_badge_hidden"),
		ChooseYourArmour.id("widget/armour_badge_hidden"),
		ChooseYourArmour.id("widget/armour_badge_hidden_highlighted"),
		ChooseYourArmour.id("widget/armour_badge_hidden_highlighted")
	);

	private final AbstractContainerScreen<?> screen;
	private final EquipmentSlot slot;
	private final WidgetSprites visibleSprites;
	private final WidgetSprites hiddenSprites;
	private final boolean badgeOverlay;
	private @Nullable Boolean lastKnownVisible;

	private ArmourToggleButton(
		AbstractContainerScreen<?> screen,
		int x,
		int y,
		int width,
		int height,
		EquipmentSlot slot,
		WidgetSprites visibleSprites,
		WidgetSprites hiddenSprites,
		boolean badgeOverlay
	) {
		super(x, y, width, height, getSlotName(slot), button -> { }, DEFAULT_NARRATION);
		this.screen = screen;
		this.slot = slot;
		this.visibleSprites = visibleSprites;
		this.hiddenSprites = hiddenSprites;
		this.badgeOverlay = badgeOverlay;
		refreshTooltip(isSlotVisible());
	}

	public static ArmourToggleButton standard(AbstractContainerScreen<?> screen, int x, int y, EquipmentSlot slot) {
		return new ArmourToggleButton(
			screen, x, y, STANDARD_WIDTH, STANDARD_HEIGHT,
			slot, VISIBLE_SPRITES, HIDDEN_SPRITES, false
		);
	}

	public static ArmourToggleButton badge(AbstractContainerScreen<?> screen, int x, int y, EquipmentSlot slot) {
		return new ArmourToggleButton(
			screen, x, y, BADGE_WIDTH, BADGE_HEIGHT,
			slot, BADGE_VISIBLE_SPRITES, BADGE_HIDDEN_SPRITES, true
		);
	}

	public boolean isBadgeOverlay() {
		return this.badgeOverlay;
	}

	private boolean isCarryingItem() {
		return !this.screen.getMenu().getCarried().isEmpty();
	}

	@Override
	public boolean isActive() {
		return super.isActive() && !isCarryingItem();
	}

	@Override
	protected void handleCursor(GuiGraphicsExtractor guiGraphics) {
		if (this.isActive()) {
			super.handleCursor(guiGraphics);
		}
	}

	@Override
	protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
		if (this.isActive()) {
			super.extractTooltipForNextRenderPass(guiGraphics, mouseX, mouseY);
		}
	}

	@Override
	public void onPress(InputWithModifiers input) {
		toggle(input.hasShiftDown());
	}

	private void toggle(boolean applyToAll) {
		@Nullable LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || !ClientPlayNetworking.canSend(ToggleArmourSlotPayload.TYPE)) {
			return;
		}

		ArmourVisibilityAttachment.toggle(player, this.slot, applyToAll);
		ClientPlayNetworking.send(new ToggleArmourSlotPayload(this.slot, applyToAll));
		refreshTooltip(isSlotVisible());
		this.setFocused(false);
	}

	private boolean isSlotVisible() {
		@Nullable LocalPlayer player = Minecraft.getInstance().player;
		if (player == null) {
			return true;
		}
		return ArmourVisibilityAttachment.get(player).isVisible(this.slot);
	}

	private void refreshTooltip(boolean visible) {
		if (this.lastKnownVisible != null && this.lastKnownVisible == visible) {
			return;
		}
		this.lastKnownVisible = visible;
		String stateKey = visible
			? "choose-your-armour.tooltip.visible"
			: "choose-your-armour.tooltip.hidden";
		String hintKey = visible
			? "choose-your-armour.tooltip.shift_hide_all"
			: "choose-your-armour.tooltip.shift_show_all";
		Component state = Component.translatable(stateKey, getSlotName(this.slot));
		Component tooltip = Component.empty()
			.append(state)
			.append(Component.literal("\n"))
			.append(Component.translatable(hintKey).withStyle(ChatFormatting.GRAY));
		this.setMessage(state);
		this.setTooltip(Tooltip.create(tooltip));
	}

	private static Component getSlotName(EquipmentSlot slot) {
		return Component.translatable("choose-your-armour.slot." + slot.getName());
	}

	private void blitCurrentSprite(GuiGraphicsExtractor guiGraphics) {
		boolean visible = isSlotVisible();
		refreshTooltip(visible);

		WidgetSprites sprites = visible ? this.visibleSprites : this.hiddenSprites;
		boolean active = this.isActive();
		Identifier sprite = sprites.get(active, active && this.isHoveredOrFocused());
		guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, this.getX(), this.getY(), this.width, this.height);
	}

	public void extractBadgeSprite(GuiGraphicsExtractor guiGraphics) {
		if (this.visible) {
			blitCurrentSprite(guiGraphics);
		}
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
		if (this.badgeOverlay) {
			refreshTooltip(isSlotVisible());
			return;
		}
		blitCurrentSprite(guiGraphics);
	}
}
