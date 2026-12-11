package com.github.samenekochan.amagicway;

import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.registry.ModItems;
import com.github.samenekochan.amagicway.registry.ModAttributes;
import com.github.samenekochan.amagicway.registry.ModGameRules;
import com.github.samenekochan.amagicway.registry.ModAttachments;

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
        ModAttributes.ATTRIBUTES.register(bus);
        ModAttachments.ATTACHMENTS.register(bus);
        bus.addListener(ModAttributes::addPlayerAttributes);
        bus.addListener(ModGameRules::setup);
    }
}
