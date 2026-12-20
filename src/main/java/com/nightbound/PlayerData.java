package com.nightbound;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record PlayerData(String race, float blood, boolean rolled) {
	public static final Codec<PlayerData> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.STRING.optionalFieldOf("race", "human").forGetter(PlayerData::race),
		Codec.FLOAT.optionalFieldOf("blood", 100f).forGetter(PlayerData::blood),
		Codec.BOOL.optionalFieldOf("rolled", false).forGetter(PlayerData::rolled)
	).apply(i, PlayerData::new));

	public static final PlayerData DEFAULT = new PlayerData("human", 100f, false);

	public PlayerData withRace(Race r) {
		return new PlayerData(r.id, blood, rolled);
	}

	public PlayerData withBlood(float b) {
		return new PlayerData(race, Math.max(0f, Math.min(100f, b)), rolled);
	}

	public PlayerData withRolled(boolean r) {
		return new PlayerData(race, blood, r);
	}
}
