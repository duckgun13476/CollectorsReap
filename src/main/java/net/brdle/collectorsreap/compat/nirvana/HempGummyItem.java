package net.brdle.collectorsreap.compat.nirvana;

import net.brdle.collectorsreap.common.item.food.GummyItem;
import net.brdle.collectorsreap.compat.Modid;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class HempGummyItem extends GummyItem {
	public HempGummyItem(Properties prop, Modid... modid) {
		super(prop, modid);
	}

	@Override
	public void affectConsumer(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity consumer) {
		super.affectConsumer(stack, level, consumer);
	}

	@Override
	public void addEffects(@NotNull ItemStack stack, @NotNull LivingEntity consumer) {
		super.addEffects(stack, consumer);
	}
}
