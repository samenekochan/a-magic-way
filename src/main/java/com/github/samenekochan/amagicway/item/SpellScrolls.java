package com.github.samenekochan.amagicway.item;

import java.util.Optional;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import com.github.samenekochan.amagicway.registry.ModItems;
import com.github.samenekochan.amagicway.spell.SpellDefinition;
import com.github.samenekochan.amagicway.spell.SpellRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

// #anchor API : Spell Scrolls
public final class SpellScrolls {
    private SpellScrolls() {
    }

    /** Read any stack, including scrolls from commands and other mods. */
    @SuppressWarnings("null")
    public static Optional<ResourceLocation> id(ItemStack stack) {
        return stack.isEmpty() ? Optional.empty() : Optional.ofNullable(stack.get(ModDataComponents.SPELL_SCROLL));
    }

    /**
     * Existing hidden spells remain usable. Disabled and unknown spells cannot
     * bind.
     */
    public static Optional<SpellDefinition> resolve(ItemStack stack) {
        return id(stack).flatMap(SpellRegistry.INSTANCE::castable);
    }

    /**
     * Materialize an existing scroll, including on unbinding. Preserve the ID even
     * if the original add-on is unavailable. For new acquisitions, use
     * discoverable().
     */
    @SuppressWarnings("null")
    public static ItemStack create(ResourceLocation id) {
        var stack = ModItems.SCROLLS.getOrDefault(id, ModItems.SPELL_SCROLL).toStack();
        stack.set(ModDataComponents.SPELL_SCROLL, id);
        return stack;
    }
}
