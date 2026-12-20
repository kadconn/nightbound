package com.nightbound.client;

import com.nightbound.Nightbound;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

/** Renderer humanoide genérico (modelo biped + textura própria + armadura). Modelos 3D customizados ficam para a fase 2. */
public class SupernaturalRenderer<T extends MobEntity> extends BipedEntityRenderer<T, BipedEntityModel<T>> {
	private final Identifier texture;

	public SupernaturalRenderer(EntityRendererFactory.Context ctx, String name) {
		super(ctx, new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER)), 0.5f);
		this.texture = Nightbound.id("textures/entity/" + name + ".png");
		this.addFeature(new ArmorFeatureRenderer<>(this,
			new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER_INNER_ARMOR)),
			new BipedEntityModel<>(ctx.getPart(EntityModelLayers.PLAYER_OUTER_ARMOR)),
			ctx.getModelManager()));
	}

	@Override
	public Identifier getTexture(T entity) {
		return texture;
	}
}
