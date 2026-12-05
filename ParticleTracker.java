package com.particlefix;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ParticleTracker {
	public static final int RADIUS = 8;
	/** Исключения: id частиц, содержащие эти подстроки, не считаются. Правьте при необходимости. */
	private static final String[] EXCLUDED_ID_PARTS = {"azalea", "spore_blossom", "portal"};

	private static final List<Particle> tracked = new ArrayList<>();

	public static volatile int total = 0;
	public static volatile boolean hasTarget = false;
	public static volatile int bestChunkX, bestChunkZ, bestCount;

	private static boolean excluded(ParticleOptions o) {
		var key = BuiltInRegistries.PARTICLE_TYPE.getKey(o.getType());
		String id = key == null ? "" : key.getPath();
		for (String s : EXCLUDED_ID_PARTS) if (id.contains(s)) return true;
		if (o instanceof BlockParticleOption b && b.getState().is(Blocks.GRAVEL)) return true;
		return false;
	}

	public static void add(ParticleOptions options, Particle p) {
		if (excluded(options)) return;
		synchronized (tracked) { tracked.add(p); }
	}

	public static void scan(Minecraft mc) {
		if (mc.player == null || mc.level == null) {
			synchronized (tracked) { tracked.clear(); }
			total = 0; hasTarget = false;
			return;
		}
		int pcx = mc.player.getBlockX() >> 4, pcz = mc.player.getBlockZ() >> 4;
		Map<Long, Integer> counts = new HashMap<>();
		int sum = 0;
		synchronized (tracked) {
			tracked.removeIf(p -> !p.isAlive());
			for (Particle p : tracked) {
				AABB bb = p.getBoundingBox();
				int cx = ((int) Math.floor((bb.minX + bb.maxX) * 0.5)) >> 4;
				int cz = ((int) Math.floor((bb.minZ + bb.maxZ) * 0.5)) >> 4;
				if (Math.abs(cx - pcx) > RADIUS || Math.abs(cz - pcz) > RADIUS) continue;
				counts.merge(((long) cx << 32) | (cz & 0xFFFFFFFFL), 1, Integer::sum);
				sum++;
			}
		}
		int best = 0; long bestKey = 0;
		for (var e : counts.entrySet()) if (e.getValue() > best) { best = e.getValue(); bestKey = e.getKey(); }
		total = sum;
		hasTarget = best > 0;
		bestCount = best;
		bestChunkX = (int) (bestKey >> 32);
		bestChunkZ = (int) bestKey;
	}

	public static Vec3 bestCenter() {
		return new Vec3(bestChunkX * 16 + 8, 0, bestChunkZ * 16 + 8);
	}
}
