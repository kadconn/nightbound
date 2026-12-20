package com.nightbound.item;

import com.nightbound.ModData;
import com.nightbound.PlayerData;
import com.nightbound.Race;
import com.nightbound.Races;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

public class BloodVialItem extends Item {
	public BloodVialItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient && user instanceof ServerPlayerEntity sp) {
			if (Races.of(sp) == Race.VAMPIRE) {
				PlayerData d = ModData.get(sp);
				ModData.set(sp, d.withBlood(d.blood() + 35f));
				world.playSound(null, sp.getBlockPos(), SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 1f, 0.7f);
			} else {
				sp.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 200, 0));
				sp.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 200, 1));
				world.playSound(null, sp.getBlockPos(), SoundEvents.ENTITY_GENERIC_DRINK, SoundCategory.PLAYERS, 1f, 1.2f);
			}
			if (!sp.isCreative()) {
				stack.decrement(1);
				sp.getInventory().offerOrDrop(new ItemStack(Items.GLASS_BOTTLE));
			}
		}
		return TypedActionResult.success(stack, world.isClient);
	}

	@Override
	public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.nightbound.blood_vial").formatted(Formatting.DARK_RED));
	}
}
