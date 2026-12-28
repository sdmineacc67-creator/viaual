package kz.visuals.mixin;

import kz.visuals.Config;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class MiniItemsMixin {
	private static final String TARGET = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V";

	@Inject(method = TARGET, at = @At("HEAD"))
	private void visuals$shrink(LivingEntity entity, ItemStack stack, ItemDisplayContext context, MatrixStack matrices,
			OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
		matrices.push();
		if (Config.MINI.enabled && context.isFirstPerson()) {
			float scale = 0.75f - 0.2f * Config.MINI.variant;
			matrices.scale(scale, scale, scale);
		}
	}

	@Inject(method = TARGET, at = @At("RETURN"))
	private void visuals$restore(LivingEntity entity, ItemStack stack, ItemDisplayContext context, MatrixStack matrices,
			OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
		matrices.pop();
	}
}
