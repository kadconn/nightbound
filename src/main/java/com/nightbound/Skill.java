package com.nightbound;

import java.util.Set;

/** Habilidades desbloqueáveis com pontos. Cada uma pertence a uma origem e pode exigir outra habilidade. */
public enum Skill {
	// Vampiro
	BLOOD_ECONOMY("blood_economy", Race.VAMPIRE, 2, null),
	SANGUINE_BITE("sanguine_bite", Race.VAMPIRE, 3, null),
	SUN_RESISTANCE("sun_resistance", Race.VAMPIRE, 4, null),
	DAYWALKER("daywalker", Race.VAMPIRE, 10, SUN_RESISTANCE),
	// Lobisomem
	FERAL_CLAWS("feral_claws", Race.WEREWOLF, 3, null),
	THICK_HIDE("thick_hide", Race.WEREWOLF, 4, null),
	MOON_BOND("moon_bond", Race.WEREWOLF, 8, FERAL_CLAWS),
	// Caçador
	KEEN_EYES("keen_eyes", Race.HUNTER, 3, null),
	SILVER_MASTERY("silver_mastery", Race.HUNTER, 5, KEEN_EYES);

	public final String id;
	public final Race race;
	public final int cost;
	public final Skill requires;

	Skill(String id, Race race, int cost, Skill requires) {
		this.id = id;
		this.race = race;
		this.cost = cost;
		this.requires = requires;
	}

	public boolean advanced() {
		return requires != null;
	}

	public String nameKey() { return "skill.nightbound." + id; }
	public String descKey() { return "skill.nightbound." + id + ".desc"; }

	public boolean canUnlock(Race current, Set<String> owned, int points) {
		return current == race && !owned.contains(id) && points >= cost && (requires == null || owned.contains(requires.id));
	}

	public static Skill byId(String id) {
		for (Skill s : values()) if (s.id.equals(id)) return s;
		return null;
	}
}
