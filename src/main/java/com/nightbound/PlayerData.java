package com.nightbound;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public record PlayerData(String race, float blood, boolean rolled, int points, String skills) {
	public static final Codec<PlayerData> CODEC = RecordCodecBuilder.create(i -> i.group(
		Codec.STRING.optionalFieldOf("race", "human").forGetter(PlayerData::race),
		Codec.FLOAT.optionalFieldOf("blood", 100f).forGetter(PlayerData::blood),
		Codec.BOOL.optionalFieldOf("rolled", false).forGetter(PlayerData::rolled),
		Codec.INT.optionalFieldOf("points", 0).forGetter(PlayerData::points),
		Codec.STRING.optionalFieldOf("skills", "").forGetter(PlayerData::skills)
	).apply(i, PlayerData::new));

	public static final PlayerData DEFAULT = new PlayerData("human", 100f, false, 0, "");

	public Set<String> skillSet() {
		return skills.isEmpty() ? new HashSet<>() : new HashSet<>(Arrays.asList(skills.split(",")));
	}

	public boolean has(Skill s) {
		return skillSet().contains(s.id);
	}

	public PlayerData withRace(Race r) {
		return new PlayerData(r.id, blood, rolled, points, race.equals(r.id) ? skills : "");
	}

	public PlayerData withBlood(float b) {
		return new PlayerData(race, Math.max(0f, Math.min(100f, b)), rolled, points, skills);
	}

	public PlayerData withRolled(boolean r) {
		return new PlayerData(race, blood, r, points, skills);
	}

	public PlayerData withPoints(int p) {
		return new PlayerData(race, blood, rolled, Math.max(0, p), skills);
	}

	public PlayerData withSkill(Skill s) {
		Set<String> set = skillSet();
		set.add(s.id);
		return new PlayerData(race, blood, rolled, points - s.cost, String.join(",", set));
	}
}
