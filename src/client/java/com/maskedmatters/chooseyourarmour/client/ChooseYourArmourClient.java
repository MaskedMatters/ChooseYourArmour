package com.maskedmatters.chooseyourarmour.client;

import com.maskedmatters.chooseyourarmour.client.gui.InventoryArmourButtons;
import net.fabricmc.api.ClientModInitializer;

public class ChooseYourArmourClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		InventoryArmourButtons.register();
	}
}
