package net.brdle.collectorsreap.common.event;

import net.brdle.collectorsreap.common.crafting.EnabledCondition;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = "collectorsreap", bus = EventBusSubscriber.Bus.MOD)
public final class RecipeConditionRegistration {
    private RecipeConditionRegistration() {
    }

    @SubscribeEvent
    public static void registerConditions(RegisterEvent event) {
        event.register(
            NeoForgeRegistries.Keys.CONDITION_CODECS,
            ResourceLocation.fromNamespaceAndPath("collectorsreap", "enabled"),
            () -> EnabledCondition.CODEC
        );
    }
}
