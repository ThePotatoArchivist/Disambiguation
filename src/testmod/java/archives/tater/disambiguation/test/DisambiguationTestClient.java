package archives.tater.disambiguation.test;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;

import net.minecraft.network.chat.Component;

public class DisambiguationTestClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemComponentTooltipProviderRegistry.addFirst(DisambiguationTest.TEST, component -> (context, consumer, flag, components) -> {
            consumer.accept(Component.literal("hi"));
        });
    }
}
