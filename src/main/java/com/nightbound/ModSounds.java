package com.nightbound;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;

public final class ModSounds {
	public static final SoundEvent VAMPIRE_AMBIENT = reg("entity.vampire.ambient");
	public static final SoundEvent VAMPIRE_HURT = reg("entity.vampire.hurt");
	public static final SoundEvent VAMPIRE_DEATH = reg("entity.vampire.death");
	public static final SoundEvent VAMPIRE_BLINK = reg("entity.vampire.blink");
	public static final SoundEvent VAMPIRE_BITE = reg("player.vampire_bite");
	public static final SoundEvent WEREWOLF_AMBIENT = reg("entity.werewolf.ambient");
	public static final SoundEvent WEREWOLF_HURT = reg("entity.werewolf.hurt");
	public static final SoundEvent WEREWOLF_DEATH = reg("entity.werewolf.death");
	public static final SoundEvent WEREWOLF_HOWL = reg("entity.werewolf.howl");

	private ModSounds() {}

	private static SoundEvent reg(String name) {
		return Registry.register(Registries.SOUND_EVENT, Nightbound.id(name), SoundEvent.of(Nightbound.id(name)));
	}

	public static void init() {}
}
