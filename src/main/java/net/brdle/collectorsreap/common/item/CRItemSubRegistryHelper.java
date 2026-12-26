package net.brdle.collectorsreap.common.item;

import com.mojang.datafixers.util.Pair;
import com.teamabnormals.blueprint.common.item.BlueprintBoatItem;
import com.teamabnormals.blueprint.core.registry.BlueprintBoatTypes;
import com.teamabnormals.blueprint.core.util.registry.ItemSubRegistryHelper;
import com.teamabnormals.blueprint.core.util.registry.RegistryHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;

public class CRItemSubRegistryHelper extends ItemSubRegistryHelper {
	public CRItemSubRegistryHelper(RegistryHelper parent) {
		super(parent);
	}

	public Pair<DeferredHolder<Item, ? extends Item>, DeferredHolder<Item, ? extends Item>> createBoatAndChestBoatItem(String wood, Block block) {
		ResourceLocation type = ResourceLocation.fromNamespaceAndPath(this.parent.getModId(), wood);
		DeferredHolder<Item, ? extends Item> boat = this.deferredRegister.register(wood + "_boat", () -> new BlueprintBoatItem(false, type, createSimpleItemProperty(1)));
		DeferredHolder<Item, ? extends Item> chestBoat = this.deferredRegister.register(wood + "_chest_boat", () -> new BlueprintBoatItem(true, type, createSimpleItemProperty(1)));
		BlueprintBoatTypes.registerType(type, () -> boat.get(), () -> chestBoat.get(), () -> block, false);
		return Pair.of(boat, chestBoat);
	}
}
