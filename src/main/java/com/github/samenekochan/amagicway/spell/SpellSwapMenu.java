package com.github.samenekochan.amagicway.spell;

import java.util.List;
import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

// #anchor Spell Selection : Server-Owned Fast Swap
@SuppressWarnings("null")
public final class SpellSwapMenu extends AbstractContainerMenu {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, AMagicWay.MODID);
    public static final java.util.function.Supplier<MenuType<SpellSwapMenu>> TYPE = MENUS.register("spell_swap",
        () -> IMenuTypeExtension.create((id, inventory, data) -> new SpellSwapMenu(id,
            data.readList(buf -> buf.readResourceLocation()), data.readVarInt(), null)));

    public final List<ResourceLocation> spells;
    public final int selected;
    private final SpellSelection selection;
    private boolean used;

    private SpellSwapMenu(int id, List<ResourceLocation> spells, int selected, SpellSelection selection) {
        super(TYPE.get(), id);
        this.spells = List.copyOf(spells);
        this.selected = selected;
        this.selection = selection;
    }

    public static void use(Player player, InteractionHand hand) {
        var weapon = player.getItemInHand(hand);
        var stats = weapon.get(ModDataComponents.CASTING_WEAPON);
        if (stats == null || !SelectionInput.down(player) || player.isUsingItem() || player.isSpectator()
            || player.containerMenu != player.inventoryMenu)
            return;
        var choice = new SpellSelection(player, hand);
        if (!choice.valid(player, stats.fastSwap()))
            return;
        if (!stats.fastSwap()) {
            player.startUsingItem(hand);
            if (player instanceof ServerPlayer server)
                SpellSelection.begin(server, choice);
        } else if (player instanceof ServerPlayer server) {
            var spells = choice.contents.spells().subList(0, choice.size);
            int slot = choice.contents.selectedSlot();
            server
                .openMenu(new SimpleMenuProvider((id, inventory, owner) -> new SpellSwapMenu(id, spells, slot, choice),
                    Component.translatable("menu.amw.spell_swap")), data -> {
                        data.writeCollection(spells, (buf, spell) -> buf.writeResourceLocation(spell));
                        data.writeVarInt(slot);
                    });
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return !used && (selection == null || (!player.isUsingItem() && selection.valid(player, true)));
    }

    @Override
    public boolean clickMenuButton(Player player, int slot) {
        if (!(player instanceof ServerPlayer server) || player.containerMenu != this || selection == null
            || !stillValid(player))
            return false;
        used = selection.select(server, slot);
        return used;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slot) {
        return ItemStack.EMPTY;
    }
}
