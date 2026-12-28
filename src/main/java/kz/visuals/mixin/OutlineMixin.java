package kz.visuals.mixin;

import kz.visuals.Config;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(WorldRenderer.class)
public class OutlineMixin {
	@ModifyVariable(method = "drawBlockOutline", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private int visuals$color(int color) {
		return Config.outline ? Config.outlineColor() : color;
	}

	@ModifyVariable(method = "drawBlockOutline", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private float visuals$width(float width) {
		return Config.outline ? width * 2f : width;
	}
}
