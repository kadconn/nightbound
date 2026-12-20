package com.nightbound.client;

import com.nightbound.ModEntities;
import com.nightbound.Race;
import com.nightbound.SyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class NightboundClient implements ClientModInitializer {
	private static KeyBinding sheetKey;

	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(ModEntities.VAMPIRE, ctx -> new SupernaturalRenderer<com.nightbound.entity.VampireEntity>(ctx, "vampire"));
		EntityRendererRegistry.register(ModEntities.WEREWOLF, ctx -> new SupernaturalRenderer<com.nightbound.entity.WerewolfEntity>(ctx, "werewolf"));

		ClientPlayNetworking.registerGlobalReceiver(SyncPayload.ID, (payload, context) -> {
			Race newRace = Race.fromId(payload.race());
			Set<String> newSkills = payload.skills().isEmpty() ? new HashSet<>() : new HashSet<>(Arrays.asList(payload.skills().split(",")));
			boolean changed = newRace != ClientState.race || payload.points() != ClientState.points || !newSkills.equals(ClientState.skills);
			ClientState.race = newRace;
			ClientState.blood = payload.blood();
			ClientState.points = payload.points();
			ClientState.skills = newSkills;
			if (changed && context.client().currentScreen instanceof CharacterSheetScreen) {
				context.client().setScreen(new CharacterSheetScreen());
			}
		});

		BloodHud.init();

		sheetKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.nightbound.sheet", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.nightbound"));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (sheetKey.wasPressed()) {
				if (client.currentScreen == null) client.setScreen(new CharacterSheetScreen());
			}
		});
	}
}
