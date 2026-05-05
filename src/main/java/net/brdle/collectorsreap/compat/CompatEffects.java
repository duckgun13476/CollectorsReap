package net.brdle.collectorsreap.compat;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import vectorwing.farmersdelight.common.registry.ModEffects;

public class CompatEffects {
	public static Holder<MobEffect> getCaffeinated() {
		return Modid.FR.effectHolder("caffeinated", MobEffects.CONFUSION);
	}

	public static Holder<MobEffect> getSpitting() {
		return Modid.AT.effectHolder("spitting", MobEffects.CONFUSION);
	}

	public static Holder<MobEffect> getPersistence() {
		return Modid.AT.effectHolder("persistence", MobEffects.CONFUSION);
	}

	public static Holder<MobEffect> getRelief() {
		return Modid.AT.effectHolder("relief", MobEffects.CONFUSION);
	}

	public static Holder<MobEffect> getStuffed() {
		return Modid.SEAS.effectHolder("stuffed", MobEffects.CONFUSION);
	}

	public static Holder<MobEffect> getThornResistance() {
		return Modid.SEAS.effectHolder("thorn_resistance", MobEffects.FIRE_RESISTANCE);
	}

	public static Holder<MobEffect> getRooted() {
		return Modid.SEAS.effectHolder("rooted", MobEffects.DAMAGE_RESISTANCE);
	}

	public static Holder<MobEffect> getVitality() {
		return Modid.RF.effectHolder("vitality", MobEffects.DIG_SPEED);
	}

	public static Holder<MobEffect> getTenacity() {
		return Modid.RF.effectHolder("tenacity", MobEffects.DAMAGE_RESISTANCE);
	}

	public static Holder<MobEffect> getMaturity() {
		return Modid.RF.effectHolder("maturity", getCaffeinated());
	}

	public static Holder<MobEffect> getTipsy() {
		return Modid.BC.effectHolder("tipsy", getCaffeinated());
	}

	public static Holder<MobEffect> getIntoxication() {
		return Modid.BC.effectHolder("intoxication", getCaffeinated());
	}

	public static Holder<MobEffect> getRaging() {
		return Modid.BC.effectHolder("raging", getCaffeinated());
	}

	public static Holder<MobEffect> getSweetHeart() {
		return Modid.BC.effectHolder("sweet_heart", getCaffeinated());
	}

	public static Holder<MobEffect> getTracer() {
		return Modid.COS.effectHolder("tracer", MobEffects.GLOWING);
	}

	public static Holder<MobEffect> getExuberant() {
		return Modid.COS.effectHolder("exuberant", ModEffects.COMFORT);
	}

	public static Holder<MobEffect> getCarotene() {
		return Modid.COS.effectHolder("carotene", MobEffects.NIGHT_VISION);
	}

	public static Holder<MobEffect> getSpite() {
		return Modid.SOB.effectHolder("spite", MobEffects.FIRE_RESISTANCE);
	}

	public static Holder<MobEffect> getToughness() {
		return Modid.SOB.effectHolder("toughness", MobEffects.DAMAGE_RESISTANCE);
	}

	public static Holder<MobEffect> getReach() {
		return Modid.SOB.effectHolder("reach", MobEffects.DAMAGE_BOOST);
	}

	public static Holder<MobEffect> getPeace() {
		return Modid.NIRV.effectHolder("peace", MobEffects.GLOWING);
	}

	public static Holder<MobEffect> getFrostResistance() {
		return Modid.WS.effectHolder("frost_resistance", MobEffects.FIRE_RESISTANCE);
	}
}
