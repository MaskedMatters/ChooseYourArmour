package com.maskedmatters.chooseyourarmour.client.gui;

import java.util.ArrayList;
import java.util.List;

import com.maskedmatters.chooseyourarmour.client.mixin.AbstractContainerScreenAccessor;
import com.maskedmatters.chooseyourarmour.network.ToggleArmourSlotPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.EquipmentSlot;

public final class InventoryArmourButtons {
	private record SlotButtonSpec(EquipmentSlot slot, int offsetX, int offsetY) {
	}

	private static final SlotButtonSpec[] SURVIVAL_BADGE_LAYOUT = {
		new SlotButtonSpec(EquipmentSlot.HEAD, 4, 5),
		new SlotButtonSpec(EquipmentSlot.CHEST, 4, 23),
		new SlotButtonSpec(EquipmentSlot.LEGS, 4, 41),
		new SlotButtonSpec(EquipmentSlot.FEET, 4, 59)
	};

	private static final SlotButtonSpec[] CREATIVE_LAYOUT = {
		new SlotButtonSpec(EquipmentSlot.HEAD, 40, 8),
		new SlotButtonSpec(EquipmentSlot.CHEST, 40, 39),
		new SlotButtonSpec(EquipmentSlot.LEGS, 127, 8),
		new SlotButtonSpec(EquipmentSlot.FEET, 127, 39)
	};

	private InventoryArmourButtons() {
	}

	public static void register() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (client.player == null || !ClientPlayNetworking.canSend(ToggleArmourSlotPayload.TYPE)) {
				return;
			}

			if (screen instanceof InventoryScreen inventoryScreen) {
				attachButtons(inventoryScreen, SURVIVAL_BADGE_LAYOUT, false, true);
			} else if (screen instanceof CreativeModeInventoryScreen creativeScreen) {
				attachButtons(creativeScreen, CREATIVE_LAYOUT, true, false);
			}
		});
	}

	public static boolean isHoveringBadge(Screen screen, double mouseX, double mouseY) {
		for (AbstractWidget widget : Screens.getWidgets(screen)) {
			if (widget instanceof ArmourToggleButton button
				&& button.isBadgeOverlay()
				&& button.visible
				&& button.isMouseOver(mouseX, mouseY)) {
				return true;
			}
		}
		return false;
	}

	public static void extractBadgeOverlays(Screen screen, GuiGraphicsExtractor guiGraphics) {
		boolean pushedStratum = false;
		for (AbstractWidget widget : Screens.getWidgets(screen)) {
			if (widget instanceof ArmourToggleButton button && button.isBadgeOverlay() && button.visible) {
				if (!pushedStratum) {
					guiGraphics.nextStratum();
					pushedStratum = true;
				}
				button.extractBadgeSprite(guiGraphics);
			}
		}
	}

	private static void attachButtons(AbstractContainerScreen<?> screen, SlotButtonSpec[] layout, boolean creative, boolean badge) {
		AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) screen;
		int leftPos = accessor.chooseYourArmour$getLeftPos();
		int topPos = accessor.chooseYourArmour$getTopPos();

		List<AbstractWidget> widgets = Screens.getWidgets(screen);
		record PlacedButton(ArmourToggleButton button, int offsetX, int offsetY) {
		}

		List<PlacedButton> placed = new ArrayList<>(layout.length);
		for (SlotButtonSpec spec : layout) {
			int x = leftPos + spec.offsetX();
			int y = topPos + spec.offsetY();
			ArmourToggleButton button = badge
				? ArmourToggleButton.badge(screen, x, y, spec.slot())
				: ArmourToggleButton.standard(screen, x, y, spec.slot());
			if (creative) {
				button.visible = ((CreativeModeInventoryScreen) screen).isInventoryOpen();
			}
			widgets.add(button);
			placed.add(new PlacedButton(button, spec.offsetX(), spec.offsetY()));
		}

		ScreenEvents.beforeExtract(screen).register((currentScreen, graphics, mouseX, mouseY, tickProgress) -> {
			AbstractContainerScreenAccessor currentAccessor = (AbstractContainerScreenAccessor) currentScreen;
			int currentLeft = currentAccessor.chooseYourArmour$getLeftPos();
			int currentTop = currentAccessor.chooseYourArmour$getTopPos();
			boolean show = !creative || ((CreativeModeInventoryScreen) currentScreen).isInventoryOpen();

			for (PlacedButton entry : placed) {
				entry.button().setPosition(currentLeft + entry.offsetX(), currentTop + entry.offsetY());
				entry.button().visible = show;
			}
		});
	}
}
