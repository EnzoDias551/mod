package br.enzo.tbextras.stack;

import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;

/** Marca o inventário principal de uma mochila (implementado por mixin). */
public interface BigStackHandler {
	void tbextras$setOwner(BackpackWrapper owner);

	BackpackWrapper tbextras$getOwner();
}
