package com.github.samenekochan.amagicway.item;

import com.github.samenekochan.amagicway.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

// #anchor Item : Scroll Display Name
public final class SpellScrollItem extends Item {
    public SpellScrollItem(Properties properties) {
        super(java.util.Objects.requireNonNull(properties));
    }

    @Override
    @SuppressWarnings("null")
    public Component getName(ItemStack stack) {
        var id = SpellScrolls.id(stack).orElse(null);
        if (id == null)
            return Component.translatable("item.amw.spell_scroll");
        var original = ModItems.SCROLLS.get(id);
        if (original != null)
            return Component.translatable(original.get().getDescriptionId());
        var key = "spell." + id.getNamespace() + "." + id.getPath().replace('/', '.');
        return Component.translatable("item.amw.named_scroll", Component.translatableWithFallback(key, id.toString()));
    }
}
