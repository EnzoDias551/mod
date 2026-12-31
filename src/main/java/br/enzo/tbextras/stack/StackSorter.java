package br.enzo.tbextras.stack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.handler.ItemStackHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/** Organização por nome do item, usada quando há upgrade de pilha (a original perderia itens). */
public final class StackSorter {
	private static final class Group {
		final ItemStack sample;
		long total;

		Group(ItemStack sample) {
			this.sample = sample;
		}
	}

	public static void sort(BackpackWrapper wrapper) {
		ItemStackHandler storage = wrapper.getStorage();
		List<Integer> slots = new ArrayList<>();
		List<Group> groups = new ArrayList<>();
		for (int i = 0; i < storage.getSlots(); i++) {
			if (wrapper.getUnsortableSlots().contains(i)) continue;
			slots.add(i);
			ItemStack stack = storage.getStackInSlot(i);
			if (stack.isEmpty()) continue;
			Group group = null;
			for (Group g : groups) {
				if (ItemStack.isSameItemSameComponents(g.sample, stack)) {
					group = g;
					break;
				}
			}
			if (group == null) {
				group = new Group(stack.copyWithCount(1));
				groups.add(group);
			}
			group.total += stack.getCount();
		}
		groups.sort(Comparator.comparing((Group g) -> BuiltInRegistries.ITEM.getKey(g.sample.getItem()).toString()));

		int multiplier = Stacks.multiplier(wrapper);
		List<ItemStack> result = new ArrayList<>();
		for (Group g : groups) {
			long left = g.total;
			while (left > 0) {
				int count = (int) Math.min(left, Stacks.limit(multiplier, g.sample));
				result.add(g.sample.copyWithCount(count));
				left -= count;
			}
		}
		if (result.size() > slots.size()) return; // nunca descarta nada

		for (int i = 0; i < slots.size(); i++) {
			storage.setStackInSlot(slots.get(i), i < result.size() ? result.get(i) : ItemStack.EMPTY);
		}
	}
}
