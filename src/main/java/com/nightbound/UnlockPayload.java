package com.nightbound;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record UnlockPayload(String skill) implements CustomPayload {
	public static final CustomPayload.Id<UnlockPayload> ID = new CustomPayload.Id<>(Nightbound.id("unlock"));
	public static final PacketCodec<RegistryByteBuf, UnlockPayload> CODEC = PacketCodec.tuple(PacketCodecs.STRING, UnlockPayload::skill, UnlockPayload::new);

	@Override
	public Id<? extends CustomPayload> getId() {
		return ID;
	}
}
