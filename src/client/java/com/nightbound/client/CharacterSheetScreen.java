package com.nightbound.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class CharacterSheetScreen extends Screen {
	public CharacterSheetScreen() {
		super(Text.translatable("screen.nightbound.sheet"));
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		int pw = 260, ph = 150;
		int x = (this.width - pw) / 2, y = (this.height - ph) / 2;
		ctx.fill(x - 2, y - 2, x + pw + 2, y + ph + 2, 0xFF5A0A14);
		ctx.fill(x, y, x + pw, y + ph, 0xE6120A10);
		ctx.drawCenteredTextWithShadow(this.textRenderer, this.title.copy().formatted(Formatting.BOLD, Formatting.RED), this.width / 2, y + 8, 0xFFFFFF);
		ctx.fill(x + 10, y + 22, x + pw - 10, y + 23, 0xFF5A0A14);

		ctx.drawTextWithShadow(this.textRenderer, Text.translatable("screen.nightbound.race", Text.translatable(ClientState.race.translationKey())), x + 12, y + 30, 0xFFE8E0);
		ctx.drawTextWithShadow(this.textRenderer, Text.translatable("screen.nightbound.blood", String.valueOf(Math.round(ClientState.blood))), x + 12, y + 44, 0xFF6070);

		List<net.minecraft.text.OrderedText> lines = this.textRenderer.wrapLines(Text.translatable("perk.nightbound." + ClientState.race.id), pw - 24);
		int ly = y + 66;
		for (net.minecraft.text.OrderedText l : lines) {
			ctx.drawTextWithShadow(this.textRenderer, l, x + 12, ly, 0xC8C0C8);
			ly += 11;
		}
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
