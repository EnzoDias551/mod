package br.enzo.wirelessplus.craft;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import br.enzo.wirelessplus.WirelessPlus;

public final class AutoCraft {
	public static DataComponentType<PatternData> PATTERN_DATA;
	public static Item PATTERN;
	public static MenuType<EncoderMenu> ENCODER_MENU;
	public static Item CRAFTER_ITEM;
	public static Block CRAFTER;
	public static BlockEntityType<AutoCrafterBlockEntity> CRAFTER_BE;

	public static void init() {
		ENCODER_MENU = Registry.register(BuiltInRegistries.MENU, id("pattern_encoder"),
				new MenuType<>(EncoderMenu::new, FeatureFlags.VANILLA_SET));

		PATTERN_DATA = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id("pattern"),
				DataComponentType.<PatternData>builder().persistent(PatternData.CODEC).build());

		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id("crafter"));
		CRAFTER = Registry.register(BuiltInRegistries.BLOCK, blockKey,
				new AutoCrafterBlock(BlockBehaviour.Properties.of().setId(blockKey).strength(2.0f).sound(SoundType.WOOD)));
		CRAFTER_BE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id("crafter"),
				FabricBlockEntityTypeBuilder.create(AutoCrafterBlockEntity::new, CRAFTER).build());

		ResourceKey<Item> crafterKey = ResourceKey.create(Registries.ITEM, id("crafter"));
		CRAFTER_ITEM = Registry.register(BuiltInRegistries.ITEM, crafterKey,
				new BlockItem(CRAFTER, new Item.Properties().setId(crafterKey).useBlockDescriptionPrefix()));
		ResourceKey<Item> patternKey = ResourceKey.create(Registries.ITEM, id("pattern"));
		PATTERN = Registry.register(BuiltInRegistries.ITEM, patternKey,
				new PatternItem(new Item.Properties().setId(patternKey)));
	}

	private static Identifier id(String name) {
		return Identifier.fromNamespaceAndPath(WirelessPlus.ID, name);
	}
}
