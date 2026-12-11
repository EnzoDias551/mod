package br.enzo.wirelessplus.craft;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;

import com.tom.storagemod.inventory.StoredItemStack;
import com.tom.storagemod.inventory.TerminalItemStack;

/** Entradas "craftáveis" (com brilho) que aparecem no terminal do Tom. Não são itens de verdade. */
public final class CraftEntries {
	private static final String MARK = "twp_craft";

	public static Map<StoredItemStack, TerminalItemStack> find(Level level, BlockPos terminal) {
		Map<StoredItemStack, TerminalItemStack> map = new LinkedHashMap<>();
		for (var recipe : Requests.recipes(level, terminal)) {
			TerminalItemStack entry = new TerminalItemStack(stack(recipe.output()), 1L);
			map.put(entry, entry);
		}
		return map;
	}

	private static ItemStack stack(Item item) {
		ItemStack s = new ItemStack(item);
		CompoundTag tag = new CompoundTag();
		tag.putBoolean(MARK, true);
		s.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		s.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
		s.set(DataComponents.LORE, new ItemLore(List.of(Component.literal("Craftável: clique para pedir"))));
		return s;
	}

	public static boolean isCraft(ItemStack s) {
		CustomData data = s.get(DataComponents.CUSTOM_DATA);
		return data != null && data.copyTag().contains(MARK);
	}
}
