package net.fabricmc.fabric.mixin.registry.sync;

import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(NewDatapackRegistryEvent.class)
public interface NewDatapackRegistryEventAccessor {
	@Invoker("<init>")
	static NewDatapackRegistryEvent create() {
		throw new UnsupportedOperationException();
	}

	@Invoker
	void invokeProcess();
}
