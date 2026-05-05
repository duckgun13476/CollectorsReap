package net.brdle.collectorsreap.compat;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import vectorwing.farmersdelight.common.tag.CommonTags;

public final class CRForgeTags {
	public static final TagKey<Block> MINEABLE_WITH_KNIFE = block("mineable/knife");

	public static final TagKey<Item> BERRIES = item("foods/berry");
	public static final TagKey<Item> BREAD = item("foods/bread");
	public static final TagKey<Item> COOKED_FISHES = item("foods/cooked_fish");
	public static final TagKey<Item> COOKED_FISHES_COD = item("foods/cooked_cod");
	public static final TagKey<Item> COOKED_FISHES_SALMON = item("foods/cooked_salmon");
	public static final TagKey<Item> DOUGH = item("foods/dough");
	public static final TagKey<Item> EGGS = item("eggs");
	public static final TagKey<Item> GRAIN_RICE = item("foods/grain/rice");
	public static final TagKey<Item> GRAIN_WHEAT = item("foods/grain/wheat");
	public static final TagKey<Item> MILK = item("foods/milk");
	public static final TagKey<Item> MILK_BOTTLE = item("foods/milk_bottle");
	public static final TagKey<Item> PASTA_RAW_PASTA = item("foods/pasta/raw_pasta");
	public static final TagKey<Item> RAW_CHICKEN = item("foods/raw_chicken");
	public static final TagKey<Item> RAW_FISHES = item("foods/raw_fish");
	public static final TagKey<Item> RAW_FISHES_COD = item("foods/raw_cod");
	public static final TagKey<Item> RAW_FISHES_SALMON = item("foods/raw_salmon");
	public static final TagKey<Item> RAW_MUTTON = item("foods/raw_mutton");
	public static final TagKey<Item> RAW_PORK = item("foods/raw_pork");
	public static final TagKey<Item> SALAD_INGREDIENTS_CABBAGE = item("foods/vegetable/cabbage");
	public static final TagKey<Item> TOOLS_KNIVES = CommonTags.Items.TOOLS_KNIFE;
	public static final TagKey<Item> VEGETABLES_BEETROOT = item("foods/vegetable/beetroot");
	public static final TagKey<Item> VEGETABLES_CARROT = item("foods/vegetable/carrot");
	public static final TagKey<Item> VEGETABLES_ONION = CommonTags.Items.FOODS_ONION;
	public static final TagKey<Item> VEGETABLES_POTATO = item("foods/vegetable/potato");
	public static final TagKey<Item> VEGETABLES_TOMATO = CommonTags.Items.FOODS_TOMATO;

	private CRForgeTags() {
	}

	private static TagKey<Item> item(String name) {
		return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", name));
	}

	private static TagKey<Block> block(String name) {
		return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", name));
	}
}
