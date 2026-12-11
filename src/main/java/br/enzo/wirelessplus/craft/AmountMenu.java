package br.enzo.wirelessplus.craft;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** "Quantos você quer?" */
public class AmountMenu extends ButtonMenu {
	private static final int[] AMOUNTS = {1, 8, 16, 32, 64};
	private static final int FIRST = 11;
	private final Level level;
	private final BlockPos origin;
	private final Item item;

	public static void open(Player player, Level level, BlockPos origin, Item item) {
		player.openMenu(new SimpleMenuProvider((id, inv, p) -> new AmountMenu(id, inv, level, origin, item),
				text("Quantos?")));
	}

	private AmountMenu(int id, Inventory inventory, Level level, BlockPos origin, Item item) {
		super(id, inventory, 3);
		this.level = level;
		this.origin = origin;
		this.item = item;
		for (int i = 0; i < view.getContainerSize(); i++) view.setItem(i, filler());
		for (int i = 0; i < AMOUNTS.length; i++) {
			ItemStack icon = button(item, Component.literal("Craftar " + AMOUNTS[i] + "x ").append(Job.name(item)));
			icon.setCount(Math.min(AMOUNTS[i], icon.getMaxStackSize()));
			view.setItem(FIRST + i, icon);
		}
	}

	@Override
	protected void press(int slot, int mouse, boolean shift, Player player) {
		int i = slot - FIRST;
		if (i < 0 || i >= AMOUNTS.length || !(player instanceof ServerPlayer sp)) return;
		if (Requests.start(sp, level, origin, item, AMOUNTS[i])) sp.closeContainer();
	}
}
