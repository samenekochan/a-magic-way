package com.github.samenekochan.amagicway.table;

import java.util.ArrayList;
import java.util.List;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.item.SpellScrolls;
import com.github.samenekochan.amagicway.spell.SpellDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

// #anchor Learning : Scroll costs
@SuppressWarnings("null")
public record ScrollRecipe(SpellDefinition spell, List<Material> materials) {
    private static final List<String> ELEMENTS = List.of("fire", "dark", "nature", "light", "water", "ice",
        "wind", "thunder", "void");
    private static final int[] BOOKSHELVES = { 0, 7, 13, 19, 25 };

    public record Material(Item item, int count) {
        public int available(Player player) {
            int total = 0;
            for (var stack : player.getInventory().items)
                if (stack.is(item))
                    total += stack.getCount();
            return total;
        }

        private void consume(Player player) {
            int remaining = count;
            for (var stack : player.getInventory().items) {
                if (!stack.is(item))
                    continue;
                int take = Math.min(remaining, stack.getCount());
                stack.shrink(take);
                remaining -= take;
                if (remaining == 0)
                    break;
            }
        }
    }

    public static ScrollRecipe of(SpellDefinition spell) {
        var elements = spell.attributes().stream().filter(ELEMENTS::contains).distinct().toList();
        var costs = new ArrayList<Material>();
        if (spell.castTicks() > 0)
            costs.add(new Material(Items.PAPER, Math.ceilDiv(spell.castTicks(), 10)));
        for (String element : elements) {
            int amount = (int) Math.ceil((spell.soulCost() + spell.castTicks() + 100 * spell.grade())
                / (30 * elements.size()));
            var id = ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, element + "_magic_essence");
            if (amount > 0)
                costs.add(new Material(BuiltInRegistries.ITEM.get(id), amount));
        }
        return new ScrollRecipe(spell, List.copyOf(costs));
    }

    public int requiredBookshelves() {
        return BOOKSHELVES[spell.grade()];
    }

    public static int countBookshelves(Level level, BlockPos pos) {
        int count = 0;
        for (var nearby : BlockPos.betweenClosed(pos.offset(-2, -2, -2), pos.offset(2, 2, 2))) {
            if (level.isLoaded(nearby) && level.getBlockState(nearby).is(Blocks.BOOKSHELF) && ++count == 25)
                break;
        }
        return count;
    }

    public boolean canCraft(Player player, int shelves) {
        return !player.isSpectator() && (player.isCreative() || (shelves >= requiredBookshelves()
            && materials.stream().allMatch(cost -> cost.available(player) >= cost.count())));
    }

    boolean craft(Player player, BlockPos pos) {
        if (player.level().isClientSide || !canCraft(player, countBookshelves(player.level(), pos)))
            return false;
        var scroll = SpellScrolls.create(spell.id());
        if (!player.isCreative())
            materials.forEach(cost -> cost.consume(player));
        if (!player.getInventory().add(scroll))
            player.drop(scroll, false);
        player.getInventory().setChanged();
        return true;
    }
}
