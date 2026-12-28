package kz.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public final class Skins {
	private static final String[] SKINS = {"anime", "cat", "robot", "ninja"};
	private static final String[] CAPES = {"fire", "space", "sea", "sakura"};
	private static boolean customSkin, customCape;

	/** Loads the player's own PNG files from config/visuals, if present. */
	public static void reload() {
		customSkin = load("skin.png", "textures/skin/custom.png", 64);
		customCape = load("cape.png", "textures/cape/custom.png", 32);
	}

	private static boolean load(String file, String path, int height) {
		try (InputStream in = Files.newInputStream(Config.dir().resolve(file))) {
			NativeImage image = NativeImage.read(in);
			if (image.getWidth() != 64 || image.getHeight() != height) {
				image.close();
				return false;
			}
			MinecraftClient.getInstance().getTextureManager().registerTexture(
					Identifier.of("visuals", path), new NativeImageBackedTexture(() -> "visuals " + file, image));
			return true;
		} catch (IOException e) {
			return false;
		}
	}

	private static AssetInfo.TextureAsset asset(String path) {
		return new AssetInfo.TextureAssetInfo(Identifier.of("visuals", path));
	}

	public static SkinTextures apply(SkinTextures original) {
		AssetInfo.TextureAsset body = original.body();
		AssetInfo.TextureAsset cape = original.cape();
		PlayerSkinType model = original.model();
		if (Config.SKIN.enabled) {
			int v = Config.SKIN.variant;
			if (v < SKINS.length || customSkin) {
				body = asset("skin/" + (v < SKINS.length ? SKINS[v] : "custom"));
				model = PlayerSkinType.WIDE;
			}
		}
		if (Config.CAPE.enabled) {
			int v = Config.CAPE.variant;
			if (v < CAPES.length || customCape) cape = asset("cape/" + (v < CAPES.length ? CAPES[v] : "custom"));
		}
		return new SkinTextures(body, cape, original.elytra(), model, original.secure());
	}
}
