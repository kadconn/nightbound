package com.nightbound;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ModNetworking {
	private ModNetworking() {}

	public static void init() {
		PayloadTypeRegistry.playS2C().register(SyncPayload.ID, SyncPayload.CODEC);
	}

	public static void sync(ServerPlayerEntity p) {
		PlayerData d = ModData.get(p);
		ServerPlayNetworking.send(p, new SyncPayload(d.race(), d.blood()));
	}
}
