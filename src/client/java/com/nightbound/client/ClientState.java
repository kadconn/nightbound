package com.nightbound.client;

import com.nightbound.Race;

import java.util.HashSet;
import java.util.Set;

public final class ClientState {
	public static Race race = Race.HUMAN;
	public static float blood = 100f;
	public static int points = 0;
	public static Set<String> skills = new HashSet<>();

	private ClientState() {}
}
