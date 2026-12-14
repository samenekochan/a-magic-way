package com.github.samenekochan.amagicway.item;

import java.util.List;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

// #anchor Data : Stored Spells
/**
 * Spells stored in one item stack, separate from the book's capacity and
 * compatibility rules.
 *
 * @param spells       namespaced spell IDs in slot order, such as amw:fireball;
 *                     new books start empty
 * @param selectedSlot zero-based slot used for casting; both cycling and fast
 *                     swap select this slot
 */
public record SpellBookContents(List<ResourceLocation> spells, int selectedSlot) {
    public static final SpellBookContents EMPTY = new SpellBookContents(List.of(), 0);
    @SuppressWarnings("null") // Required and defaulted codec fields supply non-null constructor arguments.
    public static final Codec<SpellBookContents> CODEC = RecordCodecBuilder
        .<SpellBookContents>create(instance -> instance
            .group(ResourceLocation.CODEC.listOf(0, 256).fieldOf("spells").forGetter(SpellBookContents::spells),
                Codec.intRange(0, 255).optionalFieldOf("selectedSlot", 0).forGetter(SpellBookContents::selectedSlot))
            .apply(instance, SpellBookContents::new))
        .validate(SpellBookContents::validate);

    // #anchor Validation : Selected Spell Slot
    /**
     * Returns a codec error for invalid data; does not send chat or actionbar
     * messages.
     */
    private static DataResult<SpellBookContents> validate(SpellBookContents contents) {
        boolean validSlot = contents.spells().isEmpty() ? contents.selectedSlot() == 0
            : contents.selectedSlot() < contents.spells().size();
        if (!validSlot) {
            return DataResult.error(() -> "Selected spell slot is outside the book contents");
        }
        return DataResult.success(contents);
    }

    public SpellBookContents {
        spells = List.copyOf(spells);
    }
}
