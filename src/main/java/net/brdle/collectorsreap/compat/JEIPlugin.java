package net.brdle.collectorsreap.compat;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import net.brdle.collectorsreap.CollectorsReap;
import net.brdle.collectorsreap.Util;
import net.brdle.collectorsreap.common.block.CRBlocks;
import net.brdle.collectorsreap.common.config.CRConfig;
import net.brdle.collectorsreap.common.fluid.CRFluids;
import net.brdle.collectorsreap.common.item.CRItems;
import net.brdle.collectorsreap.common.item.StrawBrushItem;
import net.brdle.collectorsreap.proxy.CommonProxy;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.ParametersAreNonnullByDefault;
import org.jetbrains.annotations.NotNull;

@JeiPlugin
@ParametersAreNonnullByDefault
@SuppressWarnings("unused")
public class JEIPlugin implements IModPlugin {
	private static final ResourceLocation ID = Util.cr("jei_plugin");

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		// Remove all disabled Items from JEI
		final IIngredientManager manager = registration.getIngredientManager();
		final List<FluidStack> hiddenFluids = new ArrayList<>();

		final List<ItemStack> hiddenItems = new ArrayList<>();
		for (var holder : CommonProxy.getHiddenItems()) {
			hiddenItems.add(new ItemStack((net.minecraft.world.level.ItemLike) holder.get()));
		}
		for (var food : List.of(CRItems.COFFEE_CANNOLI, CRItems.COFFEE_GUMMY,
				CRItems.GREEN_TEA_GUMMY, CRItems.YELLOW_TEA_GUMMY, CRItems.BLACK_TEA_GUMMY,
				CRItems.PORTOBELLO_RICE_SOUP_CUP, CRItems.DRAGON_STEW_CUP, CRItems.LUCUMA_GAZPACHO_CUP,
				CRItems.CLAM_MEATBALL_STEW_CUP, CRItems.PRAWN_STEW_CUP, CRItems.PLATINUM_BASS_STEW_CUP)) {
			if (!Util.enabled(food.get())) {
				hiddenItems.add(new ItemStack(food.get()));
			}
		}

		filterDrink(CRItems.LIMEADE.get(), CRFluids.LIME_JUICE.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.STRONG_LIMEADE.get(), CRFluids.STRONG_LIME_JUICE.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.BERRY_LIMEADE.get(), CRFluids.BERRY_LIMEADE.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.PINK_LIMEADE.get(), CRFluids.PINK_LIMEADE.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.MINT_LIMEADE.get(), CRFluids.MINT_LIMEADE.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.LIME_GREEN_TEA.get(), CRFluids.LIME_GREEN_TEA.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.POMEGRANATE_BLACK_TEA.get(), CRFluids.POMEGRANATE_BLACK_TEA.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.VERNAL_PURGE.get(), CRFluids.VERNAL_PURGE.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.STRONG_VERNAL_PURGE.get(), CRFluids.STRONG_VERNAL_PURGE.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.LIMBO_BREW.get(), CRFluids.LIMBO_BREW.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.LONG_LIMBO_BREW.get(), CRFluids.LONG_LIMBO_BREW.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.STRONG_LIMBO_BREW.get(), CRFluids.STRONG_LIMBO_BREW.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.SWEET_RECOVERY.get(), CRFluids.SWEET_RECOVERY.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.LONG_SWEET_RECOVERY.get(), CRFluids.LONG_SWEET_RECOVERY.get(), hiddenItems, hiddenFluids);
		filterDrink(CRItems.STRONG_SWEET_RECOVERY.get(), CRFluids.STRONG_SWEET_RECOVERY.get(), hiddenItems, hiddenFluids);
		if (!Modid.BC.loaded()) {
			hiddenFluids.addAll(List.of(
				new FluidStack(CRFluids.CREAM_CHEESE.get(), 1000),
				new FluidStack(CRFluids.DEIFIC_BLOOD.get(), 1000),
				new FluidStack(CRFluids.HERMITS_SOUR.get(), 1000),
				new FluidStack(CRFluids.ROSE_MOON.get(), 1000),
				new FluidStack(CRFluids.REANIMATORS_GARDEN.get(), 1000),
				new FluidStack(CRFluids.HEAVENS_CREAM.get(), 1000)
			));
		}

		if (!hiddenItems.isEmpty()) {
			manager.removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, hiddenItems);
		}
		if (!hiddenFluids.isEmpty()) {
			manager.removeIngredientsAtRuntime(NeoForgeTypes.FLUID_STACK, hiddenFluids);
		}

		// Portobello
		registration.addItemStackInfo(Util.getStack(CRBlocks.PORTOBELLO), Component.translatable("desc." + CollectorsReap.MODID + "." + Util.name(CRBlocks.PORTOBELLO)));

		// Lime
		String limeTranslationKey = "desc." + CollectorsReap.MODID + "." + Util.name(CRItems.LIME);
		List<ItemStack> limeStack = List.of(Util.getStack(CRItems.LIME), Util.getStack(CRItems.LIME_SLICE));
		if (CRConfig.verify(CRItems.LIME) && CRConfig.LIME_POLLINATION.get()) {
			registration.addItemStackInfo(limeStack, Component.translatable(limeTranslationKey),
				Component.translatable(limeTranslationKey + ".pollination")
			);
		} else {
			registration.addItemStackInfo(limeStack, Component.translatable(limeTranslationKey));
		}

		// Pomegranate
		String pomTranslationKey = "desc." + CollectorsReap.MODID + "." + Util.name(CRItems.POMEGRANATE);
		List<ItemStack> pomStack = List.of(Util.getStack(CRItems.POMEGRANATE), Util.getStack(CRItems.POMEGRANATE_SLICE));
		if (CRConfig.verify(CRItems.POMEGRANATE)) {
			if (CRConfig.POMEGRANATE_POLLINATION.get()) {
				registration.addItemStackInfo(pomStack,
					Component.translatable(pomTranslationKey),
					Component.translatable(pomTranslationKey + ".pollination")
				);
			} else {
				registration.addItemStackInfo(pomStack, Component.translatable(pomTranslationKey));
			}
		}

		// Pink Dragon Fruit
		String dragonFruitTranslationKey = "desc." + CollectorsReap.MODID + "." + Util.name(CRItems.PINK_DRAGON_FRUIT);
		List<ItemStack> dragonFruitStack = List.of(Util.getStack(CRBlocks.DRAGON_BUSH), Util.getStack(CRItems.PINK_DRAGON_FRUIT));
		if (CRConfig.verify(CRItems.PINK_DRAGON_FRUIT)) {
			registration.addItemStackInfo(dragonFruitStack, Component.translatable(dragonFruitTranslationKey));
		}

		// Lucuma
		String lucumaTranslationKey = "desc." + CollectorsReap.MODID + "." + Util.name(CRItems.LUCUMA);
		List<ItemStack> lucumaStack = List.of(Util.getStack(CRBlocks.LUCUMA_SAPLING), Util.getStack(CRItems.LUCUMA));
		if (CRConfig.verify(CRItems.LUCUMA)) {
			registration.addItemStackInfo(lucumaStack, Component.translatable(lucumaTranslationKey));
		}

		// Urchin Dart
		String dartTranslationKey = "desc." + CollectorsReap.MODID + "." + Util.name(CRItems.URCHIN_DART);
		if (CRConfig.verify(CRItems.URCHIN_DART)) {
			registration.addItemStackInfo(Util.getStack(CRItems.URCHIN_DART), Component.translatable(dartTranslationKey));
		}

		// Straw Brush
		String strawBrushTranslationKey = "desc." + CollectorsReap.MODID + "." + Util.name(CRItems.STRAW_BRUSH);
		if (CRConfig.verify(CRItems.STRAW_BRUSH)) {
			registration.addItemStackInfo(
				List.of(Util.getStack(CRItems.STRAW_BRUSH), StrawBrushItem.getPollinatedStack()),
				Component.translatable(strawBrushTranslationKey)
			);
		}

		if (Modid.MND.loaded()) {
			if (CRConfig.verify(CRItems.STYGIAN_POMEGRANATE)) {
				registration.addItemStackInfo(
					Util.getStack(CRItems.STYGIAN_POMEGRANATE),
					Component.translatable("desc." + CollectorsReap.MODID + "." + Util.name(CRItems.STYGIAN_POMEGRANATE))
				);
			}
			registration.addItemStackInfo(Util.getStack(CRItems.PORTOBELLO_COLONY), Component.translatable("mynethersdelight.jei.info.mushroom_colony"));
		}
	}

	private static void filterDrink(Item drink, Fluid fluid, List<ItemStack> hiddenItems, List<FluidStack> hiddenFluids) {
		boolean enabled = Util.enabled(drink);
		if (!enabled) {
			hiddenItems.add(new ItemStack(drink));
		}
		// A crafted bottle can exist without a keg. Mint also has a Neapolitan crafting recipe.
		if (!enabled || !Modid.BC.loaded() || (drink == CRItems.MINT_LIMEADE.get() && !Modid.TSUKI.loaded())) {
			hiddenFluids.add(new FluidStack(fluid, 1000));
		}
	}

	@Override
	public @NotNull ResourceLocation getPluginUid() {
		return ID;
	}
}
