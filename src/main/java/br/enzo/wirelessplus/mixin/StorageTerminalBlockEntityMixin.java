package br.enzo.wirelessplus.mixin;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.tom.storagemod.Content;
import com.tom.storagemod.block.entity.StorageTerminalBlockEntity;
import com.tom.storagemod.components.WorldPos;
import com.tom.storagemod.inventory.StoredItemStack;
import com.tom.storagemod.inventory.TerminalItemStack;
import com.tom.storagemod.util.PlayerInvUtil;

import br.enzo.wirelessplus.LongRangeTerminalItem;
import br.enzo.wirelessplus.craft.CraftEntries;

@Mixin(StorageTerminalBlockEntity.class)
public class StorageTerminalBlockEntityMixin {
	@Shadow private Map<StoredItemStack, TerminalItemStack> items;
	@Shadow private int changeCount;
	@Unique private Map<StoredItemStack, TerminalItemStack> wirelessPlus$craftables = new LinkedHashMap<>();

	// mostra no terminal os itens que os Crafters da rede sabem fazer
	@Inject(method = "updateServer", at = @At("TAIL"))
	private void wirelessPlus$showCraftables(CallbackInfo ci) {
		BlockEntity self = (BlockEntity) (Object) this;
		boolean changed = false;
		if (self.getLevel().getGameTime() % 10 == 0) {
			Map<StoredItemStack, TerminalItemStack> wanted = CraftEntries.find(self.getLevel(), self.getBlockPos());
			if (!wanted.keySet().equals(wirelessPlus$craftables.keySet())) {
				wirelessPlus$craftables = wanted;
				changed = items.keySet().removeIf(k -> CraftEntries.isCraft(k.getStack()) && !wanted.containsKey(k));
			}
		}
		for (var e : wirelessPlus$craftables.entrySet()) {
			if (!items.containsKey(e.getKey())) {
				items.put(e.getKey(), e.getValue());
				changed = true;
			}
		}
		if (changed) changeCount++;
	}

	@Inject(method = "canInteractWith", at = @At("HEAD"), cancellable = true)
	private void wirelessPlus$longRange(Player player, boolean menuCheck, CallbackInfoReturnable<Boolean> cir) {
		BlockEntity self = (BlockEntity) (Object) this;
		if (!(self.getLevel() instanceof ServerLevel level) || level.getBlockEntity(self.getBlockPos()) != self) return;

		// Só libera o terminal ao qual o controle está vinculado
		ItemStack found = PlayerInvUtil.findItem(player, s -> {
			if (!(s.getItem() instanceof LongRangeTerminalItem item) || !item.allows(player.level(), level)) return false;
			WorldPos pos = s.get(Content.boundPosComponent.get());
			return pos != null && pos.dim() == level.dimension() && pos.pos().equals(self.getBlockPos());
		}, ItemStack.EMPTY, s -> s);

		if (!found.isEmpty()) {
			if (level.getGameTime() % 100 == 0) {
				LongRangeTerminalItem.keepLoaded(level, found.get(Content.boundPosComponent.get()));
			}
			cir.setReturnValue(true);
		}
	}
}
