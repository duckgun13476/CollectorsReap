package net.brdle.collectorsreap.common.item.drink;

import net.brdle.collectorsreap.Util;
import net.brdle.collectorsreap.compat.Modid;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import org.jetbrains.annotations.NotNull;

public class LimboBrewItem extends CompatDrinkable {
	private final int buffExtension;

	public LimboBrewItem(Properties properties, boolean hasPotionEffectTooltip, boolean hasCustomTooltip, int buffExtension, Modid... modid) {
		super(properties, hasPotionEffectTooltip, hasCustomTooltip, modid);
		this.buffExtension = buffExtension;
	}

	// Time in ticks that beneficial effects are extended
	public final int getBuffExtension() {
		return buffExtension;
	}

	@Override
	public void affectConsumer(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity consumer) {
		super.affectConsumer(stack, level, consumer);
		for (final Holder<MobEffect> effect : Util.getBeneficialEffects(consumer)) {
			final MobEffectInstance current = consumer.getEffect(effect);
			if (current == null || current.isInfiniteDuration() || current.getDuration() <= 0) {
				continue;
			}
			int duration = (int) Math.min(Integer.MAX_VALUE, (long) current.getDuration() + getBuffExtension());
			if (duration <= current.getDuration()) {
				continue;
			}
			// Keep the existing removal veto, but never detach the active instance.
			if (NeoForge.EVENT_BUS.post(new MobEffectEvent.Remove(consumer, effect, null)).isCanceled()
					|| consumer.getEffect(effect) != current) {
				continue;
			}
			// A longer effect of equal strength updates in place, including client sync.
			consumer.addEffect(new MobEffectInstance(effect, duration, current.getAmplifier(),
				current.isAmbient(), current.isVisible(), current.showIcon()));
		}
	}
}
