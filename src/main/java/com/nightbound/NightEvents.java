package com.nightbound;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import org.joml.Vector3f;

public final class NightEvents {
	private static final float BIRTH_CHANCE = 0.02f; // 2% vampiro, 2% lobisomem

	private NightEvents() {}

	public static void init() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
			ServerPlayerEntity p = handler.player;
			PlayerData d = ModData.get(p);
			if (!d.rolled()) {
				float roll = p.getRandom().nextFloat();
				Race race = roll < BIRTH_CHANCE ? Race.VAMPIRE : roll < BIRTH_CHANCE * 2 ? Race.WEREWOLF : Race.HUMAN;
				ModData.set(p, d.withRace(race).withRolled(true));
				if (race == Race.VAMPIRE) p.sendMessage(Text.translatable("msg.nightbound.born_vampire"), false);
				if (race == Race.WEREWOLF) p.sendMessage(Text.translatable("msg.nightbound.born_werewolf"), false);
			} else {
				ModNetworking.sync(p);
			}
		});

		ServerPlayerEvents.AFTER_RESPAWN.register((oldP, newP, alive) -> {
			if (Races.of(newP) == Race.VAMPIRE) ModData.set(newP, ModData.get(newP).withBlood(60f));
			else ModNetworking.sync(newP);
		});

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTicks() % 20 != 0) return;
			for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
				if (p.isSpectator()) continue;
				switch (Races.of(p)) {
					case VAMPIRE -> tickVampire(p);
					case WEREWOLF -> tickWerewolf(p);
					case HUNTER -> tickHunter(p);
					default -> {}
				}
			}
		});

		// Mordida: agachado + mão vazia em uma criatura.
		UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
			if (world.isClient || hand != Hand.MAIN_HAND) return ActionResult.PASS;
			if (!(player instanceof ServerPlayerEntity sp) || !(entity instanceof LivingEntity target)) return ActionResult.PASS;
			if (Races.of(sp) != Race.VAMPIRE || !sp.isSneaking() || !sp.getMainHandStack().isEmpty()) return ActionResult.PASS;
			if (Races.of(target) == Race.VAMPIRE) return ActionResult.PASS;
			if (target.damage(sp.getDamageSources().magic(), 3.0f)) {
				PlayerData d = ModData.get(sp);
				ModData.set(sp, d.withBlood(d.blood() + 12f));
				ServerWorld sw = sp.getServerWorld();
				sw.playSound(null, sp.getBlockPos(), ModSounds.VAMPIRE_BITE, net.minecraft.sound.SoundCategory.PLAYERS, 1f, 1f);
				sw.spawnParticles(new DustParticleEffect(new Vector3f(0.7f, 0.03f, 0.1f), 1.2f), target.getX(), target.getBodyY(0.6), target.getZ(), 14, 0.25, 0.3, 0.25, 0.0);
			}
			return ActionResult.SUCCESS;
		});
	}

	private static void tickVampire(ServerPlayerEntity p) {
		PlayerData d = ModData.get(p);
		float blood = d.blood() - (p.isSprinting() ? 0.30f : 0.15f);
		ServerWorld w = p.getServerWorld();

		boolean sun = w.isDay() && !w.isRaining() && w.getDimension().hasSkyLight() && w.isSkyVisible(p.getBlockPos())
			&& p.getEquippedStack(EquipmentSlot.HEAD).isEmpty() && !p.isTouchingWater();
		if (sun) {
			p.setOnFireFor(5);
			blood -= 0.4f;
		}
		blood = Math.max(0f, blood);
		ModData.set(p, d.withBlood(blood));

		if (blood <= 0f) {
			p.damage(p.getDamageSources().starve(), 1.0f);
			p.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 60, 0, true, false, false));
			p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0, true, false, false));
			return;
		}
		p.getHungerManager().setFoodLevel(10); // vampiros não se alimentam de comida comum
		if (blood > 20f) {
			p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 0, true, false, false));
			p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 60, 0, true, false, false));
			p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 60, blood > 70f ? 1 : 0, true, false, false));
		}
		if (blood > 50f && p.getHealth() < p.getMaxHealth()) {
			p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 40, 0, true, false, false));
		}
		if (!w.isDay() || !w.isSkyVisible(p.getBlockPos())) {
			p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 260, 0, true, false, false));
		}
	}

	private static void tickWerewolf(ServerPlayerEntity p) {
		ServerWorld w = p.getServerWorld();
		if (!w.getDimension().hasSkyLight() || w.isDay()) return;
		boolean full = w.getMoonPhase() == 0;
		int amp = full ? 1 : 0;
		p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 60, amp, true, false, false));
		p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, amp, true, false, false));
		p.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 60, 1, true, false, false));
		p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 60, 0, true, false, false));
		p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 260, 0, true, false, false));
	}

	private static void tickHunter(ServerPlayerEntity p) {
		Box box = p.getBoundingBox().expand(16);
		for (LivingEntity e : p.getServerWorld().getEntitiesByClass(LivingEntity.class, box, x -> x != p && Races.isSupernatural(x))) {
			e.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 40, 0, true, false, false));
		}
	}
}
