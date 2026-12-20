package com.nightbound.entity;

import com.nightbound.ModData;
import com.nightbound.ModSounds;
import com.nightbound.Race;
import com.nightbound.Races;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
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
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Vampiro: rápido, cura-se ao morder, "pisca" para as costas do alvo e queima ao sol.
 * Mordidas têm chance de transformar humanos.
 */
public class VampireEntity extends HostileEntity {
	private int blinkCooldown = 100;

	public VampireEntity(EntityType<? extends VampireEntity> type, World world) {
		super(type, world);
		this.experiencePoints = 12;
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return HostileEntity.createHostileAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 32.0)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 5.0)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0)
			.add(EntityAttributes.GENERIC_ARMOR, 4.0);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(0, new SwimGoal(this));
		this.goalSelector.add(2, new MeleeAttackGoal(this, 1.1, false));
		this.goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
		this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
		this.goalSelector.add(6, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
		this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false, e -> Races.of(e) != Race.VAMPIRE));
	}

	@Override
	public void tickMovement() {
		if (!this.getWorld().isClient && this.age % 20 == 0 && this.getWorld().isDay() && !this.getWorld().isRaining()
			&& this.getWorld().getDimension().hasSkyLight() && this.getWorld().isSkyVisible(this.getBlockPos())
			&& this.getEquippedStack(EquipmentSlot.HEAD).isEmpty() && !this.isTouchingWater()) {
			this.setOnFireFor(6);
		}
		super.tickMovement();
	}

	@Override
	protected void mobTick() {
		super.mobTick();
		LivingEntity target = this.getTarget();
		if (blinkCooldown > 0) {
			blinkCooldown--;
		} else if (target != null) {
			double dist = this.squaredDistanceTo(target);
			if (dist > 36 && dist < 256 && this.canSee(target)) {
				Vec3d back = target.getRotationVec(1.0f).multiply(1, 0, 1).normalize().multiply(-1.6);
				double x = target.getX() + back.x, y = target.getY(), z = target.getZ() + back.z;
				if (this.getWorld() instanceof ServerWorld sw) {
					sw.spawnParticles(ParticleTypes.LARGE_SMOKE, getX(), getBodyY(0.5), getZ(), 12, 0.3, 0.6, 0.3, 0.02);
				}
				if (this.teleport(x, y, z, true)) {
					this.playSound(ModSounds.VAMPIRE_BLINK, 1.0f, 1.0f);
					this.getNavigation().stop();
					blinkCooldown = 160;
				} else {
					blinkCooldown = 40;
				}
			}
		}
	}

	@Override
	public boolean tryAttack(Entity target) {
		boolean hit = super.tryAttack(target);
		if (hit && target instanceof LivingEntity living) {
			this.heal(2.0f);
			this.getWorld().playSound(null, getBlockPos(), ModSounds.VAMPIRE_BITE, getSoundCategory(), 1.0f, 1.0f);
			if (living instanceof ServerPlayerEntity sp && this.random.nextFloat() < 0.08f) {
				ModData.infect(sp, Race.VAMPIRE);
			}
		}
		return hit;
	}

	@Override protected SoundEvent getAmbientSound() { return ModSounds.VAMPIRE_AMBIENT; }
	@Override protected SoundEvent getHurtSound(DamageSource source) { return ModSounds.VAMPIRE_HURT; }
	@Override protected SoundEvent getDeathSound() { return ModSounds.VAMPIRE_DEATH; }
}
