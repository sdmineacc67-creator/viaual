package kz.visuals;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class Config {
	public static boolean lowFire = true, noHurtCam = true, outline = true, effects = true;
	public static boolean armor = true, info = true, keys = true, toggleSprint = false;
	public static int color = 0;

	public static final String[] COLOR_NAMES = {"Радуга", "Белый", "Красный", "Зелёный", "Голубой", "Фиолетовый"};
	private static final int[] COLORS = {0, 0xFFFFFFFF, 0xFFFF4040, 0xFF40FF70, 0xFF40D0FF, 0xFFB060FF};

	public static int outlineColor() {
		if (color == 0) {
			float hue = (System.currentTimeMillis() % 3000) / 3000f;
			return 0xFF000000 | java.awt.Color.HSBtoRGB(hue, 0.8f, 1f);
		}
		return COLORS[color];
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("visuals.properties");
	}

	public static void load() {
		Properties p = new Properties();
		try (InputStream in = Files.newInputStream(file())) {
			p.load(in);
		} catch (IOException e) {
			return;
		}
		lowFire = bool(p, "lowFire", lowFire);
		noHurtCam = bool(p, "noHurtCam", noHurtCam);
		outline = bool(p, "outline", outline);
		effects = bool(p, "effects", effects);
		armor = bool(p, "armor", armor);
		info = bool(p, "info", info);
		keys = bool(p, "keys", keys);
		toggleSprint = bool(p, "toggleSprint", toggleSprint);
		try {
			color = Math.floorMod(Integer.parseInt(p.getProperty("color", "0")), COLORS.length);
		} catch (NumberFormatException ignored) {
		}
	}

	private static boolean bool(Properties p, String key, boolean fallback) {
		return Boolean.parseBoolean(p.getProperty(key, String.valueOf(fallback)));
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("lowFire", "" + lowFire);
		p.setProperty("noHurtCam", "" + noHurtCam);
		p.setProperty("outline", "" + outline);
		p.setProperty("effects", "" + effects);
		p.setProperty("armor", "" + armor);
		p.setProperty("info", "" + info);
		p.setProperty("keys", "" + keys);
		p.setProperty("toggleSprint", "" + toggleSprint);
		p.setProperty("color", "" + color);
		try (OutputStream out = Files.newOutputStream(file())) {
			p.store(out, "Visuals");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
