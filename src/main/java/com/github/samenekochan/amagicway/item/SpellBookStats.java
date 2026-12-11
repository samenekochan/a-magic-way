package com.github.samenekochan.amagicway.item;

import java.util.List;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

// #anchor Data : Spell Book Rules
/**
 * Describes which spells a book can hold. Stored spells live in
 * {@link SpellBookContents}. Grades follow the original order: basic 0,
 * intermediate 1, advance 2, expert 3, master 4.
 */
public record SpellBookStats(int maxSpells, List<String> compatibleAttributes, List<String> incompatibleAttributes,
    List<String> compatibleTypes, int minGrade, int maxGrade) {

    @SuppressWarnings("null") // Required and defaulted codec fields supply non-null constructor arguments.
    public static final Codec<SpellBookStats> CODEC = RecordCodecBuilder.<SpellBookStats>create(instance -> instance
        .group(Codec.intRange(1, 256).fieldOf("maxSpells").forGetter(SpellBookStats::maxSpells),
            Codec.STRING.listOf().fieldOf("compatibleAttributes").forGetter(SpellBookStats::compatibleAttributes),
            Codec.STRING.listOf().optionalFieldOf("incompatibleAttributes", List.of())
                .forGetter(SpellBookStats::incompatibleAttributes),
            Codec.STRING.listOf().fieldOf("compatibleTypes").forGetter(SpellBookStats::compatibleTypes),
            Codec.intRange(0, 4).fieldOf("minGrade").forGetter(SpellBookStats::minGrade),
            Codec.intRange(0, 4).fieldOf("maxGrade").forGetter(SpellBookStats::maxGrade))
        .apply(instance, SpellBookStats::new)).validate(SpellBookStats::validate);

    // #anchor Validation : Spell Grade Range
    private static DataResult<SpellBookStats> validate(SpellBookStats book) {
        if (book.minGrade() > book.maxGrade()) {
            return DataResult.error(() -> "Minimum spell grade exceeds maximum grade");
        }
        return DataResult.success(book);
    }

    public SpellBookStats {
        compatibleAttributes = List.copyOf(compatibleAttributes);
        incompatibleAttributes = List.copyOf(incompatibleAttributes);
        compatibleTypes = List.copyOf(compatibleTypes);
    }
}
