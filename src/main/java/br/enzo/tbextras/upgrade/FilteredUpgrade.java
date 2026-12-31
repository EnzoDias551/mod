package br.enzo.tbextras.upgrade;

import java.util.ArrayList;
import java.util.List;

import com.mojang.datafixers.util.Pair;
import com.tiviacz.travelersbackpack.client.screens.BackpackScreen;
import com.tiviacz.travelersbackpack.client.screens.widgets.UpgradeWidgetBase;
import com.tiviacz.travelersbackpack.client.screens.widgets.WidgetBase;
import com.tiviacz.travelersbackpack.init.ModDataComponents;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.UpgradeManager;
import com.tiviacz.travelersbackpack.inventory.menu.BackpackBaseMenu;
import com.tiviacz.travelersbackpack.inventory.menu.slot.FilterSlotItemHandler;
import com.tiviacz.travelersbackpack.inventory.upgrades.IEnable;
import com.tiviacz.travelersbackpack.inventory.upgrades.Point;
import com.tiviacz.travelersbackpack.inventory.upgrades.UpgradeBase;
import com.tiviacz.travelersbackpack.inventory.upgrades.filter.FilterHandler;
import com.tiviacz.travelersbackpack.inventory.upgrades.filter.IFilterSlots;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/** Base dos upgrades do addon: uma aba com espaços de filtro (3 por linha). */
public abstract class FilteredUpgrade<T extends FilteredUpgrade<T>> extends UpgradeBase<T> implements IEnable, IFilterSlots {
	public static final int MAX_FILTER = 9;

	protected final FilterHandler filter;
	private final int filterSlots;
	private final String titleKey;

	protected FilteredUpgrade(UpgradeManager manager, int slot, NonNullList<ItemStack> saved, int filterSlots, String name) {
		super(manager, slot, new Point(66, 28));
		this.filterSlots = filterSlots;
		this.titleKey = "screen.tbextras." + name;
		this.filter = new FilterHandler(saved, filterSlots) {
			@Override
			protected void onContentsChanged(int index) {
				updateDataHolderUnchecked(ModDataComponents.BACKPACK_CONTAINER, ItemContainerContents.fromItems(this.stacks));
			}
		};
	}

	@Override
	public int getFilterSlotCount() {
		return filterSlots;
	}

	@Override
	public int getSlotsInRow() {
		return 3;
	}

	public boolean isFilterEmpty() {
		for (int i = 0; i < filter.getSlots(); i++) {
			if (!filter.getStackInSlot(i).isEmpty()) return false;
		}
		return true;
	}

	public boolean isListed(ItemStack stack) {
		for (int i = 0; i < filter.getSlots(); i++) {
			ItemStack listed = filter.getStackInSlot(i);
			if (!listed.isEmpty() && listed.getItem() == stack.getItem()) return true;
		}
		return false;
	}

	@Override
	@Environment(EnvType.CLIENT)
	public WidgetBase createWidget(BackpackScreen screen, int x, int y) {
		return new UpgradeWidgetBase<>(screen, this, new Point(screen.getGuiLeft() + x, screen.getGuiTop() + y), new Point(137, 0), titleKey);
	}

	@Override
	public List<Pair<Integer, Integer>> getUpgradeSlotsPosition(int x, int y) {
		List<Pair<Integer, Integer>> positions = new ArrayList<>();
		for (int row = 0; row < getRows(); row++) {
			for (int col = 0; col < getSlotsInRow(row); col++) {
				positions.add(Pair.of(x + 7 + col * 18, y + 23 + row * 18));
			}
		}
		return positions;
	}

	@Override
	public List<? extends Slot> getUpgradeSlots(BackpackBaseMenu menu, BackpackWrapper wrapper, int x, int y) {
		List<Slot> slots = new ArrayList<>();
		for (int row = 0; row < getRows(); row++) {
			for (int col = 0; col < getSlotsInRow(row); col++) {
				slots.add(new FilterSlotItemHandler(this, filter, col + row * getSlotsInRow(), x + 7 + col * 18, y + 23 + row * 18, filterSlots));
			}
		}
		return slots;
	}
}
