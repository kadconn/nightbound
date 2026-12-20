package com.nightbound.item;

import com.nightbound.ModItems;
import net.minecraft.block.Block;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;

public enum SilverMaterial implements ToolMaterial {
	INSTANCE;

	@Override public int getDurability() { return 420; }
	@Override public float getMiningSpeedMultiplier() { return 6.0f; }
	@Override public float getAttackDamage() { return 2.0f; }
	@Override public TagKey<Block> getInverseTag() { return BlockTags.INCORRECT_FOR_IRON_TOOL; }
	@Override public int getEnchantability() { return 18; }
	@Override public Ingredient getRepairIngredient() { return Ingredient.ofItems(ModItems.SILVER_INGOT); }
}
