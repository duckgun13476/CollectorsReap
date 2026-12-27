package net.brdle.collectorsreap.proxy;

import net.brdle.collectorsreap.Util;
import net.brdle.collectorsreap.common.CRParticleTypes;
import net.brdle.collectorsreap.common.block.CRBlocks;
import net.brdle.collectorsreap.common.event.CRCreativeTab;
import net.brdle.collectorsreap.common.event.CRSoundEvents;
import net.brdle.collectorsreap.common.event.ForgeEvents;
import net.brdle.collectorsreap.common.event.ModEvents;
import net.brdle.collectorsreap.common.effect.CREffects;
import net.brdle.collectorsreap.common.entity.CREntities;
import net.brdle.collectorsreap.common.fluid.CRFluids;
import net.brdle.collectorsreap.common.item.CRItems;
import net.brdle.collectorsreap.common.loot.CRLootItemConditions;
import net.brdle.collectorsreap.common.loot.CRLootModifiers;
import net.brdle.collectorsreap.compat.Modid;
import net.brdle.collectorsreap.compat.letfishlove.LetFishLoveCompat;
import net.brdle.collectorsreap.data.pack.CRFoliagePlacerTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public class CommonProxy {
	private static @NotNull List<DeferredHolder<?, ?>> hiddenItems = Collections.emptyList();

	public void start(IEventBus modBus) {
		final var forgeBus = NeoForge.EVENT_BUS;
		forgeBus.register(new ForgeEvents());
		modBus.register(new ModEvents());
		CRFluids.create(modBus);
		CREntities.create(modBus);
		if (Modid.LFL.loaded()) {
			modBus.addListener(LetFishLoveCompat::registerCapabilities);
		}
		CRParticleTypes.create(modBus);
		CREffects.create(modBus);
		CRCreativeTab.create(modBus);
		CRLootItemConditions.create(modBus);
		CRLootModifiers.create(modBus);
		CRSoundEvents.create(modBus);
		CRFoliagePlacerTypes.create(modBus);

		hiddenItems = new ArrayList<>();
		if (!Modid.BC.loaded()) {
			hiddenItems.addAll(List.of(
				CRItems.DEIFIC_BLOOD,
				CRItems.HERMITS_SOUR,
				CRItems.ROSE_MOON,
				CRItems.REANIMATORS_GARDEN,
				CRItems.HEAVENS_CREAM
			));
		}
		if (!Modid.WW.loaded()) {
			hiddenItems.addAll(List.of(
				CRBlocks.LUCUMA_BEEHIVE,
				CRBlocks.LUCUMA_LADDER,
				CRBlocks.LUCUMA_BOOKSHELF,
				CRBlocks.CHISELED_LUCUMA_BOOKSHELF,
				CRBlocks.LUCUMA_BOARDS,
				CRBlocks.LUCUMA_CHEST,
				CRBlocks.TRAPPED_LUCUMA_CHEST
			));
		}
	}

	public static boolean isItemVisible(Item item) {
		for (var hidden : hiddenItems) {
			if (hidden.get() instanceof ItemLike entry && entry.asItem() == item) {
				return false;
			}
		}
		return Util.enabled(item);
	}

	public static @NotNull List<DeferredHolder<?, ?>> getHiddenItems() {
		return hiddenItems;
	}
}
