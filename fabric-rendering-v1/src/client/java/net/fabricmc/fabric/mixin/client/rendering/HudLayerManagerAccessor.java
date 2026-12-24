package net.fabricmc.fabric.mixin.client.rendering;

import net.neoforged.neoforge.client.gui.HudLayerManager;
import net.neoforged.neoforge.client.gui.HudLayerManager.NamedLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(HudLayerManager.class)
public interface HudLayerManagerAccessor {
	@Accessor
	List<NamedLayer> getLayers();
}
