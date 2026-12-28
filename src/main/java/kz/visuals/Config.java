package kz.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class Config {
	public static final List<Module> ALL = new ArrayList<>();
	private static final String[] COLORS = {"Радуга", "Белый", "Красный", "Зелёный", "Голубой", "Фиолетовый"};
	private static final int[] ARGB = {0, 0xFFFFFFFF, 0xFFFF4040, 0xFF40FF70, 0xFF40D0FF, 0xFFB060FF};

	public static final Module SKIN = add("skin", "Персонаж", "Косметика", false, 0, "Аниме-тянка", "Кот", "Робот", "Ниндзя", "Свой (skin.png)");
	public static final Module CAPE = add("cape", "Плащ", "Косметика", false, 0, "Огонь", "Космос", "Море", "Сакура", "Свой (cape.png)");
	public static final Module WINGS = add("wings", "Крылья", "Косметика", false, 0, COLORS);
	public static final Module HAT = add("hat", "Китайская шляпа", "Косметика", false, 0, COLORS);
	public static final Module HALO = add("halo", "Нимб", "Косметика", false, 0, COLORS);
	public static final Module TRAIL = add("trail", "След за игроком", "Косметика", false, 0, COLORS);

	public static final Module LOW_FIRE = add("lowFire", "Маленький огонь", "Визуал", true, 1, "Чуть ниже", "Низко", "Очень низко");
	public static final Module NO_HURT = add("noHurtCam", "No Hurt Cam", "Визуал", true, 0);
	public static final Module OUTLINE = add("outline", "Block Outline", "Визуал", true, 0, COLORS);
	public static final Module WIDTH = add("width", "Толстая обводка", "Визуал", true, 0, "x2", "x3", "x5");
	public static final Module MINI = add("mini", "Мини-предметы", "Визуал", false, 1, "Маленькие", "Средне-мини", "Крошечные");
	public static final Module HITS = add("hits", "Частицы удара", "Визуал", true, 0, "Криты", "Сердечки", "Искры");
	public static final Module CROSS = add("cross", "Свой прицел", "Визуал", false, 3, COLORS);
	public static final Module BRIGHT = add("bright", "Fullbright", "Визуал", false, 0);

	public static final Module EFFECTS = add("effects", "Эффекты на экране", "HUD", true, 0);
	public static final Module ARMOR = add("armor", "Броня", "HUD", true, 0);
	public static final Module INFO = add("info", "FPS, пинг, XYZ", "HUD", true, 0);
	public static final Module KEYS = add("keys", "Клавиши и CPS", "HUD", true, 0);
	public static final Module CLOCK = add("clock", "Часы", "HUD", false, 0);

	public static final Module SPRINT = add("sprint", "Авто-бег", "Разное", false, 0);
	public static final Module ZOOM = add("zoom", "Зум (V)", "Разное", true, 1, "x2", "x4", "x6", "x8");

	private static Module add(String id, String title, String category, boolean on, int variant, String... variants) {
		Module m = new Module(id, title, category, on, variant, variants);
		ALL.add(m);
		return m;
	}

	public static int color(Module m) {
		if (m.variant == 0) {
			float hue = (System.currentTimeMillis() % 3000) / 3000f;
			return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.8f, 1f);
		}
		return ARGB[m.variant];
	}

	public static Path dir() {
		return FabricLoader.getInstance().getConfigDir().resolve("visuals");
	}

	public static void load() {
		Properties p = new Properties();
		try (InputStream in = Files.newInputStream(dir().resolve("settings.properties"))) {
			p.load(in);
		} catch (IOException e) {
			return;
		}
		for (Module m : ALL) {
			m.enabled = Boolean.parseBoolean(p.getProperty(m.id, String.valueOf(m.enabled)));
			try {
				int v = Integer.parseInt(p.getProperty(m.id + ".variant", String.valueOf(m.variant)));
				if (m.variants.length > 0) m.variant = Math.floorMod(v, m.variants.length);
			} catch (NumberFormatException ignored) {
			}
		}
	}

	public static void save() {
		Properties p = new Properties();
		for (Module m : ALL) {
			p.setProperty(m.id, String.valueOf(m.enabled));
			p.setProperty(m.id + ".variant", String.valueOf(m.variant));
		}
		try {
			Files.createDirectories(dir());
			try (OutputStream out = Files.newOutputStream(dir().resolve("settings.properties"))) {
				p.store(out, "Visuals");
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
