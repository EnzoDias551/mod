package br.enzo.wirelessplus.craft;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

/**
 * Um pedido em andamento. Os ingredientes só saem do estoque na hora de usar,
 * então cancelar ou quebrar o bloco nunca apaga itens.
 */
public final class Job {
	private final List<Planner.Step<Item>> steps;
	public final Item target;
	public final long amount;
	private int index;
	private int done; // crafts feitos (bancada) ou itens enviados (fornalha)
	private long collected; // resultados trazidos da máquina
	private Component status = Component.literal("Começando");

	public Job(Item target, long amount, List<Planner.Step<Item>> steps) {
		this.target = target;
		this.amount = amount;
		this.steps = steps;
	}

	public Component status() { return status; }
	public int step() { return Math.min(index + 1, steps.size()); }
	public int stepCount() { return steps.size(); }

	/** @return true quando o pedido terminou */
	public boolean tick(Level level, BlockPos pos) {
		if (index >= steps.size()) return true;
		Storage storage = Storage.find(level, pos);
		if (storage == null) {
			status = Component.literal("Sem rede: ligue o Crafter a um cabo com Inventory Connector");
			return false;
		}
		Planner.Step<Item> step = steps.get(index);
		Source source = (Source) step.recipe().ref();
		PatternData p = source.pattern();
		boolean stepDone = p.machine()
				? process(level, pos, source.crafter(), storage, p, step.times())
				: craft(level, pos, storage, p, step.times());
		if (stepDone) {
			index++;
			done = 0;
			collected = 0;
		}
		return index >= steps.size();
	}

	/** Manda para o bloco encostado no Crafter que guarda o padrão e traz o resultado. */
	private boolean process(Level level, BlockPos pos, BlockPos crafter, Storage storage, PatternData p, int times) {
		List<BlockPos> machines = Machines.around(level, crafter);
		if (machines.isEmpty()) {
			status = Component.literal("Encoste a máquina no Crafter que tem o padrão (longe dos baús)");
			return false;
		}
		var totals = p.totals();
		boolean single = totals.size() == 1 && totals.values().iterator().next() == 1;
		List<AbstractFurnaceBlockEntity> furnaces = new ArrayList<>();
		for (BlockPos m : machines) {
			if (level.getBlockEntity(m) instanceof AbstractFurnaceBlockEntity f) furnaces.add(f);
		}
		if (single && !furnaces.isEmpty()) return smelt(storage, furnaces, p, times);

		long expected = (long) times * p.count();
		status = Component.literal("Esperando a máquina devolver ").append(name(p.output()));

		// traz de volta, no máximo o que já foi pago com ingredientes
		long owed = Math.min(expected, (long) done * p.count()) - collected;
		for (BlockPos m : machines) {
			if (owed <= 0) break;
			ItemStack got = Machines.extract(level, m, p.output(), owed);
			if (!got.isEmpty()) {
				owed -= got.getCount();
				collected += got.getCount();
				give(level, pos, storage, got);
			}
		}

		// manda o próximo lote (até 8 esperando dentro da máquina)
		if (done < times && done - collected / p.count() < 8) {
			List<ItemStack> batch = new ArrayList<>();
			boolean complete = true;
			for (var e : totals.entrySet()) {
				ItemStack got = storage.pull(e.getKey(), e.getValue());
				batch.add(got);
				if (got.getCount() < e.getValue()) {
					status = waiting(e.getKey());
					complete = false;
					break;
				}
			}
			boolean sent = false;
			if (complete) {
				for (BlockPos m : machines) {
					if (Machines.insert(level, m, totals)) {
						sent = true;
						done++;
						break;
					}
				}
				if (!sent) status = Component.literal("A máquina não aceita os itens agora");
			}
			if (!sent) batch.forEach(s -> give(level, pos, storage, s));
		}
		return collected >= expected;
	}

	private boolean craft(Level level, BlockPos pos, Storage storage, PatternData p, int times) {
		Map<Item, Long> have = storage.contents();
		for (var e : p.totals().entrySet()) {
			if (have.getOrDefault(e.getKey(), 0L) < e.getValue()) {
				status = waiting(e.getKey());
				return false;
			}
		}
		Recipes.Crafted result = Recipes.craft(level, p.inputs());
		if (result == null) {
			status = Component.literal("A receita não existe mais. Cancele o pedido");
			return false;
		}
		List<ItemStack> taken = new ArrayList<>();
		for (var e : p.totals().entrySet()) {
			ItemStack got = storage.pull(e.getKey(), e.getValue());
			taken.add(got);
			if (got.getCount() < e.getValue()) {
				taken.forEach(s -> give(level, pos, storage, s));
				status = waiting(e.getKey());
				return false;
			}
		}
		give(level, pos, storage, result.result());
		result.remainders().forEach(s -> give(level, pos, storage, s));
		status = Component.literal("Craftando ").append(name(p.output()));
		return ++done >= times;
	}

	private boolean smelt(Storage storage, List<AbstractFurnaceBlockEntity> furnaces, PatternData p, int times) {
		Item input = p.totals().keySet().iterator().next();
		status = Component.literal("Assando ").append(name(p.output()));
		boolean busy = false;

		for (AbstractFurnaceBlockEntity f : furnaces) {
			ItemStack out = f.getItem(2);
			if (!out.isEmpty() && out.getItem() == p.output()) {
				f.setItem(2, storage.push(out.copy()));
				f.setChanged();
				if (!f.getItem(2).isEmpty()) status = Component.literal("Armazenamento cheio");
			}

			ItemStack in = f.getItem(0);
			if (done < times && (in.isEmpty() || in.getItem() == input)) {
				// no máximo 8 por vez: divide entre as fornalhas e prende poucos itens
				int room = Math.min(8 - in.getCount(), times - done);
				if (room > 0) {
					ItemStack got = storage.pull(input, room);
					if (!got.isEmpty()) {
						done += got.getCount();
						ItemStack merged = got.copy();
						merged.grow(in.getCount());
						f.setItem(0, merged);
						f.setChanged();
					} else if (in.isEmpty()) {
						status = waiting(input);
					}
				}
			} else if (done < times) {
				status = Component.literal("Fornalha ocupada com outro item");
			}

			if (!f.getItem(2).isEmpty() && f.getItem(2).getItem() != p.output()) {
				status = Component.literal("Tire o item da saída da fornalha");
			}

			boolean ours = f.getItem(0).getItem() == input && !f.getItem(0).isEmpty();
			if (ours && f.getItem(1).isEmpty()) {
				int need = (f.getItem(0).getCount() + 7) / 8;
				ItemStack fuel = storage.pull(Items.COAL, need);
				if (fuel.isEmpty()) fuel = storage.pull(Items.CHARCOAL, need);
				if (!fuel.isEmpty()) {
					f.setItem(1, fuel);
					f.setChanged();
				} else {
					// pode ainda estar queimando o combustível anterior
					status = Component.literal("Se a fornalha apagar: falta carvão no estoque");
				}
			}
			ItemStack left = f.getItem(2);
			busy |= ours || (!left.isEmpty() && left.getItem() == p.output());
		}
		return done >= times && !busy;
	}

	private static void give(Level level, BlockPos pos, Storage storage, ItemStack stack) {
		ItemStack rest = storage.push(stack.copy());
		if (!rest.isEmpty()) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, rest);
	}

	public static Component name(Item item) {
		return new ItemStack(item).getHoverName();
	}

	private static Component waiting(Item item) {
		return Component.literal("Esperando: ").append(name(item));
	}
}
