package com.nightbound.client;

import com.nightbound.Nightbound;
import com.nightbound.Race;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;

public final class BloodHud {
	private static final Identifier FULL = Nightbound.id("textures/gui/blood_full.png");
	private static final Identifier HALF = Nightbound.id("textures/gui/blood_half.png");
	private static final Identifier EMPTY = Nightbound.id("textures/gui/blood_empty.png");

	private BloodHud() {}

	public static void init() {
		HudRenderCallback.EVENT.register(BloodHud::render);
	}

	private static void render(DrawContext ctx, RenderTickCounter tick) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (ClientState.race != Race.VAMPIRE || mc.player == null || mc.options.hudHidden) return;
		if (mc.interactionManager == null || !mc.interactionManager.hasStatusBars()) return;
		int w = ctx.getScaledWindowWidth();
		int h = ctx.getScaledWindowHeight();
		int y = h - 49 - (mc.player.isSubmergedInWater() ? 10 : 0);
		int shake = ClientState.blood <= 15f ? (int) (mc.world.getTime() % 2) : 0;
		for (int i = 0; i < 10; i++) {
			int x = w / 2 + 91 - i * 8 - 9;
			float v = ClientState.blood - i * 10f;
			Identifier tex = v >= 10f ? FULL : v >= 5f ? HALF : EMPTY;
			ctx.drawTexture(tex, x, y + shake, 0, 0, 9, 9, 9, 9);
		}
	}
}
