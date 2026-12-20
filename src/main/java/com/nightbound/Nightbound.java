package com.nightbound;

import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public class Nightbound implements ModInitializer {
	public static final String MODID = "nightbound";

	public static Identifier id(String path) {
		return Identifier.of(MODID, path);
	}

	@Override
	public void onInitialize() {
		ModSounds.init();
		ModBlocks.init();
		ModEntities.init();
		ModItems.init();
		ModNetworking.init();
		ModWorld.init();
		NightEvents.init();
		ModCommands.init();
	}
}
