package com.nightbound.client;

import com.nightbound.Skill;
import com.nightbound.UnlockPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class CharacterSheetScreen extends Screen {
	private static final int PW = 300;

	public CharacterSheetScreen() {
		super(Text.translatable("screen.nightbound.sheet"));
	}

	private int panelHeight() {
		int n = 0;
		for (Skill s : Skill.values()) if (s.race == ClientState.race) n++;
		return 112 + n * 24 + 8;
	}

	@Override
	protected void init() {
		int x = (this.width - PW) / 2;
		int y = (this.height - panelHeight()) / 2;
		int by = y + 112;
		for (Skill s : Skill.values()) {
			if (s.race != ClientState.race) continue;
			boolean owned = ClientState.skills.contains(s.id);
			boolean can = s.canUnlock(ClientState.race, ClientState.skills, ClientState.points);
			Text label = Text.translatable(s.nameKey()).formatted(owned ? Formatting.GREEN : s.advanced() ? Formatting.GOLD : Formatting.WHITE)
				.append(Text.literal(owned ? "  " : "  (" + s.cost + ")").formatted(Formatting.GRAY));
			Text tip = Text.translatable(s.descKey());
			if (s.requires != null && !owned) tip = tip.copy().append("\n").append(Text.translatable("skill.nightbound.requires", Text.translatable(s.requires.nameKey())).formatted(Formatting.RED));
			ButtonWidget b = ButtonWidget.builder(label, btn -> ClientPlayNetworking.send(new UnlockPayload(s.id)))
				.dimensions(x + 12, by, PW - 24, 20).tooltip(Tooltip.of(tip)).build();
			b.active = can;
			this.addDrawableChild(b);
			by += 24;
		}
	}

	@Override
	public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.renderBackground(ctx, mouseX, mouseY, delta);
		int ph = panelHeight();
		int x = (this.width - PW) / 2, y = (this.height - ph) / 2;
		ctx.fill(x - 2, y - 2, x + PW + 2, y + ph + 2, 0xFF5A0A14);
		ctx.fill(x, y, x + PW, y + ph, 0xE6120A10);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		int ph = panelHeight();
		int x = (this.width - PW) / 2, y = (this.height - ph) / 2;
		ctx.drawCenteredTextWithShadow(this.textRenderer, this.title.copy().formatted(Formatting.BOLD, Formatting.RED), this.width / 2, y + 8, 0xFFFFFF);
		ctx.fill(x + 10, y + 22, x + PW - 10, y + 23, 0xFF5A0A14);
		ctx.drawTextWithShadow(this.textRenderer, Text.translatable("screen.nightbound.race", Text.translatable(ClientState.race.translationKey())), x + 12, y + 30, 0xFFE8E0);
		if (ClientState.race == com.nightbound.Race.VAMPIRE) {
			ctx.drawTextWithShadow(this.textRenderer, Text.translatable("screen.nightbound.blood", String.valueOf(Math.round(ClientState.blood))), x + 12, y + 42, 0xFF6070);
		}
		ctx.drawTextWithShadow(this.textRenderer, Text.translatable("screen.nightbound.points", ClientState.points), x + PW - 12 - this.textRenderer.getWidth(Text.translatable("screen.nightbound.points", ClientState.points)), y + 30, 0xFFD060);

		List<OrderedText> lines = this.textRenderer.wrapLines(Text.translatable("perk.nightbound." + ClientState.race.id), PW - 24);
		int ly = y + 56;
		for (OrderedText l : lines) {
			ctx.drawTextWithShadow(this.textRenderer, l, x + 12, ly, 0xC8C0C8);
			ly += 10;
		}
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
