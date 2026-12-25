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
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class InventoryArmourButtons {
	private record SlotButtonSpec(EquipmentSlot slot, int offsetX, int offsetY) {
	}

	private record HoverZone(int minX, int minY, int maxX, int maxY) {
		boolean contains(int relX, int relY) {
			return relX >= this.minX && relX <= this.maxX
				&& relY >= this.minY && relY <= this.maxY;
		}
	}

	private static final HoverZone SURVIVAL_HOVER_ZONE = new HoverZone(2, 4, 76, 80);
	private static final HoverZone CREATIVE_HOVER_ZONE = new HoverZone(38, 3, 139, 51);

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
				attachButtons(inventoryScreen, inventoryScreen.getMenu(), SURVIVAL_BADGE_LAYOUT, SURVIVAL_HOVER_ZONE, false, true);
			} else if (screen instanceof CreativeModeInventoryScreen creativeScreen) {
				attachButtons(creativeScreen, creativeScreen.getMenu(), CREATIVE_LAYOUT, CREATIVE_HOVER_ZONE, true, false);
			}
		});
	}

	public static boolean handleButtonClick(Screen screen, MouseButtonEvent event, boolean doubleClick) {
		for (AbstractWidget widget : Screens.getWidgets(screen)) {
			if (widget instanceof ArmourToggleButton button && button.mouseClicked(event, doubleClick)) {
				return true;
			}
		}
		return false;
	}

	public static boolean isHoveringBadge(Screen screen, double mouseX, double mouseY) {
		for (AbstractWidget widget : Screens.getWidgets(screen)) {
			if (widget instanceof ArmourToggleButton button
				&& button.isBadgeOverlay()
				&& button.isVisible()
				&& button.isMouseOver(mouseX, mouseY)) {
				return true;
			}
		}
		return false;
	}

	public static void extractBadgeOverlays(Screen screen, GuiGraphicsExtractor guiGraphics) {
		boolean pushedStratum = false;
		for (AbstractWidget widget : Screens.getWidgets(screen)) {
			if (widget instanceof ArmourToggleButton button && button.isBadgeOverlay() && button.isVisible()) {
				if (!pushedStratum) {
					guiGraphics.nextStratum();
					pushedStratum = true;
				}
				button.extractBadgeSprite(guiGraphics);
			}
		}
	}

	private static void attachButtons(
		AbstractContainerScreen<?> screen,
		AbstractContainerMenu menu,
		SlotButtonSpec[] layout,
		HoverZone hoverZone,
		boolean creative,
		boolean badge
	) {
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
				? ArmourToggleButton.badge(menu, x, y, spec.slot())
				: ArmourToggleButton.standard(menu, x, y, spec.slot());
			button.setVisible(false);
			widgets.add(button);
			placed.add(new PlacedButton(button, spec.offsetX(), spec.offsetY()));
		}

		ScreenEvents.beforeExtract(screen).register((currentScreen, graphics) -> {
			AbstractContainerScreenAccessor currentAccessor = (AbstractContainerScreenAccessor) currentScreen;
			int currentLeft = currentAccessor.chooseYourArmour$getLeftPos();
			int currentTop = currentAccessor.chooseYourArmour$getTopPos();
			boolean tabOpen = !creative || ((CreativeModeInventoryScreen) currentScreen).isInventoryOpen();
			boolean hovered = hoverZone.contains(graphics.mouseX() - currentLeft, graphics.mouseY() - currentTop);
			boolean show = tabOpen && hovered;

			for (PlacedButton entry : placed) {
				entry.button().setPosition(currentLeft + entry.offsetX(), currentTop + entry.offsetY());
				entry.button().setVisible(show);
			}
		});
	}
}
