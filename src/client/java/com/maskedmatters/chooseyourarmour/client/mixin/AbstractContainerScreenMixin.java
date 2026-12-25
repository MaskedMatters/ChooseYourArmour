package com.maskedmatters.chooseyourarmour.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.maskedmatters.chooseyourarmour.client.gui.InventoryArmourButtons;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void chooseYourArmour$handleButtonClick(
		MouseButtonEvent event,
		boolean doubleClick,
		CallbackInfoReturnable<Boolean> cir
	) {
		if (InventoryArmourButtons.handleButtonClick((Screen) (Object) this, event, doubleClick)) {
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "getHoveredSlot", at = @At("HEAD"), cancellable = true)
	private void chooseYourArmour$ignoreSlotBehindBadge(CallbackInfoReturnable<@Nullable SlotWidget> cir) {
		Minecraft minecraft = Minecraft.getInstance();
		double mouseX = minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
		double mouseY = minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());
		if (InventoryArmourButtons.isHoveringBadge((Screen) (Object) this, mouseX, mouseY)) {
			cir.setReturnValue(null);
		}
	}

	@WrapOperation(
		method = "extractSlots",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/components/inventory/SlotGroup;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"
		)
	)
	private void chooseYourArmour$suppressSlotHoverBehindBadge(
		SlotGroup slotGroup,
		GuiGraphicsExtractor guiGraphics,
		Operation<Void> original
	) {
		if (InventoryArmourButtons.isHoveringBadge((Screen) (Object) this, guiGraphics.mouseX(), guiGraphics.mouseY())) {
			guiGraphics.extractWithoutMouse(() -> original.call(slotGroup, guiGraphics));
		} else {
			original.call(slotGroup, guiGraphics);
		}
	}

	@Inject(method = "extractContents", at = @At("TAIL"))
	private void chooseYourArmour$extractBadgeOverlays(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
		InventoryArmourButtons.extractBadgeOverlays((Screen) (Object) this, guiGraphics);
	}
}
