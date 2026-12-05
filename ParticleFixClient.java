package com.particlefix;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ParticleFixClient implements ClientModInitializer {
	private int tick;

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			if (++tick % 5 == 0) ParticleTracker.scan(mc);
		});
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath("particlefix", "hud"), this::render);
	}

	private void render(GuiGraphicsExtractor g, net.minecraft.client.DeltaTracker dt) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui) return;
		g.text(mc.font, "Частицы рядом: " + ParticleTracker.total, 6, 6, 0xFFFFFFFF, true);
		if (!ParticleTracker.hasTarget) {
			g.text(mc.font, "Больше всего: —", 6, 18, 0xFFAAAAAA, true);
			return;
		}
		g.text(mc.font, "Больше всего: чанк [" + ParticleTracker.bestChunkX + ", " + ParticleTracker.bestChunkZ
				+ "] — " + ParticleTracker.bestCount, 6, 18, 0xFFFFFF55, true);

		Vec3 c = ParticleTracker.bestCenter();
		double dx = c.x - mc.player.getX(), dz = c.z - mc.player.getZ();
		float worldYaw = (float) (Math.atan2(-dx, dz) * 180.0 / Math.PI);
		float rel = Mth.wrapDegrees(worldYaw - mc.player.getYRot());

		int cx = 30, cy = 52;
		g.pose().pushMatrix();
		g.pose().translate(cx, cy);
		g.pose().rotate((float) Math.toRadians(rel));
		int col = 0xFFFF5555;
		g.fill(-1, -4, 2, 12, col);
		for (int i = 0; i < 8; i++) g.fill(-i, -14 + i, i + 1, -13 + i, col);
		g.pose().popMatrix();
	}
}
