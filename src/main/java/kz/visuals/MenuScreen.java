package kz.visuals;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class MenuScreen extends Screen {
	private int row;

	public MenuScreen() {
		super(Text.literal("Visuals"));
	}

	@Override
	protected void init() {
		row = 0;
		toggle("Маленький огонь", () -> Config.lowFire, () -> Config.lowFire = !Config.lowFire);
		toggle("No Hurt Cam", () -> Config.noHurtCam, () -> Config.noHurtCam = !Config.noHurtCam);
		toggle("Block Outline", () -> Config.outline, () -> Config.outline = !Config.outline);
		button(() -> "Цвет обводки: " + Config.COLOR_NAMES[Config.color],
				() -> Config.color = (Config.color + 1) % Config.COLOR_NAMES.length);
		toggle("Эффекты на экране", () -> Config.effects, () -> Config.effects = !Config.effects);
		toggle("Броня", () -> Config.armor, () -> Config.armor = !Config.armor);
		toggle("FPS, пинг, координаты", () -> Config.info, () -> Config.info = !Config.info);
		toggle("Клавиши и CPS", () -> Config.keys, () -> Config.keys = !Config.keys);
		toggle("Авто-бег", () -> Config.toggleSprint, () -> {
			Config.toggleSprint = !Config.toggleSprint;
			if (!Config.toggleSprint && client != null) client.options.sprintKey.setPressed(false);
		});
	}

	private void toggle(String name, BooleanSupplier value, Runnable action) {
		button(() -> name + ": " + (value.getAsBoolean() ? "ВКЛ" : "ВЫКЛ"), action);
	}

	private void button(Supplier<String> label, Runnable action) {
		int x = width / 2 - 100;
		int y = height / 2 - 108 + row++ * 24;
		addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> {
			action.run();
			Config.save();
			b.setMessage(Text.literal(label.get()));
		}).dimensions(x, y, 200, 20).build());
	}
}
