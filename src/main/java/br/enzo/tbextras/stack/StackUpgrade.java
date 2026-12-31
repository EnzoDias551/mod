package br.enzo.tbextras.stack;

import java.util.ArrayList;
import java.util.List;

import com.mojang.datafixers.util.Pair;
import com.tiviacz.travelersbackpack.client.screens.BackpackScreen;
import com.tiviacz.travelersbackpack.client.screens.widgets.UpgradeWidgetBase;
import com.tiviacz.travelersbackpack.client.screens.widgets.WidgetBase;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.UpgradeManager;
import com.tiviacz.travelersbackpack.inventory.menu.BackpackBaseMenu;
import com.tiviacz.travelersbackpack.inventory.upgrades.Point;
import com.tiviacz.travelersbackpack.inventory.upgrades.UpgradeBase;
import com.tiviacz.travelersbackpack.inventory.upgrades.filter.IFilterSlots;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.inventory.Slot;

/** Aba sem espaços, só com o botão de remover. Não tem liga/desliga. */
public class StackUpgrade extends UpgradeBase<StackUpgrade> implements IFilterSlots {
	public StackUpgrade(UpgradeManager manager, int slot) {
		super(manager, slot, new Point(66, 28));
	}

	@Override
	public int getFilterSlotCount() {
		return 0;
	}

	@Override
	public int getSlotsInRow() {
		return 3;
	}

	@Override
	@Environment(EnvType.CLIENT)
	public WidgetBase createWidget(BackpackScreen screen, int x, int y) {
		return new UpgradeWidgetBase<>(screen, this, new Point(screen.getGuiLeft() + x, screen.getGuiTop() + y),
				new Point(137, 0), "screen.tbextras.stack");
	}

	@Override
	public List<Pair<Integer, Integer>> getUpgradeSlotsPosition(int x, int y) {
		return new ArrayList<>();
	}

	@Override
	public List<? extends Slot> getUpgradeSlots(BackpackBaseMenu menu, BackpackWrapper wrapper, int x, int y) {
		return new ArrayList<>();
	}
}
