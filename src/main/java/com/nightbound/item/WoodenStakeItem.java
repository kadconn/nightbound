package com.nightbound.item;

import com.nightbound.Race;
import com.nightbound.Races;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class WoodenStakeItem extends Item {
	public WoodenStakeItem(Settings settings) {
		super(settings);
	}

	@Override
	public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		if (Races.of(target) == Race.VAMPIRE && target.getWorld() instanceof ServerWorld sw) {
			if (target.getHealth() <= target.getMaxHealth() * 0.35f) {
				target.timeUntilRegen = 0;
				target.damage(attacker.getDamageSources().indirectMagic(attacker, attacker), 1000f);
				sw.spawnParticles(ParticleTypes.SOUL, target.getX(), target.getBodyY(0.5), target.getZ(), 20, 0.3, 0.5, 0.3, 0.05);
			}
			stack.damage(1, attacker, EquipmentSlot.MAINHAND);
			return true;
		}
		return false;
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.nightbound.wooden_stake").formatted(Formatting.GRAY));
	}
}
