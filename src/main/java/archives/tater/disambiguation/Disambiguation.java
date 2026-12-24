package archives.tater.disambiguation;

import archives.tater.disambiguation.mixin.TooltipProviderRegistryImplAccessor;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.TooltipProvider;

import com.google.common.collect.ImmutableMap;
import folk.sisby.kaleido.lib.quiltconfig.api.values.TrackedValue;
import folk.sisby.kaleido.lib.quiltconfig.api.values.ValueList;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Disambiguation implements ClientModInitializer {
	public static final String MOD_ID = "disambiguation";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final DisambiguationConfig CONFIG = DisambiguationConfig.createToml(
			FabricLoader.getInstance().getConfigDir(),
			"",
			MOD_ID,
			DisambiguationConfig.class
	);

	private static Set<DataComponentType<?>> titleComponents = parseComponentTypes(CONFIG.titleComponents);

	private static @Nullable Map<DataComponentType<?>, TooltipProvider.Getter<?>> tooltipGetters;

	public static @Unmodifiable Set<DataComponentType<?>> getTitleComponents() {
		return titleComponents;
	}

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

	private static void addAll(ImmutableMap.Builder<DataComponentType<?>, TooltipProvider.Getter<?>> builder, List<TooltipPairAccess<?>> pairs) {
		for (var pair : pairs)
			builder.put(pair.component(), pair.getter());
	}

	@Override
	public void onInitializeClient() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.
		CONFIG.titleComponents.registerCallback(trackedValue ->
				titleComponents = parseComponentTypes(trackedValue)
		);
	}

	private static Set<DataComponentType<?>> parseComponentTypes(TrackedValue<ValueList<String>> raw) {
		return parseComponentTypes(raw.value());
	}

	private static Set<DataComponentType<?>> parseComponentTypes(List<String> raw) {
		return raw.stream()
				.<DataComponentType<?>>mapMulti((stringId, yield) -> {
					var id = Identifier.tryParse(stringId);
					if (id == null) {
						LOGGER.warn("Config: Invalid component id \"{}\"", stringId);
						return;
					}

					var type = BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(id);
					if (type == null) {
						LOGGER.warn("Config: Component {} does not exist", id);
						return;
					}

					yield.accept(type);
				})
				.collect(Collectors.toUnmodifiableSet());
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
