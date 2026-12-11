package br.enzo.wirelessplus.bridge;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.mojang.serialization.Codec;

import br.enzo.wirelessplus.WirelessPlus;

public final class Bridge {
	public static final Map<Integer, Set<QuantumBridgeBlockEntity>> CHANNELS = new ConcurrentHashMap<>();
	public static DataComponentType<Integer> CHANNEL;
	public static Block BRIDGE;
	public static BlockEntityType<QuantumBridgeBlockEntity> BRIDGE_BE;
	public static Item BRIDGE_ITEM;
	public static Item LINKER;
	public static Item UPGRADE;

	public static void init() {
		CHANNEL = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("channel"),
				DataComponentType.<Integer>builder().persistent(Codec.INT).build());

		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id("quantum_bridge"));
		BRIDGE = Registry.register(BuiltInRegistries.BLOCK, blockKey,
				new QuantumBridgeBlock(BlockBehaviour.Properties.of().setId(blockKey).strength(3.0f).sound(SoundType.METAL)));
		BRIDGE_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("quantum_bridge"),
				FabricBlockEntityTypeBuilder.create(QuantumBridgeBlockEntity::new, BRIDGE).build());

		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id("quantum_bridge"));
		BRIDGE_ITEM = Registry.register(BuiltInRegistries.ITEM, itemKey,
				new BlockItem(BRIDGE, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
		ResourceKey<Item> linkerKey = ResourceKey.create(Registries.ITEM, id("quantum_linker"));
		LINKER = Registry.register(BuiltInRegistries.ITEM, linkerKey,
				new QuantumLinkerItem(new Item.Properties().setId(linkerKey).stacksTo(1)));
		ResourceKey<Item> upgradeKey = ResourceKey.create(Registries.ITEM, id("dimensional_upgrade"));
		UPGRADE = Registry.register(BuiltInRegistries.ITEM, upgradeKey,
				new DimensionalUpgradeItem(new Item.Properties().setId(upgradeKey)));

		// ao fechar o mundo, esquece as pontes carregadas
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> CHANNELS.clear());
	}

	private static Identifier id(String name) {
		return Identifier.fromNamespaceAndPath(WirelessPlus.ID, name);
	}
}
