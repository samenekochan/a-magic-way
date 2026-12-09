import { world, system, BlockComponentTypes } from "@minecraft/server";

let registered_loot = [];

export class LootInjector {
    static registerLoot(path) {
        registered_loot.push(path);
    }
}

function randomizeContainer(container){
    let size = container.size;
    for(let i = 0; i < size; i++){
        container.swapItems(i, Math.min(Math.round(Math.random() * size), size-1), container);
        i =  Math.min(i + Math.round(Math.random() * 2), size);
    }
}

function injectLoot(source, container){
    let dimension = source.dimension;
    let location = source.location;

    let rand = (registered_loot.length - 1) * Math.random();
    let selected_loot = registered_loot[Math.round(rand)];
    dimension.runCommand("loot insert " + location.x + " " + location.y + " " + location.z + " loot \"" + selected_loot + "\"");

    system.run(()=>{
        randomizeContainer(container);
    });
}

var register_container = {}

world.beforeEvents.playerInteractWithBlock.subscribe(s =>{
    delete register_container[s.player.id];
    if(Math.random() < 0.85 && s.block != undefined && registered_loot.length > 0){
        let container = s.block.getComponent(BlockComponentTypes.Inventory);
        if(container != undefined){
            container = container.container;
            register_container[s.player.id] = container.size - container.emptySlotsCount;
            system.runTimeout(()=>{
                delete register_container[s.player.id];
            }, 2);
        }
    }
})

world.afterEvents.playerInteractWithBlock.subscribe(s =>{
    if(register_container[s.player.id] == undefined || register_container[s.player.id] != 0){
        delete register_container[s.player.id];
        return;
    }
    if(s.block != undefined){
        let container = s.block.getComponent(BlockComponentTypes.Inventory);
        if(container != undefined){
            container = container.container;
            if(container.size - container.emptySlotsCount != 0){
                injectLoot(s.block, container);
            }
        }
    }
})