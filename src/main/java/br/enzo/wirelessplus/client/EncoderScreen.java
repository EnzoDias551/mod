package br.enzo.wirelessplus.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import br.enzo.wirelessplus.WirelessPlus;
import br.enzo.wirelessplus.craft.EncoderMenu;

public class EncoderScreen extends AbstractContainerScreen<EncoderMenu> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WirelessPlus.ID, "textures/gui/pattern.png");
	private Button modeButton;

	public EncoderScreen(EncoderMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title);
	}

	@Override
	protected void init() {
		super.init();
		modeButton = addRenderableWidget(Button.builder(Component.literal("Bancada"), b -> press(EncoderMenu.BUTTON_MODE))
				.bounds(leftPos + 90, topPos + 59, 54, 16).build());
		addRenderableWidget(Button.builder(Component.literal("x"), b -> press(EncoderMenu.BUTTON_CLEAR))
				.bounds(leftPos + 10, topPos + 17, 14, 14).build());
		addRenderableWidget(Button.builder(Component.literal("↓"), b -> press(EncoderMenu.BUTTON_SAVE))
				.bounds(leftPos + 152, topPos + 35, 16, 16).build());
	}

	private void press(int id) {
		minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		modeButton.setMessage(Component.literal(menu.isMachine() ? "Máquina" : "Bancada"));
		super.extractRenderState(graphics, mouseX, mouseY, a);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractBackground(graphics, mouseX, mouseY, a);
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
	}
}
