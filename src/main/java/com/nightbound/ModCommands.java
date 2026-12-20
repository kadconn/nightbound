package com.nightbound;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class ModCommands {
	private ModCommands() {}

	public static void init() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			dispatcher.register(CommandManager.literal("nightbound")
				.requires(src -> src.hasPermissionLevel(2))
				.then(CommandManager.literal("race")
					.then(CommandManager.argument("race", StringArgumentType.word())
						.suggests((ctx, b) -> CommandSource.suggestMatching(new String[]{"human", "vampire", "werewolf", "hunter"}, b))
						.executes(ctx -> {
							ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
							Race r = Race.fromId(StringArgumentType.getString(ctx, "race"));
							ModData.setRace(p, r);
							ctx.getSource().sendFeedback(() -> Text.translatable("msg.nightbound.race_set", Text.translatable(r.translationKey())), false);
							return 1;
						})))
				.then(CommandManager.literal("blood")
					.then(CommandManager.argument("amount", FloatArgumentType.floatArg(0, 100))
						.executes(ctx -> {
							ServerPlayerEntity p = ctx.getSource().getPlayerOrThrow();
							float v = FloatArgumentType.getFloat(ctx, "amount");
							ModData.set(p, ModData.get(p).withBlood(v));
							ctx.getSource().sendFeedback(() -> Text.translatable("msg.nightbound.blood_set", v), false);
							return 1;
						})))));
	}
}
