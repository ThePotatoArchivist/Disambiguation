package archives.tater.disambiguation;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import folk.sisby.kaleido.api.ReflectiveConfig;
import folk.sisby.kaleido.lib.quiltconfig.api.values.TrackedValue;
import folk.sisby.kaleido.lib.quiltconfig.api.values.ValueList;

import java.util.Objects;
import java.util.stream.Stream;

public class DisambiguationConfig extends ReflectiveConfig {
    public final TrackedValue<ValueList<String>> titleComponents = list("",
            Stream.of(
                    DataComponents.STORED_ENCHANTMENTS,
                    DataComponents.JUKEBOX_PLAYABLE,
                    DataComponents.INSTRUMENT
            )
                    .map(BuiltInRegistries.DATA_COMPONENT_TYPE::getKey)
                    .filter(Objects::nonNull)
                    .map(Identifier::toString)
                    .toArray(String[]::new)
    );
}
