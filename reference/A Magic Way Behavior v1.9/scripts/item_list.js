import { system } from "@minecraft/server";
import { updateReinforcementTable } from "./magic_reinforcement_table";
import { NoveltyManager, AccessoriesSlot } from "./lib/NoveltyManager";
import { updateMagicLearningStation } from "./magic_learning_station";
import { importMagicData } from "./magic_list";
import { updateSpellRecipes } from "./spell_recipes";
import { updateSpellBindingTable } from "./spell_binding_table";

export var scroll = {
	"amw:none_scroll":"none"
}

NoveltyManager.registerAccessoriesItem("amw:book_of_dharma", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:holy_book", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:alchemist_journal_part_2", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:book_of_witchcraft", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:manuscript", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:naturalist_guidance", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:pyromancer_spell_book", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:sacred_book", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:sorcerer_spell_book", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:theory_of_darkness", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:wicked_book", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:wizard_knowledge_volume_2", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:zeus_archive_book", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:basic_spell_book", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:grimore", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:summoner_tale", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:wizard_knowledge_volume_1", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:magic_research_book", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:alchemist_journal_part_1", AccessoriesSlot.Spellbook);
NoveltyManager.registerAccessoriesItem("amw:wizard_ring", AccessoriesSlot.Trinket);
NoveltyManager.registerAccessoriesItem("amw:soul_catcher_ring", AccessoriesSlot.Trinket);

export var predefine_attributes = {};

export var predefine_spell_book = {
	// "amw:pyromancer_spell_book": {
	// 	locked_spell: [ 0, 1 ],
	// 	spell: [
	// 		"fire_bullet",
	// 		"fireball",
	// 	]
	// }
};

export var attribute_point = {};

export var cast_weapon = {};

export var spell_book = {}

export function getScrolls(){
	return scroll;
}

export function getPredefineAttributes(){
	return predefine_attributes;
}

export function getPredefineSpellBooks(){
	return predefine_spell_book;
}

export function getAttributePoint(){
	return attribute_point;
}

export function getCastWeapons(){
	return cast_weapon;
}

export function getSpellBooks(){
	return spell_book;
}


let compiled_data = {};

system.afterEvents.scriptEventReceive.subscribe(s=>{
    if(compiled_data[s.id]){
        compiled_data[s.id] += s.message;
    }else{
        compiled_data[s.id] = s.message;
    }
    
    try{
        let data = JSON.parse(compiled_data[s.id]);
		let scan_spellbook = false;

		for(let id of Object.keys(data.spell_book)){
			let spellbook_data = data.spell_book[id];
			if(spellbook_data.predefine){
				predefine_spell_book[id] = spellbook_data.predefine;
				spell_book[id] = spellbook_data;
				delete spell_book[id].predefine;
			}else{
				spell_book[id] = spellbook_data;
			}
			scan_spellbook = true;
		}

		for(let id of Object.keys(data.casting_weapon)){
			let casting_weapon_data = data.casting_weapon[id];
			cast_weapon[id] = {
				soul_efficiency: casting_weapon_data.soul_efficiency,
				cast_efficiency: casting_weapon_data.cast_efficiency,
			}
			if(casting_weapon_data.fast_swap){
				cast_weapon[id].fast_swap = {};
			}
		}

		for(let id of Object.keys(data.magic_attributes)){
			attribute_point[id] = data.magic_attributes[id];
		}

		for(let id of Object.keys(data.predefine_attributes)){
			predefine_attributes[id] = data.predefine_attributes[id];
		}

		for(let id of Object.keys(data.magic)){
			importMagicData(id, data.magic[id]);
			scroll[data.magic[id].item_type] = id;
			console.log(data.magic[id].item_type, id, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa")
		}

		if(scan_spellbook) updateReinforcementTable();
		updateMagicLearningStation();
		updateSpellRecipes();
		updateSpellBindingTable();

        delete compiled_data[s.id];
        console.log("[MagicDatabase] Successful add data to database");
    }catch(error){
        console.log("[MagicDatabase] Compiling data...");
    }
}, { namespaces: [ "amw_load_database" ]})

const GradeToInt = {
	basic: 0,
	intermediate: 1,
	advance: 2,
	expert: 3,
	master: 4
}

export function registerSpellbookData(id, data){
	if(data.predefine_spells && data.predefine_spells.length > 0){
		predefine_spell_book[id] = {
			spell: data.predefine_spells,
			locked_spell: Array.from({ length: data.predefine_spells.length }, (_, i) => i)
		}
	}
	if(typeof data.grade[0] !== "number"){
		data.grade[0] = GradeToInt[data.grade[0]];
		data.grade[1] = GradeToInt[data.grade[1]];
	}

	spell_book[id] = data;
}

export function registerCastWeaponData(id, data){
	cast_weapon[id] = data;
}

export function registerScrollData(id, data){
	scroll[id] = data.identifier;
}

export function registerAttributeData(id, data){
	attribute_point[id] = data.points;

	if(data.predefine_attributes){
		predefine_attributes[id] = data.predefine_attributes;
	}
}
