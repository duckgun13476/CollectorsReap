package net.brdle.collectorsreap;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.toml.TomlParser;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.InvalidVersionSpecificationException;
import org.apache.maven.artifact.versioning.VersionRange;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DependencyVersionsTest {
	private static VersionRange dependency(String modId, String type) throws IOException, InvalidVersionSpecificationException {
		try (var input = DependencyVersionsTest.class.getResourceAsStream("/META-INF/neoforge.mods.toml")) {
			assertNotNull(input);
			List<UnmodifiableConfig> dependencies = new TomlParser().parse(input).get("dependencies.collectorsreap");
			var dependency = dependencies.stream().filter(entry -> modId.equals(entry.get("modId"))).findFirst().orElseThrow();
			assertEquals(type, dependency.get("type"));
			return VersionRange.createFromVersionSpec(dependency.get("versionRange"));
		}
	}

	@Test
	void onlySupportsTestedBoatloadRegistrationApi() throws Exception {
		var range = dependency("boatload", "optional");
		assertTrue(range.containsVersion(new DefaultArtifactVersion("6.0.2")));
		assertFalse(range.containsVersion(new DefaultArtifactVersion("6.0.1")));
		assertFalse(range.containsVersion(new DefaultArtifactVersion("6.1.4")));
	}

	@Test
	void requiresRebornBuildWithFishBreedingCapabilities() throws Exception {
		var range = dependency("letfishlove", "optional");
		assertTrue(range.containsVersion(new DefaultArtifactVersion("1.1.1-mc1.21.1-neoforge")));
		assertFalse(range.containsVersion(new DefaultArtifactVersion("1.1.1")));
		assertFalse(range.containsVersion(new DefaultArtifactVersion("1.1.2-mc1.21.1-neoforge")));
	}

	@Test
	void requiresFarmersDelightWithDragonFruitTemplatesAndTags() throws Exception {
		var range = dependency("farmersdelight", "required");
		assertFalse(range.containsVersion(new DefaultArtifactVersion("1.2.9")));
		assertFalse(range.containsVersion(new DefaultArtifactVersion("1.3.0")));
		assertTrue(range.containsVersion(new DefaultArtifactVersion("1.3.1")));
		assertTrue(range.containsVersion(new DefaultArtifactVersion("1.3.2")));
	}
}
