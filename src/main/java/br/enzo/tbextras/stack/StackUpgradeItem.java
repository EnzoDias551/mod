package br.enzo.tbextras.stack;

import java.util.Optional;

import com.tiviacz.travelersbackpack.inventory.UpgradeManager;
import com.tiviacz.travelersbackpack.inventory.upgrades.UpgradeBase;
import com.tiviacz.travelersbackpack.item.upgrade.UpgradeItem;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.function.TriFunction;

public class StackUpgradeItem extends UpgradeItem {
	private final int multiplier;

	public StackUpgradeItem(Properties properties, String name, int multiplier) {
		super(properties, "tbextras_" + name);
		this.multiplier = multiplier;
	}

	public int multiplier() {
		return multiplier;
	}

	@Override
	public boolean requiresEquippedBackpack() {
		return false;
	}

	@Override
	public Class<? extends UpgradeBase<?>> getUpgradeClass() {
		return StackUpgrade.class;
	}

	@Override
	public TriFunction<UpgradeManager, Integer, ItemStack, Optional<? extends UpgradeBase<?>>> getUpgrade() {
		return (manager, slot, stack) -> Optional.of(new StackUpgrade(manager, slot));
	}
}
