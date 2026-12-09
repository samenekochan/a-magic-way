import * as ItemList from "./item_list";
import { ItemStack } from "@minecraft/server";
import { getMagicData } from "./magic_list";

import * as SpellDB from "./spell_book_database";
export var reinforcement = {}

export function getReinforcementList() {
    return reinforcement;
}

export function registerReinforcementRecipe(id, data){
    data.from.forEach(from_id =>{
        if(reinforcement[from_id] === undefined) {
            reinforcement[from_id] = { list: [] };
        }
        reinforcement[from_id].list.push({
            to: id,
            price: data.cost
        });
    })
}