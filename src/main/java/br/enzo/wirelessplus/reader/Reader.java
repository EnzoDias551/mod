package br.enzo.wirelessplus.reader;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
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

import br.enzo.wirelessplus.WirelessPlus;

public final class Reader {
	public static Block READER;
	public static BlockEntityType<ReaderBlockEntity> READER_BE;
	public static Item READER_ITEM;

	public static void init() {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id("extract_reader"));
		READER = Registry.register(BuiltInRegistries.BLOCK, blockKey,
				new ReaderBlock(BlockBehaviour.Properties.of().setId(blockKey).strength(3.0f).sound(SoundType.METAL)));
		READER_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("extract_reader"),
				FabricBlockEntityTypeBuilder.create(ReaderBlockEntity::new, READER).build());
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id("extract_reader"));
		READER_ITEM = Registry.register(BuiltInRegistries.ITEM, itemKey,
				new BlockItem(READER, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
	}

	private static Identifier id(String name) {
		return Identifier.fromNamespaceAndPath(WirelessPlus.ID, name);
	}
}
