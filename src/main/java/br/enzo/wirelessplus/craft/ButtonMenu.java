package br.enzo.wirelessplus.craft;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

/**
 * Tela com cara de baú em que o servidor trata cada clique. Nenhum item é movido
 * pela lógica padrão, então não há como duplicar ou perder botões.
 */
public abstract class ButtonMenu extends ChestMenu {
	protected final SimpleContainer view;
	private final int size;

	protected ButtonMenu(int id, Inventory inventory, int rows) {
		this(id, inventory, rows, new SimpleContainer(rows * 9));
	}

	private ButtonMenu(int id, Inventory inventory, int rows, SimpleContainer view) {
		super(rows == 6 ? MenuType.GENERIC_9x6 : MenuType.GENERIC_9x3, id, inventory, view, rows);
		this.view = view;
		this.size = rows * 9;
	}

	/** Clique num espaço de cima. */
	protected abstract void press(int slot, int button, boolean shift, Player player);

	/** Shift+clique num item do inventário do jogador. */
	protected void shiftFromInventory(Slot source, Player player) {}

	@Override
	public void clicked(int slotId, int button, ContainerInput input, Player player) {
		if (slotId >= 0 && slotId < size) {
			if (input == ContainerInput.PICKUP || input == ContainerInput.QUICK_MOVE) {
				press(slotId, button, input == ContainerInput.QUICK_MOVE, player);
			}
		} else if (slotId >= size && input == ContainerInput.QUICK_MOVE) {
			shiftFromInventory(getSlot(slotId), player);
		} else if (input == ContainerInput.PICKUP || input == ContainerInput.THROW || input == ContainerInput.SWAP) {
			super.clicked(slotId, button, input, player);
		}
		sendAllDataToRemote();
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	protected static ItemStack button(Item icon, Component name, Component... lines) {
		ItemStack stack = new ItemStack(icon);
		stack.set(DataComponents.CUSTOM_NAME, name);
		if (lines.length > 0) stack.set(DataComponents.LORE, new ItemLore(new ArrayList<>(List.of(lines))));
		return stack;
	}

	protected static ItemStack filler() {
		return button(Items.IRON_BARS, Component.literal(" "));
	}

	protected static Component text(String s) {
		return Component.literal(s);
	}
}
