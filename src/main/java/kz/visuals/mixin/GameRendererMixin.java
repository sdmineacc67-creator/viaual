package kz.visuals.mixin;

import kz.visuals.Config;
import kz.visuals.VisualsMod;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
	private void visuals$noHurtCam(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
		if (Config.NO_HURT.enabled) ci.cancel();
	}

	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void visuals$zoom(CallbackInfoReturnable<Float> cir) {
		if (Config.ZOOM.enabled && VisualsMod.zoomKey != null && VisualsMod.zoomKey.isPressed()) {
			cir.setReturnValue(cir.getReturnValueF() / (2f + 2f * Config.ZOOM.variant));
		}
	}
}
