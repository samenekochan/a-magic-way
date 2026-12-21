package com.github.samenekochan.amagicway;

import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.registry.ModArmor;
import com.github.samenekochan.amagicway.registry.ModBlocks;
import com.github.samenekochan.amagicway.registry.ModItems;
import com.github.samenekochan.amagicway.spell.SpellSwapMenu;
import com.github.samenekochan.amagicway.spell.CastingParticles;
import com.github.samenekochan.amagicway.table.LearningMenu;
import com.github.samenekochan.amagicway.table.WorkbenchMenu;
import com.github.samenekochan.amagicway.registry.ModAttributes;
import com.github.samenekochan.amagicway.registry.ModGameRules;
import com.github.samenekochan.amagicway.registry.ModAttachments;
import com.github.samenekochan.amagicway.registry.ModEntities;
import com.github.samenekochan.amagicway.registry.ModSpells;
import com.github.samenekochan.amagicway.registry.ModSounds;
import com.github.samenekochan.amagicway.config.HudConfig;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import com.github.samenekochan.amagicway.compat.CuriosRings;
import net.neoforged.fml.config.ModConfig;

@Mod(AMagicWay.MODID)
public class AMagicWay {
    public static final String MODID = ModConstants.MOD_ID;
    public static final boolean HAS_CURIOS = ModList.get().isLoaded("curios");

    @SuppressWarnings("null")
    public AMagicWay(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, HudConfig.SPEC);
        if (HAS_CURIOS)
            CuriosRings.register();
        ModArmor.MATERIALS.register(bus);
        bus.addListener(ModArmor::addArmor);
        ModBlocks.BLOCKS.register(bus);
        ModBlocks.BLOCK_ENTITIES.register(bus);
        bus.addListener(ModBlocks::addTables);
        ModItems.ITEMS_REGISTRY.register(bus);
        bus.addListener(ModItems::TabPush);
        ModDataComponents.DATA_COMPONENTS.register(bus);
        ModAttributes.ATTRIBUTES.register(bus);
        ModAttachments.ATTACHMENTS.register(bus);
        ModEntities.ENTITIES.register(bus);
        bus.addListener(com.github.samenekochan.amagicway.spell.SelectionInput::register);
        bus.addListener(com.github.samenekochan.amagicway.spell.MovementSpellInput::register);
        bus.addListener(com.github.samenekochan.amagicway.spell.PrivateMarkers::register);
        bus.addListener(ModEntities::attributes);
        bus.addListener(ModEntities::placements);
        CastingParticles.TYPES.register(bus);
        ModSounds.SOUNDS.register(bus);
        SpellSwapMenu.MENUS.register(bus);
        LearningMenu.MENUS.register(bus);
        WorkbenchMenu.MENUS.register(bus);
        bus.addListener(ModAttributes::addPlayerAttributes);
        bus.addListener(ModGameRules::setup);
        bus.addListener(ModSpells::setup);
        bus.addListener(ModSpells::complete);
    }
}
