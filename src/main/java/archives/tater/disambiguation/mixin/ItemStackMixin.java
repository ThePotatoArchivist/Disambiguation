package archives.tater.disambiguation.mixin;

import archives.tater.disambiguation.Disambiguation;
import archives.tater.disambiguation.TooltipProviderGetters;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

import org.jspecify.annotations.Nullable;

import java.util.LinkedList;
import java.util.Objects;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin implements DataComponentHolder {
	@Shadow
	public abstract Item getItem();

	@WrapMethod(
			method = "getItemName"
	)
	private Component replaceName(Operation<Component> original) {
		for (var type : Disambiguation.getTitleComponents()) {
			var tooltipProvider = getProvider(type, this);
			if (tooltipProvider == null) continue;

			var lines = new LinkedList<Component>();
			tooltipProvider.addToTooltip(Item.TooltipContext.EMPTY, lines::add, TooltipFlag.NORMAL, this);
            if (lines.size() != 1) continue;

			var name = lines.getFirst();
			if (!Objects.equals(name.getStyle().getColor(), TextColor.GRAY)) return name;
            return name.copy().withStyle(style -> style.withColor((TextColor) null));
        }
		return original.call();
	}

	@Unique
    private <T> @Nullable TooltipProvider getProvider(DataComponentType<T> type, DataComponentGetter components) {
		var component = components.get(type);
		if (component == null) return null;

		var getter = TooltipProviderGetters.getProviderGetter(type);
		if (getter != null)
			return getter.get(component);

		if (component instanceof TooltipProvider tooltipProvider)
			return tooltipProvider;

		return null;
	}

    @WrapOperation(
			method = "addToTooltip(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/world/item/component/TooltipProvider$Getter;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/TooltipProvider;addToTooltip(Lnet/minecraft/world/item/Item$TooltipContext;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;Lnet/minecraft/core/component/DataComponentGetter;)V")
	)
	private void addItemName(TooltipProvider instance, Item.TooltipContext tooltipContext, Consumer<Component> componentConsumer, TooltipFlag tooltipFlag, DataComponentGetter dataComponentGetter, Operation<Void> original, DataComponentType<?> type) {
		if (!Disambiguation.getTitleComponents().contains(type)) {
			original.call(instance, tooltipContext, componentConsumer, tooltipFlag, dataComponentGetter);
			return;
		}

		var lines = new LinkedList<Component>();
		original.call(instance, tooltipContext, (Consumer<Component>) lines::add, tooltipFlag, dataComponentGetter);
		if (lines.size() != 1) {
			lines.forEach(componentConsumer);
			return;
		}

		componentConsumer.accept(getItem().getName((ItemStack) (Object) this).copy().withColor(TextColor.GRAY));
	}
}