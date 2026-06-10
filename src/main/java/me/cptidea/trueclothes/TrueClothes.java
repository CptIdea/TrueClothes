package me.cptidea.trueclothes;

import me.cptidea.trueclothes.net.TCNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(TrueClothes.MODID)
public final class TrueClothes {
    public static final String MODID = "trueclothes";
    public static final Logger LOG = LoggerFactory.getLogger("TrueClothes");

    public TrueClothes(IEventBus modBus, ModContainer container) {
        TCItems.ITEMS.register(modBus);
        TCAttachments.ATTACHMENTS.register(modBus);
        TCMenus.MENUS.register(modBus);
        TCTabs.TABS.register(modBus);
        TCComponents.COMPONENTS.register(modBus);
        TCRecipes.RECIPE_SERIALIZERS.register(modBus);
        container.registerConfig(ModConfig.Type.CLIENT, TCConfig.CLIENT_SPEC);
        container.registerConfig(ModConfig.Type.COMMON, TCConfig.COMMON_SPEC);

        modBus.addListener(TCNetwork::register);
        // Client-only wiring lives in me.cptidea.trueclothes.client.TrueClothesClient
        // (registered via @EventBusSubscriber on the client dist).
    }
}
