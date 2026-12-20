package com.nightbound.entity;

import com.nightbound.ModData;
import com.nightbound.ModSounds;
import com.nightbound.Race;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Lobisomem: salta sobre o alvo, entra em fúria abaixo de 50% de vida (uiva e ganha buffs)
 * e volta a ser "humano" (some) ao amanhecer. Ataques têm chance de transmitir a maldição.
 */
public class WerewolfEntity extends HostileEntity {
	private boolean enraged = false;
	private int leapCooldown = 60;

	public WerewolfEntity(EntityType<? extends WerewolfEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 15;
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 7.0)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.4);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(2, new MeleeAttackGoal(this, 1.2, false));
		this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
		this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
		this.goalSelector.add(6, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		if (!enraged && this.getHealth() < this.getMaxHealth() * 0.5f) {
			enraged = true;
			this.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 60, 1));
			this.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 20 * 60, 0));
			this.playSound(ModSounds.WEREWOLF_HOWL, 3.0f, 1.0f);
		}
		if (leapCooldown > 0) {
			leapCooldown--;
		} else {
			LivingEntity t = this.getTarget();
			if (t != null && this.isOnGround()) {
				double d = this.squaredDistanceTo(t);
				if (d > 16 && d < 100 && this.canSee(t)) {
					Vec3d dir = t.getPos().subtract(this.getPos()).normalize();
					this.setVelocity(dir.x * 0.9, 0.45, dir.z * 0.9);
					leapCooldown = enraged ? 50 : 100;
				}
			}
		}
		if (this.getWorld().isDay() && this.getTarget() == null && !this.isPersistent() && this.random.nextInt(400) == 0) {
			if (this.getWorld() instanceof ServerWorld sw) {
				sw.spawnParticles(ParticleTypes.POOF, getX(), getBodyY(0.5), getZ(), 20, 0.4, 0.8, 0.4, 0.02);
			}
			this.discard();
		}
	}

	@Override
	public boolean tryAttack(Entity target) {
		boolean hit = super.tryAttack(target);
		if (hit && target instanceof ServerPlayerEntity sp && this.random.nextFloat() < 0.10f) {
			ModData.infect(sp, Race.WEREWOLF);
		}
		return hit;
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putBoolean("Enraged", enraged);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		enraged = nbt.getBoolean("Enraged");
	}

	@Override protected SoundEvent getAmbientSound() { return ModSounds.WEREWOLF_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.WEREWOLF_HURT; }
	@Override protected SoundEvent getDeathSound() { return ModSounds.WEREWOLF_DEATH; }
}
