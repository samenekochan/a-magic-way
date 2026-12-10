package com.github.samenekochan.amagicway;

import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.registry.ModItems;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(AMagicWay.MODID)
public class AMagicWay {
    public static final String MODID = ModConstants.MOD_ID;

    @SuppressWarnings("null")
    public AMagicWay(IEventBus bus) {
        ModItems.ITEMS_REGISTRY.register(bus);
        bus.addListener(ModItems::TabPush);
        ModDataComponents.DATA_COMPONENTS.register(bus);
    }
}
