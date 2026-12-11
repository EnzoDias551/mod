package br.enzo.wirelessplus.craft;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Decide o que craftar e em que ordem. Não depende do Minecraft. */
public final class Planner<K> {
	private static final int MAX_VISITS = 20000;

	public record Recipe<K>(K output, int count, Map<K, Integer> inputs, Object ref) {}
	public record Step<K>(Recipe<K> recipe, int times) {}
	public record Plan<K>(List<Step<K>> steps, Map<K, Long> missing) {
		public boolean ok() { return missing.isEmpty(); }
	}

	private final Map<K, List<Recipe<K>>> recipes = new HashMap<>();
	private Map<K, Long> stock;
	private Map<K, Long> missing;
	private List<Step<K>> steps;
	private final Set<K> visiting = new HashSet<>();
	private int visits;

	public Planner(List<Recipe<K>> all) {
		for (Recipe<K> r : all) recipes.computeIfAbsent(r.output(), k -> new ArrayList<>()).add(r);
	}

	/** Sempre fabrica itens novos do alvo; ingredientes usam o estoque primeiro. */
	public Plan<K> plan(K target, long amount, Map<K, Long> available) {
		stock = new HashMap<>(available);
		stock.remove(target);
		missing = new LinkedHashMap<>();
		steps = new ArrayList<>();
		visiting.clear();
		visits = 0;
		need(target, amount);
		return new Plan<>(steps, missing);
	}

	private void need(K item, long amount) {
		long have = stock.getOrDefault(item, 0L);
		long used = Math.min(have, amount);
		if (used > 0) stock.put(item, have - used);
		long rest = amount - used;
		if (rest == 0) return;

		List<Recipe<K>> options = recipes.get(item);
		if (options == null || visiting.contains(item) || ++visits > MAX_VISITS) {
			missing.merge(item, rest, Long::sum);
			return;
		}

		visiting.add(item);
		Map<K, Long> stockBefore = new HashMap<>(stock);
		Map<K, Long> missingBefore = new LinkedHashMap<>(missing);
		int stepsBefore = steps.size();
		Map<K, Long> firstFailure = null;
		boolean done = false;

		for (Recipe<K> r : options) {
			long times = (rest + r.count() - 1) / r.count();
			r.inputs().forEach((in, per) -> need(in, per * times));
			if (missing.equals(missingBefore)) {
				steps.add(new Step<>(r, (int) times));
				long surplus = times * r.count() - rest;
				if (surplus > 0) stock.merge(item, surplus, Long::sum);
				done = true;
				break;
			}
			if (firstFailure == null) firstFailure = new LinkedHashMap<>(missing);
			// desfaz a tentativa antes de testar outra receita
			stock = new HashMap<>(stockBefore);
			missing = new LinkedHashMap<>(missingBefore);
			while (steps.size() > stepsBefore) steps.remove(steps.size() - 1);
		}
		if (!done) missing = firstFailure;
		visiting.remove(item);
	}
}
