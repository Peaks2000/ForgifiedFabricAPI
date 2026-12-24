package net.fabricmc.fabric.impl.command;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class FabricCommandApiV2 implements ModInitializer {
	@Override
	public void onInitialize() {
		NeoForge.EVENT_BUS.addListener(
				RegisterCommandsEvent.class,
				event -> CommandRegistrationCallback.EVENT.invoker()
						.register(event.getDispatcher(), event.getBuildContext(), event.getCommandSelection())
		);
	}
}
