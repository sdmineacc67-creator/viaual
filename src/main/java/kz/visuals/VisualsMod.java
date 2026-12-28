package kz.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class VisualsMod implements ClientModInitializer {
	public static KeyBinding zoomKey;

	@Override
	public void onInitializeClient() {
		Config.load();
		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("visuals", "main"));
		KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.visuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		zoomKey = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.visuals.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (menuKey.wasPressed()) client.setScreen(new MenuScreen());
			if (Config.toggleSprint && client.player != null) client.options.sprintKey.setPressed(true);
		});
		HudElementRegistry.addLast(Identifier.of("visuals", "hud"), Hud::render);
	}
}
