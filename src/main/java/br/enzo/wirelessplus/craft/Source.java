package br.enzo.wirelessplus.craft;

import net.minecraft.core.BlockPos;

/** Um padrão e o Crafter onde ele está guardado. */
public record Source(PatternData pattern, BlockPos crafter) {}
