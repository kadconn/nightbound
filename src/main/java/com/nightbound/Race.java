package com.nightbound;

public enum Race {
	HUMAN("human"), VAMPIRE("vampire"), WEREWOLF("werewolf"), HUNTER("hunter");

	public final String id;

	Race(String id) {
		this.id = id;
	}

	public String translationKey() {
		return "race.nightbound." + id;
	}

	public static Race fromId(String id) {
		for (Race r : values()) {
			if (r.id.equals(id)) return r;
		}
		return HUMAN;
	}
}
