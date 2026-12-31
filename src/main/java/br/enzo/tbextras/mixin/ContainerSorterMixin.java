package br.enzo.tbextras.mixin;

import br.enzo.tbextras.stack.StackSorter;
import br.enzo.tbextras.stack.Stacks;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.sorter.ContainerSorter;
import com.tiviacz.travelersbackpack.inventory.sorter.SortSelector;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ContainerSorter.class)
public class ContainerSorterMixin {
	@Inject(method = "sortBackpack", at = @At("HEAD"), cancellable = true)
	private static void tbextras$sort(BackpackWrapper wrapper, Player player, SortSelector.SortType type,
			boolean shift, CallbackInfo ci) {
		if (!shift && Stacks.multiplier(wrapper) > 1) {
			StackSorter.sort(wrapper);
			ci.cancel();
		}
	}
}
