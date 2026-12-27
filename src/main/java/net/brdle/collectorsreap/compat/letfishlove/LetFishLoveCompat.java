package net.brdle.collectorsreap.compat.letfishlove;

import com.chinaex123.letfishlove.capabilities.FishBreedingCapAttacher;
import net.brdle.collectorsreap.common.block.CRBlocks;
import net.brdle.collectorsreap.common.entity.CREntities;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class LetFishLoveCompat {
	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		FishBreedingCapAttacher.registerModFishCapabilities(event, new String[] {
			CREntities.PLATINUM_BASS.getId().toString(),
			CREntities.TIGER_PRAWN.getId().toString()
		});
	}

	public static Block platinumBassRoeBlock() {
		return new CRRoeBlock(CREntities.PLATINUM_BASS::get);
	}

	public static Item platinumBassRoeItem() {
		return new CRRoeItem(CRBlocks.PLATINUM_BASS_ROE::get);
	}

	public static Block tigerPrawnRoeBlock() {
		return new CRRoeBlock(CREntities.TIGER_PRAWN::get);
	}

	public static Item tigerPrawnRoeItem() {
		return new CRRoeItem(CRBlocks.TIGER_PRAWN_ROE::get);
	}
}
