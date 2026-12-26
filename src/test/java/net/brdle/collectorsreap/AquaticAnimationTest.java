package net.brdle.collectorsreap;

import net.brdle.collectorsreap.client.animation.PlatinumBassAnimation;
import net.brdle.collectorsreap.client.animation.TigerPrawnAnimation;
import net.brdle.collectorsreap.client.model.PlatinumBassModel;
import net.brdle.collectorsreap.client.model.TigerPrawnModel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AquaticAnimationTest {
	@Test
	void platinumBass() {
		var model = new PlatinumBassModel(PlatinumBassModel.createBodyLayer().bakeRoot());
		apply(model, PlatinumBassAnimation.MODEL_SWIM, 0);
		assertEquals(Math.toRadians(15), model.root().yRot, 1e-5);
		apply(model, PlatinumBassAnimation.MODEL_SWIM, 480);
		assertEquals(Math.toRadians(-15), model.root().yRot, 1e-5);
		apply(model, PlatinumBassAnimation.MODEL_DROWN, 40);
		assertEquals(-Math.PI / 2, model.root().zRot, 1e-5);
		assertEquals(7F, model.root().x);
		assertEquals(24F, model.root().y);
		assertEquals(-6F, model.root().z);
		assertEquals(1.2F, model.root().xScale, 1e-5);
	}

	@Test
	void tigerPrawn() {
		var model = new TigerPrawnModel(TigerPrawnModel.createBodyLayer().bakeRoot());
		apply(model, TigerPrawnAnimation.MODEL_SWIM, 0);
		assertEquals(Math.toRadians(5), model.root().xRot, 1e-5);
		apply(model, TigerPrawnAnimation.MODEL_DROWN, 0);
		assertEquals(-Math.PI / 2, model.root().zRot, 1e-5);
		assertEquals(22F, model.root().y);
	}

	private static void apply(HierarchicalModel<?> model, AnimationDefinition animation, long millis) {
		for (String target : animation.boneAnimations().keySet()) {
			assertTrue(model.getAnyDescendantWithName(target).isPresent(), target);
		}
		model.root().getAllParts().forEach(ModelPart::resetPose);
		KeyframeAnimations.animate(model, animation, millis, 1F, new Vector3f());
	}
}
