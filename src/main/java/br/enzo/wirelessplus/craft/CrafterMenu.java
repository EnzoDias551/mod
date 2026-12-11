package br.enzo.wirelessplus.craft;

import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Em cima: 9 Padrões. No meio: pedir, andamento e cancelar. */
public class CrafterMenu extends ButtonMenu {
	private static final int REQUEST = 11, STATUS = 13, CANCEL = 15;
	private final AutoCrafterBlockEntity crafter;

	public static void open(Player player, AutoCrafterBlockEntity crafter) {
		player.openMenu(new SimpleMenuProvider((id, inv, p) -> new CrafterMenu(id, inv, crafter), text("Crafter")));
	}

	private CrafterMenu(int id, Inventory inventory, AutoCrafterBlockEntity crafter) {
		super(id, inventory, 3);
		this.crafter = crafter;
		draw();
	}

	private void draw() {
		for (int i = 0; i < 9; i++) view.setItem(i, crafter.pattern(i).copy());
		for (int i = 9; i < 27; i++) {
			if (i != STATUS) view.setItem(i, filler());
		}
		view.setItem(REQUEST, button(Items.BOOK, text("Pedir item")));
		view.setItem(CANCEL, button(Items.BARRIER, text("Cancelar pedido")));
		drawStatus();
	}

	private void drawStatus() {
		Job job = crafter.job();
		ItemStack icon = job == null ? button(Items.CLOCK, text("Parado"))
				: button(Items.CLOCK, Component.literal(job.amount + "x ").append(Job.name(job.target)),
						text("Etapa " + job.step() + " de " + job.stepCount()), job.status());
		if (!ItemStack.matches(view.getItem(STATUS), icon)) view.setItem(STATUS, icon);
	}

	@Override
	public void broadcastChanges() {
		if (crafter != null) drawStatus();
		super.broadcastChanges();
	}

	@Override
	public boolean stillValid(Player player) {
		if (crafter.isRemoved()) return false;
		return player.distanceToSqr(crafter.getBlockPos().getX() + 0.5, crafter.getBlockPos().getY() + 0.5,
				crafter.getBlockPos().getZ() + 0.5) <= 64;
	}

	@Override
	protected void press(int slot, int mouse, boolean shift, Player player) {
		if (player.level().isClientSide() || crafter.isRemoved()) return;
		if (slot < 9) {
			ItemStack inside = crafter.pattern(slot);
			ItemStack carried = getCarried();
			if (carried.isEmpty() && !inside.isEmpty()) {
				if (shift) {
					if (!player.getInventory().add(inside.copy())) return;
				} else {
					setCarried(inside);
				}
				crafter.setPattern(slot, ItemStack.EMPTY);
			} else if (inside.isEmpty() && isEncoded(carried)) {
				crafter.setPattern(slot, carried.split(1));
			}
			draw();
		} else if (slot == REQUEST) {
			RequestMenu.open(player, crafter.getLevel(), crafter.getBlockPos());
		} else if (slot == CANCEL) {
			crafter.setJob(null);
			drawStatus();
		}
	}

	@Override
	protected void shiftFromInventory(Slot source, Player player) {
		if (player.level().isClientSide() || crafter.isRemoved() || !isEncoded(source.getItem())) return;
		for (int i = 0; i < 9; i++) {
			if (crafter.pattern(i).isEmpty()) {
				crafter.setPattern(i, source.getItem().split(1));
				source.setChanged();
				draw();
				return;
			}
		}
	}

	private static boolean isEncoded(ItemStack s) {
		return s.getItem() == AutoCraft.PATTERN && s.get(AutoCraft.PATTERN_DATA) != null;
	}
}
