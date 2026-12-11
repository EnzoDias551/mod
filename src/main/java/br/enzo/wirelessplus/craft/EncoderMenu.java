package br.enzo.wirelessplus.craft;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Tela de gravar padrões, no estilo da Pattern Grid do Refined Storage.
 * Slots 0-8: ingredientes (fantasmas). 9: resultado. 10: padrão em branco. 11: padrão pronto.
 */
public class EncoderMenu extends AbstractContainerMenu {
	public static final int BUTTON_MODE = 0, BUTTON_CLEAR = 1, BUTTON_SAVE = 2;
	private static final int OUTPUT = 9, BLANK = 10, DONE = 11, PLAYER = 12;

	private final SimpleContainer ghost = new SimpleContainer(10);
	private final SimpleContainer patterns = new SimpleContainer(2);
	private final DataSlot mode = DataSlot.standalone(); // 0 = bancada, 1 = máquina
	private final Player owner;
	private boolean manualOutput;

	public static void open(Player player) {
		player.openMenu(new SimpleMenuProvider((id, inv, p) -> new EncoderMenu(id, inv), Component.literal("Padrões")));
	}

	public EncoderMenu(int id, Inventory inventory) {
		super(AutoCraft.ENCODER_MENU, id);
		this.owner = inventory.player;
		for (int i = 0; i < 9; i++) addSlot(new GhostSlot(ghost, i, 30 + i % 3 * 18, 17 + i / 3 * 18));
		addSlot(new GhostSlot(ghost, OUTPUT, 124, 35));
		addSlot(new Slot(patterns, 0, 152, 13) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return isBlank(stack);
			}
		});
		addSlot(new Slot(patterns, 1, 152, 57) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		});
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
		}
		for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, 142));
		addDataSlot(mode);
	}

	public boolean isMachine() {
		return mode.get() == 1;
	}

	private static boolean isBlank(ItemStack stack) {
		return stack.getItem() == AutoCraft.PATTERN && stack.get(AutoCraft.PATTERN_DATA) == null;
	}

	private List<Item> inputs() {
		List<Item> list = new ArrayList<>();
		for (int i = 0; i < 9; i++) list.add(ghost.getItem(i).isEmpty() ? Items.AIR : ghost.getItem(i).getItem());
		return list;
	}

	/** Preenche o resultado sozinho quando o jogo conhece a receita. */
	private void recompute() {
		if (owner.level().isClientSide()) return;
		List<Item> in = inputs();
		List<Item> used = in.stream().filter(i -> i != Items.AIR).toList();
		if (!isMachine()) {
			Recipes.Crafted c = used.isEmpty() ? null : Recipes.craft(owner.level(), in);
			ghost.setItem(OUTPUT, c == null ? ItemStack.EMPTY : c.result().copy());
		} else if (!manualOutput) {
			ghost.setItem(OUTPUT, used.size() == 1 ? Recipes.smelt(owner.level(), used.get(0)).copy() : ItemStack.EMPTY);
		}
		broadcastChanges();
	}

	@Override
	public void clicked(int slotId, int button, ContainerInput input, Player player) {
		if (slotId >= 0 && slotId <= OUTPUT) {
			if (input != ContainerInput.PICKUP) return;
			ItemStack carried = getCarried();
			if (slotId < OUTPUT) {
				ghost.setItem(slotId, carried.isEmpty() ? ItemStack.EMPTY : new ItemStack(carried.getItem()));
				recompute();
			} else if (isMachine()) {
				// a quantidade do resultado é a quantidade que está no cursor
				ghost.setItem(OUTPUT, carried.isEmpty() ? ItemStack.EMPTY : new ItemStack(carried.getItem(), carried.getCount()));
				manualOutput = !carried.isEmpty();
				recompute();
			}
			return;
		}
		super.clicked(slotId, button, input, player);
	}

	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (id == BUTTON_MODE) {
			mode.set(isMachine() ? 0 : 1);
			manualOutput = false;
		} else if (id == BUTTON_CLEAR) {
			ghost.clearContent();
			manualOutput = false;
		} else if (id == BUTTON_SAVE) {
			save(player);
			return true;
		}
		recompute();
		return true;
	}

	private void save(Player player) {
		ItemStack output = ghost.getItem(OUTPUT);
		List<Item> in = inputs();
		if (output.isEmpty() || in.stream().allMatch(i -> i == Items.AIR)) {
			player.sendOverlayMessage(Component.literal("Monte os ingredientes e o resultado"));
			return;
		}
		if (!patterns.getItem(1).isEmpty()) {
			player.sendOverlayMessage(Component.literal("Retire o padrão pronto primeiro"));
			return;
		}
		// aceita o padrão do slot de cima; se estiver vazio, pega um do inventário
		ItemStack blank = patterns.getItem(0);
		Inventory inv = player.getInventory();
		for (int i = 0; blank.isEmpty() && i < inv.getContainerSize(); i++) {
			if (isBlank(inv.getItem(i))) blank = inv.getItem(i);
		}
		if (blank.isEmpty()) {
			player.sendOverlayMessage(Component.literal("Você não tem Padrão em branco"));
			return;
		}
		blank.shrink(1);
		ItemStack encoded = new ItemStack(AutoCraft.PATTERN);
		encoded.set(AutoCraft.PATTERN_DATA, new PatternData(isMachine(), in, output.getItem(), output.getCount()));
		patterns.setItem(1, encoded);
		broadcastChanges();
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);
		if (index <= OUTPUT || !slot.hasItem()) return ItemStack.EMPTY;
		ItemStack stack = slot.getItem();
		if (index == BLANK || index == DONE) {
			moveItemStackTo(stack, PLAYER, slots.size(), true);
		} else if (isBlank(stack)) {
			moveItemStackTo(stack, BLANK, BLANK + 1, false);
		} else {
			for (int i = 0; i < 9; i++) {
				if (ghost.getItem(i).isEmpty()) {
					ghost.setItem(i, new ItemStack(stack.getItem()));
					recompute();
					break;
				}
			}
		}
		slot.setChanged();
		return ItemStack.EMPTY;
	}

	@Override
	public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
		return slot.container != ghost;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (!player.level().isClientSide()) clearContainer(player, patterns);
	}

	private static class GhostSlot extends Slot {
		GhostSlot(SimpleContainer container, int index, int x, int y) {
			super(container, index, x, y);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return false;
		}

		@Override
		public boolean mayPickup(Player player) {
			return false;
		}
	}
}
