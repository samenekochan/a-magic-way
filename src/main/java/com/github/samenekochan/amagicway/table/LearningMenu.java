package com.github.samenekochan.amagicway.table;

import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModBlocks;
import com.github.samenekochan.amagicway.spell.SpellDefinition;
import com.github.samenekochan.amagicway.spell.SpellRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

// #anchor Learning : Server-owned recipe selection
@SuppressWarnings("null")
public final class LearningMenu extends AbstractContainerMenu {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, AMagicWay.MODID);
    public static final Supplier<MenuType<LearningMenu>> TYPE = MENUS.register("magic_learning_station",
        () -> IMenuTypeExtension.create((id, inventory, data) -> new LearningMenu(id, inventory, data.readBlockPos(),
            data.readList(buf -> buf.readResourceLocation()))));

    private final BlockPos pos;
    private final DataSlot shelves = DataSlot.standalone();
    public final List<ScrollRecipe> recipes;
    private final List<ResourceLocation> serverOrder;

    private static List<ResourceLocation> catalogue() {
        return SpellRegistry.INSTANCE.discoverable().stream()
            .sorted(Comparator.comparingInt(SpellDefinition::grade).thenComparing(SpellDefinition::id))
            .map(SpellDefinition::id).toList();
    }

    public LearningMenu(int id, Inventory inventory, BlockPos pos) {
        this(id, inventory, pos, catalogue());
    }

    private LearningMenu(int id, Inventory inventory, BlockPos pos, List<ResourceLocation> order) {
        super(TYPE.get(), id);
        this.pos = pos.immutable();
        serverOrder = List.copyOf(order);
        var entries = SpellRegistry.INSTANCE.entries();
        recipes = order.stream().map(entries::get)
            .filter(entry -> entry != null && !entry.disabled() && !entry.hidden())
            .map(entry -> ScrollRecipe.of(entry.definition())).toList();
        addDataSlot(shelves);
        // Keep material totals synchronized while the screen is open.
        for (int i = 0; i < inventory.items.size(); i++)
            addSlot(new Slot(inventory, i, 0, 0));
        updateShelves(inventory.player);
    }

    public static void open(ServerPlayer player, BlockPos pos) {
        var order = catalogue();
        player.openMenu(new SimpleMenuProvider((id, inventory, owner) -> new LearningMenu(id, inventory, pos, order),
            ModBlocks.LEARNING.get().getName()), buf -> {
                buf.writeBlockPos(pos);
                buf.writeCollection(order, (out, key) -> out.writeResourceLocation(key));
            });
    }

    // A client missing an add-on may display fewer rows. Keep the server's button IDs.
    public int buttonId(int row) {
        return serverOrder.indexOf(recipes.get(row).spell().id());
    }

    private void updateShelves(Player player) {
        if (!player.level().isClientSide)
            shelves.set(ScrollRecipe.countBookshelves(player.level(), pos));
    }

    public int bookshelves() {
        return shelves.get();
    }

    @Override
    public void broadcastChanges() {
        if (!slots.isEmpty() && slots.getFirst().container instanceof Inventory inventory
            && inventory.player.tickCount % 10 == 0)
            updateShelves(inventory.player);
        super.broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return !player.isSpectator() && player.canInteractWithBlock(pos, 4)
            && player.level().getBlockState(pos).is(ModBlocks.LEARNING.get());
    }

    @Override
    public boolean clickMenuButton(Player player, int index) {
        if (!(player instanceof ServerPlayer) || player.containerMenu != this || !stillValid(player)
            || index < 0 || index >= recipes.size())
            return false;
        var recipe = recipes.get(index);
        var entry = SpellRegistry.INSTANCE.entries().get(recipe.spell().id());
        return entry != null && !entry.disabled() && !entry.hidden() && recipe.craft(player, pos);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }
}
