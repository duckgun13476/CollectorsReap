package net.brdle.collectorsreap.compat.abnormals;

import net.brdle.collectorsreap.compat.Modid;
import net.brdle.collectorsreap.common.item.CompatItem;
import net.minecraft.world.item.Item;
import java.util.function.Supplier;

public class CRBoatTypes {
	public static final Supplier<Item> LUCUMA_FURNACE_BOAT = () -> new CompatItem(new Item.Properties(), Modid.BL);
	public static final Supplier<Item> LARGE_LUCUMA_BOAT = () -> new CompatItem(new Item.Properties(), Modid.BL);
}
