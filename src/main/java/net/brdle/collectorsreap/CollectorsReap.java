package net.brdle.collectorsreap;

import com.teamabnormals.blueprint.core.util.registry.RegistryHelper;
import com.teamabnormals.blueprint.core.util.registry.BlockSubRegistryHelper;
import net.brdle.collectorsreap.common.block.CRBlocks;
import net.brdle.collectorsreap.common.config.CRConfig;
import net.brdle.collectorsreap.common.item.CRItems;
import net.brdle.collectorsreap.common.item.CRItemSubRegistryHelper;
import net.brdle.collectorsreap.proxy.ClientProxy;
import net.brdle.collectorsreap.proxy.CommonProxy;
import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod(CollectorsReap.MODID)
public class CollectorsReap {
	public static final String MODID = "collectorsreap";
	public static final RegistryHelper REGISTRY_HELPER = RegistryHelper.create(MODID, helper -> {
		CRItemSubRegistryHelper itemHelper = new CRItemSubRegistryHelper(helper);
		helper.putSubHelper(Registries.ITEM, itemHelper);
		helper.putSubHelper(Registries.BLOCK, new BlockSubRegistryHelper(helper, itemHelper));
	});
	public static CommonProxy proxy;

	public CollectorsReap(IEventBus modBus, ModContainer modContainer) {
		bootstrapRegistries();
		REGISTRY_HELPER.register(modBus);

		proxy = FMLEnvironment.dist == Dist.CLIENT ? new ClientProxy() : new CommonProxy();
		proxy.start(modBus);

		modContainer.registerConfig(ModConfig.Type.COMMON, CRConfig.COMMON);
	}

	private static void bootstrapRegistries() {
		try {
			Class.forName(CRBlocks.class.getName());
			Class.forName(CRItems.class.getName());
		} catch (ClassNotFoundException exception) {
			throw new IllegalStateException("Failed to bootstrap Collectors Reap registry classes", exception);
		}
	}
}
