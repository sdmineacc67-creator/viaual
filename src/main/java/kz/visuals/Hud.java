package kz.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import java.util.ArrayDeque;

public final class Hud {
	private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
	private static boolean wasAttacking;

	public static void render(DrawContext ctx, RenderTickCounter counter) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.options.hudHidden) return;

		if (Config.INFO.enabled) {
			int ping = 0;
			if (mc.getNetworkHandler() != null) {
				PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
				if (entry != null) ping = entry.getLatency();
			}
			text(ctx, mc, "FPS: " + mc.getCurrentFps() + "  Ping: " + ping, 4, 4, 0xFFFFFFFF);
			text(ctx, mc, String.format("XYZ: %.0f %.0f %.0f  %s", mc.player.getX(), mc.player.getY(), mc.player.getZ(),
					mc.player.getHorizontalFacing().asString()), 4, 15, 0xFFFFFFFF);
		}

		if (Config.CLOCK.enabled) {
			String time = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
			text(ctx, mc, time, ctx.getScaledWindowWidth() - mc.textRenderer.getWidth(time) - 4, 4, 0xFFFFFFFF);
		}

		if (Config.EFFECTS.enabled) {
			int y = 30;
			for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
				int seconds = effect.getDuration() / 20;
				String time = effect.isInfinite() ? "∞" : String.format("%d:%02d", seconds / 60, seconds % 60);
				String name = effect.getEffectType().value().getName().getString();
				int color = !effect.isInfinite() && seconds < 10 ? 0xFFFF5555 : 0xFFAAFFAA;
				text(ctx, mc, name + " " + (effect.getAmplifier() + 1) + "  " + time, 4, y, color);
				y += 11;
			}
		}

		if (Config.ARMOR.enabled) {
			EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
			int x = ctx.getScaledWindowWidth() - 60;
			int y = ctx.getScaledWindowHeight() - 100;
			for (EquipmentSlot slot : slots) {
				ItemStack stack = mc.player.getEquippedStack(slot);
				if (!stack.isEmpty()) {
					ctx.drawItem(stack, x, y);
					if (stack.isDamageable()) {
						text(ctx, mc, "" + (stack.getMaxDamage() - stack.getDamage()), x + 20, y + 4, 0xFFFFFFFF);
					}
				}
				y += 18;
			}
		}

		long now = System.currentTimeMillis();
		boolean attacking = mc.options.attackKey.isPressed();
		if (attacking && !wasAttacking) clicks.add(now);
		wasAttacking = attacking;
		while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();

		if (Config.KEYS.enabled) {
			int x = 4;
			int y = ctx.getScaledWindowHeight() - 80;
			key(ctx, mc, mc.options.forwardKey, "W", x + 22, y, 20);
			key(ctx, mc, mc.options.leftKey, "A", x, y + 22, 20);
			key(ctx, mc, mc.options.backKey, "S", x + 22, y + 22, 20);
			key(ctx, mc, mc.options.rightKey, "D", x + 44, y + 22, 20);
			key(ctx, mc, mc.options.jumpKey, "___", x, y + 44, 64);
			text(ctx, mc, "CPS: " + clicks.size(), x + 70, y + 48, 0xFFFFFFFF);
		}
	}

	private static void key(DrawContext ctx, MinecraftClient mc, KeyBinding binding, String label, int x, int y, int w) {
		boolean down = binding.isPressed();
		ctx.fill(x, y, x + w, y + 20, down ? 0xCCFFFFFF : 0x80000000);
		int tx = x + (w - mc.textRenderer.getWidth(label)) / 2;
		text(ctx, mc, label, tx, y + 6, down ? 0xFF000000 : 0xFFFFFFFF);
	}

	private static void text(DrawContext ctx, MinecraftClient mc, String s, int x, int y, int color) {
		ctx.drawTextWithShadow(mc.textRenderer, s, x, y, color);
	}
}
