package archives.tater.disambiguation.test;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

import io.netty.buffer.ByteBuf;

import java.util.function.Consumer;

public final class DisambiguationTest implements ModInitializer, TooltipProvider {
    public static final Codec<DisambiguationTest> CODEC = MapCodec.unitCodec(new DisambiguationTest());
    public static final StreamCodec<ByteBuf, DisambiguationTest> STREAM_CODEC = StreamCodec.unit(new DisambiguationTest());
    public static final DataComponentType<DisambiguationTest> TEST = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            id("test"),
            DataComponentType.<DisambiguationTest>builder()
                    .persistent(CODEC)
                    .networkSynchronized(STREAM_CODEC)
                    .build()
    );

    public static final String MOD_ID = "disambiguation-test";

    @Override
    public boolean equals(Object obj) {
        return obj instanceof DisambiguationTest;
    }

    @Override
    public int hashCode() {
        return 31;
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ItemComponentTooltipProviderRegistry.addFirst(TEST);
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> consumer, TooltipFlag flag, DataComponentGetter components) {
        consumer.accept(Component.literal("hi"));
    }
}
