package br.enzo.tbextras.upgrade;

import java.util.Optional;

import com.tiviacz.travelersbackpack.init.ModDataComponents;
import com.tiviacz.travelersbackpack.inventory.UpgradeManager;
import com.tiviacz.travelersbackpack.inventory.upgrades.UpgradeBase;
import com.tiviacz.travelersbackpack.item.upgrade.UpgradeItem;
import com.tiviacz.travelersbackpack.util.ContainerContentsHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.apache.commons.lang3.function.TriFunction;

/** Um item de upgrade qualquer do addon; a lógica fica na classe do upgrade. */
public class ExtraUpgradeItem<T extends FilteredUpgrade<T>> extends UpgradeItem {
	public interface Factory<T> {
		T create(UpgradeManager manager, int slot, NonNullList<ItemStack> filter);
	}

	private final Class<T> type;
	private final Factory<T> factory;
	private final boolean ticking;
	private final boolean worksAsBlock;

	public ExtraUpgradeItem(Properties properties, String name, Class<T> type, Factory<T> factory,
			boolean ticking, boolean worksAsBlock) {
		super(properties, "tbextras_" + name + "_upgrade");
		this.type = type;
		this.factory = factory;
		this.ticking = ticking;
		this.worksAsBlock = worksAsBlock;
	}

	@Override
	public boolean isTickingUpgrade() {
		return ticking;
	}

	@Override
	public boolean hasBlockFunctionality() {
		return worksAsBlock;
	}

	@Override
	public Class<? extends UpgradeBase<?>> getUpgradeClass() {
		return type;
	}

	@Override
	public TriFunction<UpgradeManager, Integer, ItemStack, Optional<? extends UpgradeBase<?>>> getUpgrade() {
		return (manager, slot, stack) -> {
			ItemContainerContents contents = stack.getOrDefault(ModDataComponents.BACKPACK_CONTAINER, ItemContainerContents.EMPTY);
			return Optional.of(factory.create(manager, slot, ContainerContentsHelper.getItems(contents, FilteredUpgrade.MAX_FILTER)));
		};
	}
}
