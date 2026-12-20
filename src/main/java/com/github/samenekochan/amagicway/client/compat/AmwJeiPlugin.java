package com.github.samenekochan.amagicway.client.compat;

import java.util.LinkedHashMap;
import java.util.Map;

import com.github.samenekochan.amagicway.AMagicWay;
import com.github.samenekochan.amagicway.client.compat.TableRecipe.Station;
import com.github.samenekochan.amagicway.item.SpellScrolls;
import com.github.samenekochan.amagicway.registry.ModItems;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

@JeiPlugin
@SuppressWarnings("null")
public final class AmwJeiPlugin implements IModPlugin {
    // EMI can import JEI recipes, so only the native EMI plugin should register our tables.
    private static boolean useEmi() {
        return ModList.get().isLoaded("emi");
    }

    // JEI constructs plugins before block registration. Resolve stations only in registerCategories.
    private final Map<Station, RecipeType<TableRecipe>> types = new LinkedHashMap<>();

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(AMagicWay.MODID, "tables");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        if (useEmi())
            return;
        registration.registerSubtypeInterpreter(ModItems.SPELL_SCROLL.get(), new ISubtypeInterpreter<ItemStack>() {
            @Override
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                return SpellScrolls.id(stack).orElse(null);
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                return SpellScrolls.id(stack).map(ResourceLocation::toString).orElse("");
            }
        });
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        if (useEmi())
            return;
        for (var station : Station.values()) {
            var type = RecipeType.create(AMagicWay.MODID, station.id.getPath(), TableRecipe.class);
            types.put(station, type);
            registration.addRecipeCategories(new Category(station, type, registration.getJeiHelpers().getGuiHelper()));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (useEmi())
            return;
        types.forEach((station, type) -> registration.addRecipeCatalyst(station.block, type));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        if (useEmi())
            return;
        types.forEach((station, type) -> registration.addRecipes(type, TableRecipe.recipes(station)));
    }

    private record Category(Station station, RecipeType<TableRecipe> type, IGuiHelper gui)
            implements IRecipeCategory<TableRecipe> {
        @Override
        public RecipeType<TableRecipe> getRecipeType() {
            return type;
        }

        @Override
        public Component getTitle() {
            return station.block.getName();
        }

        @Override
        public IDrawable getIcon() {
            return gui.createDrawableItemLike(station.block);
        }

        @Override
        public int getWidth() {
            return TableRecipe.WIDTH;
        }

        @Override
        public int getHeight() {
            return TableRecipe.HEIGHT;
        }

        @Override
        public ResourceLocation getRegistryName(TableRecipe recipe) {
            return recipe.id();
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, TableRecipe recipe, IFocusGroup focuses) {
            for (int i = 0; i < recipe.inputs().size(); i++)
                builder.addInputSlot(recipe.x(i), recipe.y(i)).setStandardSlotBackground()
                    .addItemStack(recipe.inputs().get(i));
            builder.addOutputSlot(124, 10).setOutputSlotBackground().addItemStack(recipe.output());
        }

        @Override
        public void draw(TableRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double x, double y) {
            gui.getRecipeArrowFilled().draw(graphics, 94, 10);
            graphics.drawString(Minecraft.getInstance().font, recipe.note(), 1, 40, 0x404040, false);
        }
    }
}
