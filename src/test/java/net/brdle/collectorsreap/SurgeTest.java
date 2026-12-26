package net.brdle.collectorsreap;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SurgeTest {
	@Test
	void roundsToNearestHalfDamagePoint() {
		for (float half : new float[]{0F, 0.5F, 1F, 1.5F, 2F, 2.5F, 3.5F}) {
			assertEquals(half, Util.roundToHalf(half));
			assertEquals(half, Util.roundToHalf(half + 0.249F));
			assertEquals(half + 0.5F, Util.roundToHalf(half + 0.25F));
			assertEquals(half + 0.5F, Util.roundToHalf(half + 0.251F));
		}
	}
}
