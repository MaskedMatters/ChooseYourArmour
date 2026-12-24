package com.maskedmatters.chooseyourarmour.client.mixin;

import com.maskedmatters.chooseyourarmour.client.gui.InventoryArmourButtons;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
	@Inject(method = "getHoveredSlot", at = @At("HEAD"), cancellable = true)
	private void chooseYourArmour$ignoreSlotBehindBadge(double mouseX, double mouseY, CallbackInfoReturnable<@Nullable Slot> cir) {
		if (InventoryArmourButtons.isHoveringBadge((Screen) (Object) this, mouseX, mouseY)) {
			cir.setReturnValue(null);
		}
	}

	@Inject(method = "extractContents", at = @At("TAIL"))
	private void chooseYourArmour$extractBadgeOverlays(
		GuiGraphicsExtractor guiGraphics,
		int mouseX,
		int mouseY,
		float partialTick,
		CallbackInfo ci
	) {
		InventoryArmourButtons.extractBadgeOverlays((Screen) (Object) this, guiGraphics);
	}
}
