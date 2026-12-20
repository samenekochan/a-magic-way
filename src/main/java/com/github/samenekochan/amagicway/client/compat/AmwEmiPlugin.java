package com.github.samenekochan.amagicway.client.compat;

import com.github.samenekochan.amagicway.client.compat.TableRecipe.Station;
import com.github.samenekochan.amagicway.registry.ModItems;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.network.chat.Component;

@EmiEntrypoint
@SuppressWarnings("null")
public final class AmwEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        registry.setDefaultComparison(ModItems.SPELL_SCROLL.get(), Comparison.compareComponents());
        for (var station : Station.values()) {
            var icon = EmiStack.of(station.block);
            var category = new EmiRecipeCategory(station.id, icon) {
                @Override
                public Component getName() {
                    return station.block.getName();
                }
            };
            registry.addCategory(category);
            registry.addWorkstation(category, icon);
            for (var recipe : TableRecipe.recipes(station))
                registry.addRecipe(new Display(category, recipe));
        }
    }

    private static final class Display extends BasicEmiRecipe {
        private final TableRecipe recipe;

        Display(EmiRecipeCategory category, TableRecipe recipe) {
            super(category, recipe.id(), TableRecipe.WIDTH, TableRecipe.HEIGHT);
            this.recipe = recipe;
            recipe.inputs().forEach(stack -> inputs.add(EmiStack.of(stack)));
            outputs.add(EmiStack.of(recipe.output()));
        }

        @Override
        public boolean supportsRecipeTree() {
            // Binding and stat allocation change the same stack in place.
            return !recipe.transformsItem();
        }

        @Override
        public void addWidgets(WidgetHolder widgets) {
            for (int i = 0; i < inputs.size(); i++)
                widgets.addSlot(inputs.get(i), recipe.x(i) - 1, recipe.y(i) - 1);
            widgets.addFillingArrow(94, 10, 1000);
            widgets.addSlot(outputs.getFirst(), 119, 5).large(true).recipeContext(this);
            widgets.addText(recipe.note(), 1, 40, 0x404040, false);
        }
    }
}
