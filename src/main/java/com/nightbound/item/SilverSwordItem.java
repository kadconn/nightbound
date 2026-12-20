package com.nightbound.item;

import com.nightbound.Races;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class SilverSwordItem extends SwordItem {
	public SilverSwordItem(Item.Settings settings) {
		super(SilverMaterial.INSTANCE, settings.attributeModifiers(SwordItem.createAttributeModifiers(SilverMaterial.INSTANCE, 3, -2.4f)));
	}

	@Override
	public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		boolean result = super.postHit(stack, target, attacker);
		if (Races.isSupernatural(target) && target.getWorld() instanceof ServerWorld sw) {
			target.timeUntilRegen = 0;
			float bonus = 4.0f;
			if (attacker instanceof net.minecraft.server.network.ServerPlayerEntity sp && com.nightbound.ModData.has(sp, com.nightbound.Skill.SILVER_MASTERY)) bonus += 2.0f;
			target.damage(attacker.getDamageSources().indirectMagic(attacker, attacker), bonus);
			target.setOnFireFor(4);
			target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 100, 0), attacker);
			sw.spawnParticles(ParticleTypes.ENCHANTED_HIT, target.getX(), target.getBodyY(0.6), target.getZ(), 14, 0.3, 0.4, 0.3, 0.2);
		}
		return result;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.nightbound.silver_sword").formatted(Formatting.GRAY));
	}
}
