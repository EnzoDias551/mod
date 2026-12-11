package br.enzo.wirelessplus.craft;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Receita salva num Padrão. "machine" = mandar para o bloco encostado no Crafter. */
public record PatternData(boolean machine, List<Item> inputs, Item output, int count) {
	public static final Codec<PatternData> CODEC = RecordCodecBuilder.create(b -> b.group(
			Codec.BOOL.fieldOf("furnace").forGetter(PatternData::machine),
			BuiltInRegistries.ITEM.byNameCodec().listOf().fieldOf("inputs").forGetter(PatternData::inputs),
			BuiltInRegistries.ITEM.byNameCodec().fieldOf("output").forGetter(PatternData::output),
			Codec.INT.fieldOf("count").forGetter(PatternData::count)
			).apply(b, PatternData::new));

	public Map<Item, Integer> totals() {
		Map<Item, Integer> m = new LinkedHashMap<>();
		for (Item i : inputs) {
			if (i != Items.AIR) m.merge(i, 1, Integer::sum);
		}
		return m;
	}
}
