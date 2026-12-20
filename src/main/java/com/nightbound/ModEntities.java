package com.nightbound;

import com.nightbound.entity.VampireEntity;
import com.nightbound.entity.WerewolfEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.SpawnLocationTypes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.world.Heightmap;

public final class ModEntities {
	public static final EntityType<VampireEntity> VAMPIRE = Registry.register(Registries.ENTITY_TYPE, Nightbound.id("vampire"),
		FabricEntityTypeBuilder.<VampireEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(VampireEntity::new)
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark)
			.dimensions(EntityDimensions.fixed(0.6f, 1.95f))
			.trackRangeBlocks(64)
			.build());

	public static final EntityType<WerewolfEntity> WEREWOLF = Registry.register(Registries.ENTITY_TYPE, Nightbound.id("werewolf"),
		FabricEntityTypeBuilder.<WerewolfEntity>createMob()
			.spawnGroup(SpawnGroup.MONSTER)
			.entityFactory(WerewolfEntity::new)
			.spawnRestriction(SpawnLocationTypes.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, HostileEntity::canSpawnInDark)
			.dimensions(EntityDimensions.fixed(0.7f, 2.1f))
			.trackRangeBlocks(64)
			.build());

	private ModEntities() {}

	public static void init() {
		FabricDefaultAttributeRegistry.register(VAMPIRE, VampireEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(WEREWOLF, WerewolfEntity.createAttributes());
	}
}
