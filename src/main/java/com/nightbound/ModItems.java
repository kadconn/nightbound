package com.nightbound;

import com.nightbound.item.BloodVialItem;
import com.nightbound.item.SilverSwordItem;
import com.nightbound.item.WoodenStakeItem;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public final class ModItems {
	public static final Item RAW_SILVER = register("raw_silver", new Item(new Item.Settings()));
	public static final Item SILVER_INGOT = register("silver_ingot", new Item(new Item.Settings()));
	public static final Item SILVER_SWORD = register("silver_sword", new SilverSwordItem(new Item.Settings()));
	public static final Item WOODEN_STAKE = register("wooden_stake", new WoodenStakeItem(new Item.Settings().maxDamage(16)));
	public static final Item BLOOD_VIAL = register("blood_vial", new BloodVialItem(new Item.Settings().maxCount(16)));
	public static final Item VAMPIRE_FANG = register("vampire_fang", new Item(new Item.Settings()));
	public static final Item WEREWOLF_FUR = register("werewolf_fur", new Item(new Item.Settings()));
	public static final Item VAMPIRE_SPAWN_EGG = register("vampire_spawn_egg", new SpawnEggItem(ModEntities.VAMPIRE, 0x1b1220, 0xa3121f, new Item.Settings()));
	public static final Item WEREWOLF_SPAWN_EGG = register("werewolf_spawn_egg", new SpawnEggItem(ModEntities.WEREWOLF, 0x6a5d52, 0xf2c400, new Item.Settings()));

	public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, Nightbound.id("main"),
		FabricItemGroup.builder()
			.icon(() -> new ItemStack(SILVER_SWORD))
			.displayName(Text.translatable("itemGroup.nightbound"))
			.entries((ctx, entries) -> {
				entries.add(ModBlocks.SILVER_ORE);
				entries.add(RAW_SILVER);
				entries.add(SILVER_INGOT);
				entries.add(SILVER_SWORD);
				entries.add(WOODEN_STAKE);
				entries.add(BLOOD_VIAL);
				entries.add(VAMPIRE_FANG);
				entries.add(WEREWOLF_FUR);
				entries.add(VAMPIRE_SPAWN_EGG);
				entries.add(WEREWOLF_SPAWN_EGG);
			})
			.build());

	private ModItems() {}

	private static Item register(String name, Item item) {
		return Registry.register(Registries.ITEM, Nightbound.id(name), item);
	}

	public static void init() {}
}
