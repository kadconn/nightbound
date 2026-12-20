package com.nightbound;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record SyncPayload(String race, float blood, int points, String skills) implements CustomPayload {
	public static final CustomPayload.Id<SyncPayload> ID = new CustomPayload.Id<>(Nightbound.id("sync"));
	public static final PacketCodec<RegistryByteBuf, SyncPayload> CODEC = PacketCodec.tuple(
		PacketCodecs.STRING, SyncPayload::race,
		PacketCodecs.FLOAT, SyncPayload::blood,
		PacketCodecs.VAR_INT, SyncPayload::points,
		PacketCodecs.STRING, SyncPayload::skills,
		SyncPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
