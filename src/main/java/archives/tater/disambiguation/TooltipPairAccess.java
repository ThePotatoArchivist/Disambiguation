package archives.tater.disambiguation;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.component.TooltipProvider;

/// Implemented on [net.fabricmc.fabric.impl.item.ItemComponentTooltipProviderRegistryImpl.TooltipPair]
@SuppressWarnings("UnstableApiUsage")
public interface TooltipPairAccess<T> {
    DataComponentType<T> component();

    TooltipProvider.Getter<T> getter();
}
