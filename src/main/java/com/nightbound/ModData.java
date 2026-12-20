package com.nightbound;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public final class ModData {
	public static final AttachmentType<PlayerData> PLAYER_DATA = AttachmentRegistry.<PlayerData>builder()
		.persistent(PlayerData.CODEC)
		.copyOnDeath()
		.buildAndRegister(Nightbound.id("player_data"));

	private ModData() {}

	public static PlayerData get(ServerPlayerEntity p) {
		return p.getAttachedOrElse(PLAYER_DATA, PlayerData.DEFAULT);
	}

	/** Grava e sincroniza com o cliente. */
	public static void set(ServerPlayerEntity p, PlayerData d) {
		p.setAttached(PLAYER_DATA, d);
		ModNetworking.sync(p);
	}

	public static void setRace(ServerPlayerEntity p, Race r) {
		set(p, get(p).withRace(r).withBlood(100f));
	}

	public static boolean has(ServerPlayerEntity p, Skill s) {
		return get(p).has(s);
	}

	public static void addPoints(ServerPlayerEntity p, int n) {
		set(p, get(p).withPoints(get(p).points() + n));
		p.sendMessage(Text.translatable("msg.nightbound.points", n), true);
	}

	/** Infecção por mordida/ataque de criatura. Só humanos podem ser transformados; caçadores são imunes. */
	public static void infect(ServerPlayerEntity p, Race target) {
		if (Races.of(p) != Race.HUMAN) return;
		setRace(p, target);
		p.sendMessage(Text.translatable(target == Race.VAMPIRE ? "msg.nightbound.turned_vampire" : "msg.nightbound.turned_werewolf"), false);
		p.getWorld().playSound(null, p.getBlockPos(), SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.PLAYERS, 0.4f, 1.6f);
	}
}
