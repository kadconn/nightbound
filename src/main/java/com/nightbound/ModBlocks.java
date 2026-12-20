package com.nightbound;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModBlocks {
	public static final Block SILVER_ORE = register("silver_ore", new Block(AbstractBlock.Settings.copy(Blocks.IRON_ORE)));

	private ModBlocks() {}

	private static Block register(String name, Block block) {
		Registry.register(Registries.BLOCK, Nightbound.id(name), block);
		Registry.register(Registries.ITEM, Nightbound.id(name), new BlockItem(block, new Item.Settings()));
		return block;
	}

	public static void init() {}
}
