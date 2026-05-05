package net.brdle.collectorsreap.compat.letfishlove;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import java.util.function.Supplier;

public class CRRoeItem extends BlockItem {
	public CRRoeItem(Supplier<Block> roeBlock) {
		super(roeBlock.get(), new Item.Properties());
	}
}
