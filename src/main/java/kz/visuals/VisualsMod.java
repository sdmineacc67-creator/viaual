package kz.visuals;

import kz.visuals.mixin.SimpleOptionAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class VisualsMod implements ClientModInitializer {
	public static KeyBinding zoomKey;
	private static Double oldGamma;

	@Override
	public void onInitializeClient() {
		Config.load();
		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("visuals", "main"));
		KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.visuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		zoomKey = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.visuals.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, category));

		ClientLifecycleEvents.CLIENT_STARTED.register(client -> Skins.reload());
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (menuKey.wasPressed()) client.setScreen(new MenuScreen());
			if (Config.SPRINT.enabled && client.player != null) client.options.sprintKey.setPressed(true);
			fullbright(client);
			Cosmetics.tick(client);
		});
		AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (world.isClient() && Config.HITS.enabled) {
				SimpleParticleType[] types = {ParticleTypes.CRIT, ParticleTypes.HEART, ParticleTypes.END_ROD};
				int count = Config.HITS.variant == 1 ? 3 : 14;
				for (int i = 0; i < count; i++) {
					world.addParticleClient(types[Config.HITS.variant],
							entity.getX() + Math.random() - 0.5, entity.getY() + Math.random() * entity.getHeight(),
							entity.getZ() + Math.random() - 0.5, 0, 0.05, 0);
				}
			}
			return ActionResult.PASS;
		});
		HudElementRegistry.addLast(Identifier.of("visuals", "hud"), Hud::render);
	}

	@SuppressWarnings("unchecked")
	private static void fullbright(MinecraftClient client) {
		SimpleOptionAccessor<Double> gamma = (SimpleOptionAccessor<Double>) (Object) client.options.getGamma();
		if (Config.BRIGHT.enabled) {
			if (oldGamma == null) oldGamma = Math.min(client.options.getGamma().getValue(), 1.0);
			gamma.visuals$setRawValue(16.0);
		} else if (oldGamma != null) {
			gamma.visuals$setRawValue(oldGamma);
			oldGamma = null;
		}
	}
}
