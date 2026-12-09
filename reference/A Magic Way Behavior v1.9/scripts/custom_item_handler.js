import { world, system, ItemStack, ItemTypes } from "@minecraft/server";

import { registerSpellbookData, registerCastWeaponData, registerAttributeData, registerScrollData } from "./item_list";
import { updateMagicLearningStation } from "./magic_learning_station";
import { updateSpellRecipes } from "./spell_recipes";
import { updateSpellBindingTable } from "./spell_binding_table";
import { updateReinforcementTable } from "./magic_reinforcement_table";
import { registerReinforcementRecipe } from "./magic_reinforcement_recipes";
import { initializeSpellBookDatabase } from "./spell_book_database";
import { MagicLibrary } from "./lib/MagicLibrary";
import { registerMagicData } from "./magic_list";

const MAX_ITEMS_ITERATION = 50;

system.beforeEvents.startup.subscribe(s => {
    s.itemComponentRegistry.registerCustomComponent("magic:spellbook", {});
    s.itemComponentRegistry.registerCustomComponent("magic:attribute", {});
    s.itemComponentRegistry.registerCustomComponent("magic:casting_weapon", {});
    s.itemComponentRegistry.registerCustomComponent("magic:spell", {});
    s.itemComponentRegistry.registerCustomComponent("magic:reinforcement_recipe", {});
});

system.run(()=>{
    let all_item = ItemTypes.getAll();
    let item_length = all_item.length;
    let iteration = 0;
    let run_id = system.runInterval(()=>{
        for (let i = 0; i < MAX_ITEMS_ITERATION; i++) {
            if (iteration >= item_length) {
                updateMagicLearningStation();
                updateSpellRecipes();
                updateSpellBindingTable();
                updateReinforcementTable();
                initializeSpellBookDatabase();
                system.run(()=>{
                    updateMagicLearningStation();
                    updateSpellRecipes();
                    updateSpellBindingTable();
                    updateReinforcementTable();
                    initializeSpellBookDatabase();
                })
                system.clearRun(run_id);
                return;
            }

            let item = new ItemStack(all_item[iteration]);

            if(item.hasComponent("magic:spellbook")){
                console.log(`[MagicDatabase] Adding ${item.typeId} to spellbook database.`);
                let component = item.getComponent("magic:spellbook");
                // console.warn(JSON.stringify(component.customComponentParameters.params))
                registerSpellbookData(item.typeId, component.customComponentParameters.params);
            }

            if(item.hasComponent("magic:attribute")){
                console.log(`[MagicDatabase] Adding ${item.typeId} to magic attribute database.`);
                let component = item.getComponent("magic:attribute");
                // console.warn(JSON.stringify(component.customComponentParameters.params))
                registerAttributeData(item.typeId, component.customComponentParameters.params);
            }

            if(item.hasComponent("magic:casting_weapon")){
                console.log(`[MagicDatabase] Adding ${item.typeId} to casting weapon database.`);
                let component = item.getComponent("magic:casting_weapon");
                // console.warn(JSON.stringify(component.customComponentParameters.params))
                registerCastWeaponData(item.typeId, component.customComponentParameters.params);
            }

            if(item.hasComponent("magic:reinforcement_recipe")){
                console.log(`[MagicDatabase] Adding ${item.typeId} to reinforcement recipes database.`);
                let component = item.getComponent("magic:reinforcement_recipe");
                // console.warn(JSON.stringify(component.customComponentParameters.params))
                registerReinforcementRecipe(item.typeId, component.customComponentParameters.params);
            }

            if(item.hasComponent("magic:spell")){
                let component = item.getComponent("magic:spell");
                // console.warn(JSON.stringify(component.customComponentParameters.params))
                registerScrollData(item.typeId, component.customComponentParameters.params);
                registerMagicData(item.typeId, component.customComponentParameters.params);
            }

            iteration++;
        }
    })
})