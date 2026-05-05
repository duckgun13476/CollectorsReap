package net.brdle.collectorsreap.common.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.brdle.collectorsreap.Util;
import net.brdle.collectorsreap.common.config.CRConfig;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.conditions.ICondition;

public class EnabledCondition implements ICondition {
	private static final ResourceLocation NAME = Util.cr("enabled");
	public static final MapCodec<EnabledCondition> CODEC = Codec.STRING.fieldOf("value").xmap(EnabledCondition::new, condition -> condition.value);
	private final String value;

	public EnabledCondition(String value) {
		this.value = value;
	}

	public ResourceLocation getID() {
		return NAME;
	}

	@Override
	public boolean test(IContext context) {
		return CRConfig.verify(this.value);
	}

	@Override
	public MapCodec<? extends ICondition> codec() {
		return CODEC;
	}

	@Override
	public String toString() {
		return "enabled(\"" + this.value + "\")";
	}

}
