package net.brdle.collectorsreap.compat.letfishlove;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.util.function.Supplier;

public class CRRoeBlock extends Block {
	public CRRoeBlock(Supplier<EntityType<?>> fish) {
		super(BlockBehaviour.Properties.of());
	}
}
