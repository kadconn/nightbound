package com.nightbound;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ModNetworking {
	private ModNetworking() {}

	public static void init() {
		PayloadTypeRegistry.playS2C().register(SyncPayload.ID, SyncPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(UnlockPayload.ID, UnlockPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(UnlockPayload.ID, (payload, context) -> {
			ServerPlayerEntity p = context.player();
			Skill s = Skill.byId(payload.skill());
			if (s == null) return;
			PlayerData d = ModData.get(p);
			if (s.canUnlock(Race.fromId(d.race()), d.skillSet(), d.points())) {
				ModData.set(p, d.withSkill(s));
			}
		});
	}

	public static void sync(ServerPlayerEntity p) {
		PlayerData d = ModData.get(p);
		ServerPlayNetworking.send(p, new SyncPayload(d.race(), d.blood(), d.points(), d.skills()));
	}
}
