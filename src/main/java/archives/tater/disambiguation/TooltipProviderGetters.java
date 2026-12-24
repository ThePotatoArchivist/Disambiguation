package archives.tater.disambiguation;

import archives.tater.disambiguation.mixin.TooltipProviderRegistryImplAccessor;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.component.TooltipProvider;

import com.google.common.collect.ImmutableMap;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class TooltipProviderGetters {
    private static @Nullable Map<DataComponentType<?>, TooltipProvider.Getter<?>> tooltipGetters;

    @NullMarked
    @SuppressWarnings("unchecked")
    public static <T> TooltipProvider.@Nullable Getter<T> getProviderGetter(DataComponentType<T> type) {
        if (tooltipGetters == null) {
            var builder = ImmutableMap.<DataComponentType<?>, TooltipProvider.Getter<?>>builder();

            addAll(builder, TooltipProviderRegistryImplAccessor.getFirst());
            addAll(builder, TooltipProviderRegistryImplAccessor.getLast());
            for (var list : TooltipProviderRegistryImplAccessor.getBefore().values())
                addAll(builder, list);
            for (var list : TooltipProviderRegistryImplAccessor.getAfter().values())
                addAll(builder, list);

            tooltipGetters = builder.buildKeepingLast();
        }

        return (TooltipProvider.Getter<T>) tooltipGetters.get(type);
    }

    @NullMarked
    private static void addAll(ImmutableMap.Builder<DataComponentType<?>, TooltipProvider.Getter<?>> builder, List<TooltipPairAccess<?>> pairs) {
        for (var pair : pairs)
            builder.put(pair.component(), pair.getter());
    }
}
