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
		return Config.OUTLINE.enabled ? Config.color(Config.OUTLINE) : color;
	}

	@ModifyVariable(method = "drawBlockOutline", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private float visuals$width(float width) {
		float[] scale = {2f, 3f, 5f};
		return Config.WIDTH.enabled ? width * scale[Config.WIDTH.variant] : width;
	}
}
