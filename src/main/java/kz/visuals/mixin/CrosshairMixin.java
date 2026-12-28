package kz.visuals.mixin;

import kz.visuals.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class CrosshairMixin {
	@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
	private void visuals$crosshair(DrawContext ctx, RenderTickCounter counter, CallbackInfo ci) {
		if (!Config.CROSS.enabled || !MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) return;
		ci.cancel();
		int x = ctx.getScaledWindowWidth() / 2, y = ctx.getScaledWindowHeight() / 2;
		int color = Config.color(Config.CROSS);
		ctx.fill(x - 6, y, x - 2, y + 1, color);
		ctx.fill(x + 3, y, x + 7, y + 1, color);
		ctx.fill(x, y - 6, x + 1, y - 2, color);
		ctx.fill(x, y + 3, x + 1, y + 7, color);
		ctx.fill(x, y, x + 1, y + 1, color);
	}
}
