package kz.visuals.mixin;

import kz.visuals.Config;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class FireMixin {
	@Inject(method = "renderFireOverlay", at = @At("HEAD"))
	private static void visuals$lower(MatrixStack matrices, VertexConsumerProvider consumers, Sprite sprite, CallbackInfo ci) {
		matrices.push();
		if (Config.LOW_FIRE.enabled) matrices.translate(0f, -0.15f * (Config.LOW_FIRE.variant + 1), 0f);
	}

	@Inject(method = "renderFireOverlay", at = @At("RETURN"))
	private static void visuals$restore(MatrixStack matrices, VertexConsumerProvider consumers, Sprite sprite, CallbackInfo ci) {
		matrices.pop();
	}
}
