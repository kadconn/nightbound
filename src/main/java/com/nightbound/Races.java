package com.nightbound;

import com.nightbound.entity.VampireEntity;
import com.nightbound.entity.WerewolfEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;

public final class Races {
	private Races() {}

	/** Raça de qualquer entidade (apenas jogadores do servidor possuem dados). */
	public static Race of(Entity e) {
		if (e instanceof ServerPlayerEntity sp) return Race.fromId(ModData.get(sp).race());
		if (e instanceof VampireEntity) return Race.VAMPIRE;
		if (e instanceof WerewolfEntity) return Race.WEREWOLF;
		return Race.HUMAN;
	}

	public static boolean isSupernatural(Entity e) {
		Race r = of(e);
		return r == Race.VAMPIRE || r == Race.WEREWOLF;
	}
}
