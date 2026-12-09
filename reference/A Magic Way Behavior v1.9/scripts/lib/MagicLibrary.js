import { world, system } from "@minecraft/server";

function generateUUID() {
    return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
        const r = Math.random() * 16 | 0;
        const v = c === 'x' ? r : (r & 0x3 | 0x8);
        return v.toString(16);
    });
}
var PlayerMagicAttributes = {};

system.afterEvents.scriptEventReceive.subscribe(s=>{
    if(s.id == "amw:get_magic_attributes"){
        PlayerMagicAttributes[s.sourceEntity.id] = JSON.parse(s.message);
    }else if(s.id == "amw:cast_api_spell"){
        if(SpellCastFunction[s.message] == undefined) return;
        let data = {
            source: s.sourceEntity,
            attributes: MagicLibrary.getPlayerMagicAttributes(s.sourceEntity)
        }
        SpellCastFunction[s.message](data);
    }
}, { namespaces: [ "amw" ]});

var SpellCastFunction = {};

let dimension;

system.run(()=>{
    dimension = world.getDimension("minecraft:overworld");
})

class SpellBookDatabase{
    constructor(identifier){
        this.name = "Book";
        this.max_spell = 1;
        this.compatible_attributes = [
            "creation",
            "restoration",
            "conjuration",
            "destruction",
            "transmutation",
            "manipulation",
            "nature",
            "fire", 
            "void", 
            "dark",
            "water",
            "thunder",
            "wind",
            "light",
            "ice"
        ];
        this.incompatible_attributes = [];
        this.compatible_types = [
            "create",
            "action",
            "summon",
            "enchance",
            "combat",
            "curse"
        ];
        this.grade = [ 0, 0 ];
    }

    addPredefinedSpell(spell_name){
        if(this.predefine){
            this.predefine.spell.push(spell_name);
            this.predefine.locked_spell.push((this.predefine.spell.length - 1));
        }else{
            this.predefine = {
                locked_spell: [ 0 ],
                spell: [
                    spell_name
                ]
            }
        }
    }

    getJSON(){
        return {
            path: "",
            name: this.name,
            max_spell: this.max_spell,
            compatible_attributes: this.compatible_attributes,
            compatible_types: this.compatible_types,
            incompatible_attributes: this.incompatible_attributes,
            grade: this.grade,
            predefine: this.predefine
        }
    }
}

class CastingWeaponDatabase{
    constructor(identifier){
        this.fast_swap = false;
        this.soul_efficiency = 1.0;
        this.cast_efficiency = 1.0;
    }

    getJSON(){
        let data = {
            cast_efficiency: this.cast_efficiency,
            soul_efficiency: this.soul_efficiency
        }
        if(this.fast_swap) data.fast_swap = {}

        return data;
    }
}

class PredefineAttributesDatabase{
    constructor(identifier){
        this.identifier;
    }
    
    addAttribute(attribute, point){
        this[attribute] = point;
    }
}

class SpellDatabase{
    constructor(identifier, item_type){
        this.identifier = identifier;
        this.item_type = item_type;
        this.name;
        this.path;
        this.attribute;
        this.grade;
        this.type;
        this.cast_duration;
        this.soul_cost;
        this.incompatible_attributes_multiplier;
        this.compatible_attributes_multiplier;
        this.description;
        this.function = generateUUID();
    }

    subscribe(callback){
        SpellCastFunction[this.function] = callback;
    }
    
    getJSON(){
        let data = {
            identifier: this.identifier,
            name: this.name,
            path: this.path,
            attribute: this.attribute,
            grade: this.grade,
            type: this.type,
            cast_duration: this.cast_duration,
            soul_cost: this.soul_cost,
            incompatible_attributes_multiplier: this.incompatible_attributes_multiplier,
            compatible_attributes_multiplier: this.compatible_attributes_multiplier,
            description: this.description,
            function: this.function
        }
        return data;
    }
}

export const GradeList = {
	Basic: 0,
	Intermediate: 1,
	Advance: 2,
	Expert: 3,
	Master: 4
}

export const MagicTypes = {
    Create: "create",
    Action: "action",
    Summon: "summon",
    Enchance: "enchance",
    Combat: "combat",
    Curse: "curse"
}

export class MagicLibrary{
    constructor(){ 
        this.id = generateUUID();
        this.SendDatabase = {
            spell_book: {},
            casting_weapon: {},
            magic_attributes: {},
            predefine_attributes: {},
            magic: {}
        }
    }

    addSpellBook(id){
        let data = new SpellBookDatabase(id);
        this.SendDatabase.spell_book[id] = data;
        return data;
    }

    addCastingWeapon(id){
        let data = new CastingWeaponDatabase(id);
        this.SendDatabase.casting_weapon[id] = data;
        return data;
    }

    addAttributePoint(id, points){
        this.SendDatabase.magic_attributes[id] = points;
    }

    addPredefineAttributes(id){
        let data = new PredefineAttributesDatabase(id);
        this.SendDatabase.predefine_attributes[id] = data;
        return data;
    }

    addSpell(id, item_type){
        let data = new SpellDatabase(id, item_type);
        this.SendDatabase.magic[id] = data;
        return data;
    }

    send(){
        // console.warn(JSON.stringify(this.SendDatabase))

        system.runTimeout(()=>{
            for(let split_data of JSON.stringify(this.SendDatabase).match(/.{1,254}/g)){
                dimension.runCommand("scriptevent amw_load_database:" + this.id + " " + split_data);
            }
        })
    }

    static getPlayerMagicAttributes(player, type = "none"){
        if(PlayerMagicAttributes[player.id] == undefined) PlayerMagicAttributes[player.id] = {
            soul_capacity: 50,
            fire_magic: 0,
            water_magic: 0,
            nature_magic: 0,
            ice_magic: 0,
            void_magic: 0,
            dark_magic: 0,
            light_magic: 0,
            wind_magic: 0,
            thunder_magic: 0
        }
        if(type == "none"){
            return PlayerMagicAttributes[player.id];
        }else{
            return PlayerMagicAttributes[player.id][type];
        }
    }

    static setSpellCooldown(player, spell_identifier, duration){
        player.runCommand("scriptevent amw:cooldown " + spell_identifier + " " + (system.currentTick + duration));
    }

    static spellCastHandler(identifier, callback){
        SpellCastFunction[identifier] = callback;
    }
}