package br.enzo.tbextras;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import br.enzo.tbextras.stack.StackUpgradeItem;
import br.enzo.tbextras.stack.Stacks;
import br.enzo.tbextras.upgrade.CompactingUpgrade;
import br.enzo.tbextras.upgrade.DepositUpgrade;
import br.enzo.tbextras.upgrade.ExtraUpgradeItem;
import br.enzo.tbextras.upgrade.RestockUpgrade;
import br.enzo.tbextras.upgrade.ToolSwapperUpgrade;
import com.tiviacz.travelersbackpack.init.ModItemGroups;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class TbExtras implements ModInitializer {
	public static final String ID = "tbextras";
	private static final List<Item> ITEMS = new ArrayList<>();

	@Override
	public void onInitialize() {
		register("compacting_upgrade", p -> new ExtraUpgradeItem<>(p, "compacting", CompactingUpgrade.class, CompactingUpgrade::new, true, true));
		register("restock_upgrade", p -> new ExtraUpgradeItem<>(p, "restock", RestockUpgrade.class, RestockUpgrade::new, false, false));
		register("deposit_upgrade", p -> new ExtraUpgradeItem<>(p, "deposit", DepositUpgrade.class, DepositUpgrade::new, false, false));
		register("tool_swapper_upgrade", p -> new ExtraUpgradeItem<>(p, "tool_swapper", ToolSwapperUpgrade.class, ToolSwapperUpgrade::new, false, false));

		Stacks.init();
		register("stack_upgrade_x2", p -> new StackUpgradeItem(p, "stack_upgrade_x2", 2));
		register("stack_upgrade_x4", p -> new StackUpgradeItem(p, "stack_upgrade_x4", 4));
		register("stack_upgrade_x8", p -> new StackUpgradeItem(p, "stack_upgrade_x8", 8));
		register("stack_upgrade_x16", p -> new StackUpgradeItem(p, "stack_upgrade_x16", 16));
		register("stack_upgrade_infinite", p -> new StackUpgradeItem(p.fireResistant(), "stack_upgrade_infinite", Integer.MAX_VALUE));

		CreativeModeTabEvents.modifyOutputEvent(ModItemGroups.TRAVELERS_BACKPACK)
				.register(output -> ITEMS.forEach(output::accept));

		ChestTransfer.init();
		ToolSwap.init();
	}

	private static void register(String name, Function<Item.Properties, Item> factory) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ID, name));
		ITEMS.add(Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key).stacksTo(16))));
	}
}
