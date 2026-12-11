package br.enzo.wirelessplus.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

import br.enzo.wirelessplus.craft.AutoCraft;

public class WirelessPlusClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register(AutoCraft.ENCODER_MENU, EncoderScreen::new);
	}
}
