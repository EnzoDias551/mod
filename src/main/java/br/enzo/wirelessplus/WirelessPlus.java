package br.enzo.wirelessplus;

import java.util.function.Function;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import br.enzo.wirelessplus.bridge.Bridge;
import br.enzo.wirelessplus.craft.AutoCraft;

public class WirelessPlus implements ModInitializer {
	public static final String ID = "toms_wireless_plus";

	@Override
	public void onInitialize() {
		AutoCraft.init();
		Bridge.init();
		br.enzo.wirelessplus.reader.Reader.init();
		Item overworld = register("overworld_terminal", p -> new LongRangeTerminalItem(p, false));
		Item dimensional = register("dimensional_terminal", p -> new LongRangeTerminalItem(p, true));
		// aba própria no inventário criativo (o JEI também lê os itens daqui)
		CreativeModeTab tab = FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.toms_wireless_plus.tab"))
				.icon(() -> new ItemStack(AutoCraft.CRAFTER_ITEM))
				.displayItems((params, out) -> {
					out.accept(AutoCraft.CRAFTER_ITEM);
					out.accept(AutoCraft.PATTERN);
					out.accept(overworld);
					out.accept(dimensional);
					out.accept(Bridge.BRIDGE_ITEM);
					out.accept(Bridge.LINKER);
					out.accept(Bridge.UPGRADE);
					out.accept(br.enzo.wirelessplus.reader.Reader.READER_ITEM);
				})
				.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
				ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath(ID, "tab")), tab);
	}

	private static Item register(String name, Function<Item.Properties, Item> factory) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ID, name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key).stacksTo(1)));
	}
}
