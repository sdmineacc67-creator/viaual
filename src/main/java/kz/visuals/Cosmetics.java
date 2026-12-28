package kz.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DustParticleEffect;

/** Particle cosmetics, visible only to you in third person (F5). */
public final class Cosmetics {
	private static int ticks;

	public static void tick(MinecraftClient mc) {
		ClientPlayerEntity p = mc.player;
		ClientWorld world = mc.world;
		if (p == null || world == null || mc.isPaused()) return;
		ticks++;

		if (Config.TRAIL.enabled && p.getVelocity().horizontalLengthSquared() > 0.005) {
			dot(world, Config.TRAIL, p.getX(), p.getY() + 0.1, p.getZ(), 1f);
		}
		if (mc.options.getPerspective().isFirstPerson() || ticks % 3 != 0) return;

		double yaw = Math.toRadians(p.bodyYaw);
		double fx = -Math.sin(yaw), fz = Math.cos(yaw);
		double rx = -fz, rz = fx;

		if (Config.WINGS.enabled) {
			double flap = Math.sin(ticks * 0.25) * 0.15;
			for (int side = -1; side <= 1; side += 2) {
				for (int i = 1; i <= 7; i++) {
					double out = i * 0.13;
					double top = 1.35 + Math.sin(i / 7.0 * Math.PI) * 0.45;
					double bottom = 0.75 + i * 0.07;
					for (double h = bottom; h <= top; h += 0.17) {
						double back = 0.3 + out * (0.2 + flap);
						dot(world, Config.WINGS, p.getX() + rx * out * side - fx * back,
								p.getY() + h, p.getZ() + rz * out * side - fz * back, 0.5f);
					}
				}
			}
		}
		if (Config.HAT.enabled) {
			for (int ring = 0; ring < 4; ring++) {
				ring(world, Config.HAT, p, 0.6 - ring * 0.17, p.getHeight() + 0.18 + ring * 0.08, 20 - ring * 5);
			}
		}
		if (Config.HALO.enabled) ring(world, Config.HALO, p, 0.3, p.getHeight() + 0.5, 14);
	}

	private static void ring(ClientWorld world, Module module, ClientPlayerEntity p, double radius, double height, int points) {
		for (int i = 0; i < points; i++) {
			double a = Math.PI * 2 * i / points;
			dot(world, module, p.getX() + Math.cos(a) * radius, p.getY() + height, p.getZ() + Math.sin(a) * radius, 0.4f);
		}
	}

	private static void dot(ClientWorld world, Module module, double x, double y, double z, float size) {
		world.addParticleClient(new DustParticleEffect(Config.color(module) & 0xFFFFFF, size), x, y, z, 0, 0, 0);
	}
}
