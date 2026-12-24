package archives.tater.disambiguation.mixin;

import archives.tater.disambiguation.TooltipPairAccess;

import net.fabricmc.fabric.impl.item.ItemComponentTooltipProviderRegistryImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.core.component.DataComponentType;

import java.util.List;
import java.util.Map;

@SuppressWarnings("UnstableApiUsage")
@Mixin(ItemComponentTooltipProviderRegistryImpl.class)
public interface TooltipProviderRegistryImplAccessor {
    @Accessor
    static List<TooltipPairAccess<?>> getFirst() {
        throw new UnsupportedOperationException();
    }

    @Accessor
    static List<TooltipPairAccess<?>> getLast() {
        throw new UnsupportedOperationException();
    }

    @Accessor
    static Map<DataComponentType<?>, List<TooltipPairAccess<?>>> getBefore() {
        throw new UnsupportedOperationException();
    }

    @Accessor
    static Map<DataComponentType<?>, List<TooltipPairAccess<?>>> getAfter() {
        throw new UnsupportedOperationException();
    }

    @Mixin(targets = "net.fabricmc.fabric.impl.item.ItemComponentTooltipProviderRegistryImpl$TooltipPair")
    abstract class TooltipPairMixin<T> implements TooltipPairAccess<T> {}
}
