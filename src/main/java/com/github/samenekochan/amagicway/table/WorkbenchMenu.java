package com.github.samenekochan.amagicway.table;

import com.github.samenekochan.amagicway.block.WorkbenchBlock;
import java.util.List;
import java.util.function.Supplier;
import com.github.samenekochan.amagicway.registry.ModBlocks;
import com.github.samenekochan.amagicway.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import com.github.samenekochan.amagicway.AMagicWay;

// #anchor Tables : Personal inputs and shared reinforcement lapis
@SuppressWarnings("null")
public final class WorkbenchMenu extends AbstractContainerMenu {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, AMagicWay.MODID);
    public static final Supplier<MenuType<WorkbenchMenu>> TYPE = MENUS.register("magic_workbench",
        () -> IMenuTypeExtension.create((id, inventory, data) ->
            new WorkbenchMenu(id, inventory, data.readBlockPos(), data.readBoolean())));
    private final SimpleContainer work;
    private final SimpleContainer stored;
    private final Player owner;
    private boolean bindingChanged;
    private final BlockPos pos;
    public final boolean binding;
    private final List<Item> upgrades;

    public WorkbenchMenu(int id, Inventory inventory, BlockPos pos, boolean binding) {
        super(TYPE.get(), id);
        this.pos = pos.immutable();
        this.binding = binding;
        owner = inventory.player;
        work = new SimpleContainer(binding ? 2 : 1);
        if (owner instanceof ServerPlayer) {
            if (!(owner.level().getBlockEntity(pos) instanceof WorkbenchBlock.Storage storage))
                throw new IllegalStateException("Missing workbench at " + pos);
            stored = storage.slots;
            // Recover inputs saved by the earlier two-slot version on first open.
            for (int i = 0; i < work.getContainerSize(); i++) {
                if (!stored.getItem(i).isEmpty())
                    work.setItem(i, stored.removeItem(i, Integer.MAX_VALUE));
            }
            if (binding)
                work.addListener(container -> bindingChanged = true);
        } else {
            stored = new SimpleContainer(2);
        }
        upgrades = binding ? List.of() : BuiltInRegistries.ITEM.stream()
            .filter(item -> item.components().has(ModDataComponents.REINFORCEMENT.get())).toList();
        addSlot(new Slot(work, 0, binding ? 65 : 12, binding ? 20 : 28) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        addSlot(new Slot(binding ? work : stored, 1, binding ? 95 : 12, binding ? 20 : 54) {
            @Override
            public int getMaxStackSize() {
                return binding ? 1 : super.getMaxStackSize();
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return binding || stack.is(Items.LAPIS_LAZULI);
            }
        });
        int x = 8;
        int y = 84;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inventory, 9 + row * 9 + col, x + col * 18, y + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inventory, col, x + col * 18, y + 58));
    }

    public static void open(ServerPlayer player, BlockPos pos, boolean binding) {
        var title = (binding ? ModBlocks.BINDING : ModBlocks.REINFORCEMENT).get().getName();
        player.openMenu(new SimpleMenuProvider((id, inventory, owner) ->
            new WorkbenchMenu(id, inventory, pos, binding), title), buf -> {
                buf.writeBlockPos(pos);
                buf.writeBoolean(binding);
            });
    }

    public ItemStack input() {
        return work.getItem(0);
    }

    public ItemStack material() {
        return getSlot(1).getItem();
    }

    public List<Item> targets() {
        if (input().isEmpty())
            return List.of();
        var source = BuiltInRegistries.ITEM.getKey(input().getItem());
        return upgrades.stream().filter(item -> item.components().get(ModDataComponents.REINFORCEMENT.get())
            .from().contains(source)).toList();
    }

    @Override
    public boolean stillValid(Player player) {
        return !player.isSpectator() && player.canInteractWithBlock(pos, 4)
            && (player.level().isClientSide || player.level().getBlockEntity(pos) instanceof WorkbenchBlock.Storage storage
                && storage.slots == stored)
            && player.level().getBlockState(pos).is((binding ? ModBlocks.BINDING : ModBlocks.REINFORCEMENT).get());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide)
            clearContainer(player, work);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size())
            return ItemStack.EMPTY;
        var slot = slots.get(index);
        var stack = slot.getItem();
        var original = stack.copy();
        boolean ingredient = binding ? !stack.has(ModDataComponents.SPELL_BOOK) : stack.is(Items.LAPIS_LAZULI);
        int target = ingredient ? 1 : 0;
        if (index < 2 ? !moveItemStackTo(stack, 2, slots.size(), true)
            : !moveItemStackTo(stack, target, target + 1, false))
            return ItemStack.EMPTY;
        if (stack.isEmpty())
            slot.set(ItemStack.EMPTY);
        else
            slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }

    // Apply only after the inventory click has finished moving both stacks.
    @Override
    public void broadcastChanges() {
        if (bindingChanged && owner.containerMenu == this && stillValid(owner)) {
            var result = Binding.preview(input(), material());
            if (!result.isEmpty()) {
                work.removeItem(1, 1);
                work.setItem(0, result);
            }
            bindingChanged = false;
        }
        super.broadcastChanges();
    }

    // Two 8-bit book indices and a menu revision fit in a vanilla VarInt button.
    private static final int MOVE = 1 << 30;
    private static final int EXTRACT = 1 << 29;

    public int extractButton(int index) {
        return EXTRACT | getStateId() << 8 | index;
    }

    public int moveButton(int from, int to) {
        return MOVE | (getStateId() & 0x3fff) << 16 | from << 8 | to;
    }

    // #anchor Tables : Validate again before consuming anything
    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer) || player.containerMenu != this || !stillValid(player)
            || button < 0 || input().getCount() != 1)
            return false;
        if (binding && button >= MOVE) {
            int from = button >> 8 & 255;
            int to = button & 255;
            if (button != moveButton(from, to) || !Binding.move(input(), from, to))
                return false;
            work.setChanged();
            return true;
        }
        if (binding) {
            int index = button & 255;
            if (button != extractButton(index))
                return false;
            var scroll = Binding.remove(input(), index);
            if (scroll.isEmpty())
                return false;
            player.getInventory().placeItemBackInInventory(scroll);
            work.setChanged();
            return true;
        }
        ItemStack result;
        int cost;
        if (!material().is(Items.LAPIS_LAZULI))
            return false;
        if (button < AttributeUpgrade.ALL.size()) {
            result = AttributeUpgrade.ALL.get(button).preview(input());
            cost = AttributeUpgrade.COST;
        } else {
            int index = button - AttributeUpgrade.ALL.size();
            var options = targets();
            if (index >= options.size())
                return false;
            var target = options.get(index).getDefaultInstance();
            cost = target.get(ModDataComponents.REINFORCEMENT).cost();
            result = Reinforcement.upgrade(input(), target);
        }
        if (result.isEmpty() || material().getCount() < cost)
            return false;
        stored.removeItem(1, cost);
        work.setItem(0, result);
        return true;
    }
}
