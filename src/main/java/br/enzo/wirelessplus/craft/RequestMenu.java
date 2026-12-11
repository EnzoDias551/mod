package br.enzo.wirelessplus.craft;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Lista tudo que os Crafters da rede sabem fazer. */
public class RequestMenu extends ButtonMenu {
	private final Level level;
	private final BlockPos origin;
	private final List<Item> items = new ArrayList<>();

	public static void open(Player player, Level level, BlockPos origin) {
		player.openMenu(new SimpleMenuProvider((id, inv, p) -> new RequestMenu(id, inv, level, origin),
				text("Pedir item")));
	}

	private RequestMenu(int id, Inventory inventory, Level level, BlockPos origin) {
		super(id, inventory, 6);
		this.level = level;
		this.origin = origin;
		draw();
	}

	private void draw() {
		Storage storage = Storage.find(level, origin);
		Map<Item, Long> stock = storage == null ? Map.of() : storage.contents();
		Map<Item, Boolean> outputs = new LinkedHashMap<>();
		Requests.recipes(level, origin).forEach(r -> outputs.put(r.output(), true));
		items.clear();
		outputs.keySet().stream().limit(54).forEach(items::add);
		view.clearContent();
		for (int i = 0; i < items.size(); i++) {
			Item item = items.get(i);
			view.setItem(i, button(item, Job.name(item),
					text("Em estoque: " + stock.getOrDefault(item, 0L)),
					text("Esquerdo: 1 | Direito: 16 | Shift: 64")));
		}
	}

	@Override
	protected void press(int slot, int mouse, boolean shift, Player player) {
		if (level.isClientSide() || slot >= items.size() || !(player instanceof ServerPlayer sp)) return;
		long amount = shift ? 64 : mouse == 1 ? 16 : 1;
		if (Requests.start(sp, level, origin, items.get(slot), amount)) draw();
	}
}
