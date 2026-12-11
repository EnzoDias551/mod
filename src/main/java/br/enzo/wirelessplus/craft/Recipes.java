package br.enzo.wirelessplus.craft;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/** Consulta as receitas do jogo (somente no servidor). */
public final class Recipes {
	public record Crafted(ItemStack result, List<ItemStack> remainders) {}

	public static CraftingInput grid(List<Item> items) {
		List<ItemStack> stacks = new ArrayList<>();
		for (Item i : items) stacks.add(i == Items.AIR ? ItemStack.EMPTY : new ItemStack(i));
		return CraftingInput.of(3, 3, stacks);
	}

	public static Crafted craft(Level level, List<Item> grid) {
		CraftingInput input = grid(grid);
		var recipe = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
		if (recipe.isEmpty()) return null;
		ItemStack result = recipe.get().value().assemble(input);
		List<ItemStack> remainders = new ArrayList<>();
		for (ItemStack s : recipe.get().value().getRemainingItems(input)) {
			if (!s.isEmpty()) remainders.add(s.copy());
		}
		return result.isEmpty() ? null : new Crafted(result, remainders);
	}

	public static ItemStack smelt(Level level, Item item) {
		SingleRecipeInput input = new SingleRecipeInput(new ItemStack(item));
		var recipe = level.getServer().getRecipeManager().getRecipeFor(RecipeType.SMELTING, input, level);
		return recipe.isEmpty() ? ItemStack.EMPTY : recipe.get().value().assemble(input);
	}
}
