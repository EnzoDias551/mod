package br.enzo.wirelessplus.craft;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Planeja um pedido e entrega a um Crafter livre da rede. */
public final class Requests {

	public static List<Planner.Recipe<Item>> recipes(Level level, BlockPos origin) {
		List<Planner.Recipe<Item>> list = new ArrayList<>();
		for (AutoCrafterBlockEntity c : Storage.crafters(level, origin)) {
			for (int i = 0; i < AutoCrafterBlockEntity.SLOTS; i++) {
				PatternData d = c.pattern(i).get(AutoCraft.PATTERN_DATA);
				if (d != null) list.add(new Planner.Recipe<>(d.output(), d.count(), d.totals(), new Source(d, c.getBlockPos())));
			}
		}
		return list;
	}

	public static boolean start(ServerPlayer player, Level level, BlockPos origin, Item target, long amount) {
		Storage storage = Storage.find(level, origin);
		if (storage == null) {
			player.sendSystemMessage(Component.literal("Rede sem Inventory Connector"));
			return false;
		}
		AutoCrafterBlockEntity free = Storage.crafters(level, origin).stream()
				.filter(c -> c.job() == null).findFirst().orElse(null);
		if (free == null) {
			player.sendSystemMessage(Component.literal("Todos os Crafters estão ocupados"));
			return false;
		}
		Planner.Plan<Item> plan = new Planner<>(recipes(level, origin)).plan(target, amount, storage.contents());
		if (!plan.ok()) {
			player.sendSystemMessage(Component.literal("Faltam ingredientes:"));
			plan.missing().forEach((item, n) -> player.sendSystemMessage(
					Component.literal("- " + n + "x ").append(Job.name(item))));
			return false;
		}
		free.setJob(new Job(target, amount, plan.steps()));
		player.sendSystemMessage(Component.literal("Pedido iniciado: " + amount + "x ").append(Job.name(target)));
		return true;
	}
}
