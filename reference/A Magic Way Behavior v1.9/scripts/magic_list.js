import * as magicFunction from "./magic_function";

/*
type: 
    creation,
    restoration,
    conjuration,
    destruction,
    transmutation,
    manipulation

elements:
    nature,
    fire, 
    void, 
    dark,
    water,
    thunder,
    wind,
    light,
    ice

grade:
0    basic,
1    intermediate,
2    advance,
3    expert,
4    master

ganti:
    alternate damage (cooldown)
*/


const magic_data = {
    "none": {
        name: "None",
        path: "textures/ui/magic_list/none",
        cast_duration: 0,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 0
    },
    "soul_devour": {
        name: "Soul Devour",
        path: "textures/ui/magic_list/soul_devour",
        attribute: [ "transmutation", "destruction", "dark" ],
        grade: "expert",
        type: "curse",
        cast_duration: 37,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 72,
        function: magicFunction.createSourceDummy,
        modifier: {
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.createParticle,
                            modifier: {
                                particle: "magic:area_circle",
                                offset: {
                                    x: 0,
                                    y: 0.01,
                                    z: 0
                                },
                                data: [
                                    {
                                        name: "data",
                                        data: {
                                            x: 10,
                                            y: 10,
                                            z: 30
                                        }
                                    },
                                    {
                                        name: "data_2",
                                        data: {
                                            x: 0,
                                            y: 0,
                                            z: 0
                                        }
                                    },
                                    {
                                        name: "color",
                                        data: {
                                            red: 0.33,
                                            green: 0.27,
                                            blue: 0.39,
                                            alpha: 0.5
                                        }
                                    }
                                ]
                            }
                        },
                        {
                            id: magicFunction.createParticle,
                            modifier: {
                                particle: "magic:area_circle_blend",
                                offset: {
                                    x: 0,
                                    y: 0.01,
                                    z: 0
                                },
                                data: [
                                    {
                                        name: "data",
                                        data: {
                                            x: 10,
                                            y: 10,
                                            z: 30
                                        }
                                    },
                                    {
                                        name: "color",
                                        data: {
                                            red: 0.3,
                                            green: 0.24,
                                            blue: 0.37,
                                            alpha: 0.5
                                        }
                                    }
                                ]
                            }
                        },
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 200,
                                delay: 2,
                                enable_cooldown: true,
                                can_cancel: false,
                                force_slot: false,
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 10,
                                        families: [ "mob" ],
                                        exclude_families: [ "undead", "inanimate" ],
                                        impact: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.damageToSource,
                                                        modifier: {
                                                            strength: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "dark_magic",
                                                                        multiply: 0.2,
                                                                        additive: 0.2
                                                                    }
                                                                ]
                                                            }
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.ramdomChanceSpell,
                                                        modifier: {
                                                            chance: 0.3,
                                                            spell: {
                                                                id: magicFunction.sourceTest,
                                                                modifier: {
                                                                    health: {
                                                                        operator: "<",
                                                                        value: 1
                                                                    },
                                                                    spell: {
                                                                        id: magicFunction.castMultipleSpell,
                                                                        modifier: {
                                                                            spell: [
                                                                                {
                                                                                    id: magicFunction.summonAtLocation,
                                                                                    modifier: {
                                                                                        type: "amw:soul_fragment"
                                                                                    }
                                                                                },
                                                                                {
                                                                                    id: magicFunction.damageToSource,
                                                                                    modifier: {
                                                                                        strength: 2
                                                                                    }
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Creates a magical zone that consumes the life force of animals transforming them into soul fragments upon death"
    },
    "thunder_step": {
        name: "Thunder Step",
        path: "textures/ui/magic_list/thunder_step",
        attribute: [ "transmutation", "thunder" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 13,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 32,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "thunder_step_effect",
                        restart_cluster: true,
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "thunder_magic",
                                    multiply: 20,
                                    additive: 205
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.burstCast,
                    modifier: {
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "thunder_magic",
                                    multiply: 20,
                                    additive: 200
                                }
                            ]
                        },
                        enable_cooldown: true,
                        force_slot: false,
                        spell: {
                            id: magicFunction.sourceTest,
                            modifier: {
                                single_scan: {
                                    cluster_name: "thunder_step_effect"
                                },
                                is_jumping: true,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.castAtActor,
                                                modifier: {
                                                    spell: {
                                                        id: magicFunction.sequenceCast,
                                                        modifier: {
                                                            spell: [
                                                                {
                                                                    id: magicFunction.addSingleScan,
                                                                    modifier: {
                                                                        cluster_name: "thunder_step_effect",
                                                                        duration: 10
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.summonAtLocation,
                                                                    modifier: {
                                                                        type: "amw:solid_entity<h1>",
                                                                        despawn: 25,
                                                                        offset: { x: 0, y: -1, z: 0},
                                                                        // spell: {
                                                                        //     id: magicFunction.setScale,
                                                                        //     modifier: {
                                                                        //         scale: 0.15
                                                                        //     }
                                                                        // }
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    }  
                                                }
                                            },
                                            {
                                                id: magicFunction.castSpellAtView,
                                                modifier: {
                                                    range: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "thunder_magic",
                                                                multiply: 8,
                                                                additive: 24
                                                            }
                                                        ]
                                                    },
                                                    impact: {
                                                        id: magicFunction.sequenceCast,
                                                        modifier: {
                                                            spell: [
                                                                {
                                                                    id: magicFunction.teleport,
                                                                    modifier: {
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.createParticle,
                                                                    modifier: {
                                                                        particle: "magic:thunder_effect",
                                                                        offset: {
                                                                            x: 0,
                                                                            y: 1,
                                                                            z: 0
                                                                        }
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Grants the caster the ability to teleport to a visible location in a burst of lightning"
    },
    "blazing_trail": {
        name: "Blazing Trail",
        path: "textures/ui/magic_list/blazing_trail",
        attribute: [ "transmutation", "fire" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 20,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 22,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "blazing_trail_toggle",
                        restart_cluster: true,
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "fire_magic",
                                    multiply: 40,
                                    additive: 400
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.burstCast,
                    modifier: {
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "fire_magic",
                                    multiply: 40,
                                    additive: 400
                                }
                            ]
                        },
                        enable_cooldown: true,
                        spell: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.sourceTest,
                                        modifier: {
                                            single_scan: {
                                                exclude: {
                                                    name: [ "blazing_trail_toggle" ]
                                                }
                                            },
                                            spell: {
                                                id: magicFunction.castMultipleSpell,
                                                modifier: {
                                                    spell: [
                                                        {
                                                            id: magicFunction.createParticle,
                                                            modifier: {
                                                                particle: "magic:blazing_trail"
                                                            }
                                                        },
                                                        {
                                                            id: magicFunction.setKnockbackToTarget,
                                                            modifier: {
                                                                target: "view",
                                                                strength: 0.8,
                                                                multiplier: { x: 1, y: 0.3, z: 1 }
                                                            }
                                                        },
                                                        {
                                                            id: magicFunction.distanceTarget,
                                                            modifier: {
                                                                distance: 3,
                                                                impact: {
                                                                    id: magicFunction.setFire,
                                                                    modifier: {
                                                                        strength: {
                                                                            magic_attributes: [
                                                                                {
                                                                                    magic_type: "fire_magic",
                                                                                    multiply: 1,
                                                                                    additive: 1
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    ]
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.sourceTest,
                                        modifier: {
                                            single_scan: {
                                                include: {
                                                    name: [ "blazing_trail_toggle" ]
                                                }
                                            },
                                            is_on_ground: false,
                                            spell: {
                                                id: magicFunction.castMultipleSpell,
                                                modifier: {
                                                    spell: [
                                                        {
                                                            id: magicFunction.setKnockbackToTarget,
                                                            modifier: {
                                                                target: "self",
                                                                strength: 0.0
                                                            }
                                                        }
                                                    ]
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.sourceTest,
                                        modifier: {
                                            is_pressing_jumping: true,
                                            single_scan: {
                                                exclude: {
                                                    name: [ "blazing_trail_toggle" ]
                                                }
                                            },
                                            spell: {
                                                id: magicFunction.castMultipleSpell,
                                                modifier: {
                                                    spell: [
                                                        {
                                                            id: magicFunction.removeSingleScan,
                                                            modifier: {
                                                                cluster_name: "blazing_trail_toggle"
                                                            }
                                                        },
                                                        {
                                                            id: magicFunction.skipCast,
                                                            modifier: {}
                                                        }
                                                    ]
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.sourceTest,
                                        modifier: {
                                            is_pressing_jumping: true,
                                            single_scan: {
                                                include: {
                                                    name: [ "blazing_trail_toggle" ]
                                                }
                                            },
                                            spell: {
                                                id: magicFunction.addSingleScan,
                                                modifier: {
                                                    cluster_name: "blazing_trail_toggle"
                                                }
                                            }
                                        }
                                    }
                                ]
                            }
                        }
                    }
                }
            ]
        },
        description: "Allows the caster to toggle flight leaving a trail of fire that damages nearby entities"
    },
    "dirt_wall": {
        name: "Dirt Wall",
        path: "textures/ui/magic_list/dirt_wall",
        attribute: [ "creation", "nature" ],
        grade: "basic",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 12,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 16,
            impact: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.summonAtFloor,
                            modifier: {
                                type: "amw:dirt_wall",
                                despawn: 200,
                                copy_rotation: true,
                                spell: {
                                    id: magicFunction.castMultipleLocation,
                                    modifier: {
                                        formation: [
                                            [ "X", "X", "X", "X", "X" ]
                                        ],
                                        gap: 0.6,
                                        ancor: [ 3, 1 ],
                                        offset: { x: 0, y: 0, z: 0 },
                                        focus: "self",
                                        impact: {
                                            id: magicFunction.summonAtLocation,
                                            modifier: {
                                                type: "amw:solid_entity<h3>",
                                                despawn: 200,
                                                // spell: {
                                                //     id: magicFunction.setScale,
                                                //     modifier: {
                                                //         scale: 0.15
                                                //     }
                                                // }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.setCameraShake,
                            modifier: {
                                radius: 10,
                                duration: 20,
                                strength: 0.05
                            }
                        }
                    ]
                }
            }
        },
        description: "Conjures a solid wall of earth at the targeted point"
    },
    "absolute_area": {
        name: "Absolute Area",
        path: "textures/ui/magic_list/absolute_area",
        attribute: [ "transmutation", "light" ],
        grade: "advance",
        type: "action",
        cast_duration: 28,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 34,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "absolute_area",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: 40,
                                    additive: 350
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.absoluteArea,
                    modifier: {
                        size: {
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: 1,
                                    additive: 8
                                }
                            ]
                        },
                        height: {
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: 0.5,
                                    additive: 6
                                }
                            ]
                        },
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: 2,
                                    additive: 15
                                }
                            ]
                        }
                    }
                }
            ]
        },
        description: "Establishes a zone of pure magic that forcefully repels all entities outward from its center"
    },
    "fire_obelisk": {
        name: "Fire Obelisk",
        path: "textures/ui/magic_list/fire_obelisk",
        attribute: [ "creation", "fire" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 16,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 32,
            impact: {
                id: magicFunction.summonAtFloor,
                modifier: {
                    type: "amw:fire_obelisk",
                    despawn:  {
                        magic_attributes: [
                            {
                                magic_type: "fire_magic",
                                multiply: 20,
                                additive: 200
                            }
                        ]
                    },
                    round_location: true,
                    spell: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.summonAtLocation,
                                    modifier: {
                                        type: "amw:solid_entity<h2>",
                                        despawn:  {
                                            magic_attributes: [
                                                {
                                                    magic_type: "fire_magic",
                                                    multiply: 20,
                                                    additive: 200
                                                }
                                            ]
                                        }
                                    }
                                },
                                {
                                    id: magicFunction.burstCast,
                                    modifier: {
                                        duration:  {
                                            magic_attributes: [
                                                {
                                                    magic_type: "fire_magic",
                                                    multiply: 20,
                                                    additive: 199
                                                }
                                            ]
                                        },
                                        delay: 20,
                                        spell: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.iterationCast,
                                                        modifier: {
                                                            iteration: 3,
                                                            spell: {
                                                                id: magicFunction.createParticle,
                                                                modifier: {
                                                                    particle: "magic:fire_spread_magic_effect",
                                                                    offset: { x: 0, y: 1.5, z: 0 }
                                                                }
                                                            }
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: 6,
                                                            impact: {
                                                                id: magicFunction.setFire,
                                                                modifier: {
                                                                    strength: {
                                                                        magic_attributes: [
                                                                            {
                                                                                magic_type: "fire_magic",
                                                                                multiply: 1,
                                                                                additive: 1
                                                                            }
                                                                        ]
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Summons a pillar of fire at the target location which continuously damages creatures in its vicinity"
    },
    "fire_obelisk_area": {
        name: "Fire Obelisk Area",
        path: "textures/ui/magic_list/fire_obelisk_area",
        attribute: [ "creation", "fire" ],
        grade: "advance",
        type: "create",
        cast_duration: 20,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 22,
        function: magicFunction.castMultipleLocation,
        modifier: {
            formation: [
                [ "X", "O", "X" ],
                [ "O", "O", "O" ],
                [ "X", "O", "X" ]
            ],
            gap: 5,
            ancor: [ 2, 2 ],
            focus: { x: 0, y: 0, z: 0 },
            offset: { x: 0, y: 5, z: 0 },
            impact: {
                id: magicFunction.summonAtFloor,
                modifier: {
                    type: "amw:fire_obelisk",
                    despawn:  {
                        magic_attributes: [
                            {
                                magic_type: "fire_magic",
                                multiply: 20,
                                additive: 200
                            }
                        ]
                    },
                    round_location: true,
                    spell: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.summonAtLocation,
                                    modifier: {
                                        type: "amw:solid_entity<h2>",
                                        despawn:  {
                                            magic_attributes: [
                                                {
                                                    magic_type: "fire_magic",
                                                    multiply: 20,
                                                    additive: 200
                                                }
                                            ]
                                        }
                                    }
                                },
                                {
                                    id: magicFunction.burstCast,
                                    modifier: {
                                        duration:  {
                                            magic_attributes: [
                                                {
                                                    magic_type: "fire_magic",
                                                    multiply: 20,
                                                    additive: 199
                                                }
                                            ]
                                        },
                                        delay: 20,
                                        spell: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.iterationCast,
                                                        modifier: {
                                                            iteration: 3,
                                                            spell: {
                                                                id: magicFunction.createParticle,
                                                                modifier: {
                                                                    particle: "magic:fire_spread_magic_effect",
                                                                    offset: { x: 0, y: 1.5, z: 0 }
                                                                }
                                                            }
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: 6,
                                                            impact: {
                                                                id: magicFunction.setFire,
                                                                modifier: {
                                                                    strength: {
                                                                        magic_attributes: [
                                                                            {
                                                                                magic_type: "fire_magic",
                                                                                multiply: 1,
                                                                                additive: 1
                                                                            }
                                                                        ]
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Summons four fiery obelisks around the caster each damaging entities that approach them"
    },
    "decoy_obelisk": {
        name: "Decoy Obelisk",
        path: "textures/ui/magic_list/decoy_obelisk",
        attribute: [ "creation", "dark" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 18,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 18,
            impact: {
                id: magicFunction.decoyObelisk,
                modifier: {
                }
            }
        },
        description: "Creates a decoy obelisk that attracts enemies and shocks those who come near it"
    },
    "levitate": {
        name: "Levitate",
        path: "textures/ui/magic_list/levitate",
        attribute: [ "conjuration", "wind" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 20,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 12,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:magic_orb<wind_orb>",
            power: 0.4,
            duration: 40,
            particles: "minecraft:explosion_manual",
            impact: {
                id: magicFunction.distanceTarget,
                modifier: {
                    distance: 5,
                    impact: {
                        id: magicFunction.levitate,
                        modifier: {
                            duration: 100,
                            height: {
                                magic_attributes: [
                                    {
                                        magic_type: "wind_magic",
                                        multiply: 0.5,
                                        additive: 1
                                    }
                                ]
                            }
                        }
                    }

                }
            }
        },
        description: "Conjures a magical sphere that causes targeted entities to float helplessly"
    },
    "water_fountain": {
        name: "Water Fountain",
        path: "textures/ui/magic_list/water_fountain",
        attribute: [ "transmutation", "water" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 16,
            set_to_floor: true,
            impact: {
                id: magicFunction.burstCast,
                modifier: {
                    duration: 200,
                    enable_cooldown: false,
                    spell: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.createParticle,
                                    modifier: {
                                        particle: "magic:water_fountain",
                                        data: [
                                            {
                                                name: "modifier",
                                                data: {
                                                    x: 10,
                                                    y: 2,
                                                    z: 10
                                                }
                                            }
                                        ]
                                    }
                                },
                                {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: {
                                            x: 3,
                                            y: 7,
                                            z: 3
                                        },
                                        offset: {
                                            x: 0,
                                            y: 4,
                                            z: 0
                                        },
                                        include_actor: true,
                                        impact: {
                                            id: magicFunction.floating,
                                            modifier: {
                                                strength: 0.7,
                                                height: 10
                                            }
                                        }
                    
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Creates an upward jet of water that lifts nearby entities into the air"
    },
    "aero_walk": {
        name: "Aero Walk",
        path: "textures/ui/magic_list/aero_walk",
        attribute: [ "conjuration", "wind" ],
        grade: "advance",
        type: "action",
        cast_duration: 8,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 24,
        function: magicFunction.burstCast,
        modifier: {
            duration: 800,
            enable_cooldown: true,
            force_slot: false,
            spell: {
                id: magicFunction.castMultipleLocation,
                modifier: {
                    formation: [
                        [ "X", "X", "X"],
                        [ "X", "X", "X"],
                        [ "X", "X", "X"]
                    ],
                    gap: 0.5,
                    ancor: [ 2, 2 ],
                    offset: { x: 0, y: -0.4999999, z: 0 },
                    focus: "self",
                    impact: {
                        id: magicFunction.summonAtLocation,
                        modifier: {
                            type: "amw:solid_entity<h0.5>",
                            despawn: 2,
                            round_y: true
                        }
                    }
                }
            }
        },
        description: "Grants the caster the ability to walk on air as if it were solid ground"
    },
    "explosion": {
        name: "Explosion",
        path: "textures/ui/magic_list/explosion",
        attribute: [ "destruction", "fire" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 20,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 13,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:magic_orb<fire_orb>",
            particles: "magic:fireball_effect",
            power: {
                magic_attributes: [
                    {
                        magic_type: "fire_magic",
                        multiply: 0.1,
                        additive: 0.3
                    }
                ]
            },
            duration: 80,
            impact: {
                id: magicFunction.explosion,
                modifier: {
                    radius: {
                        magic_attributes: [
                            {
                                magic_type: "fire_magic",
                                multiply: 0.3,
                                additive: 0.3
                            }
                        ]
                    }
                }
            }
        },
        description: "Conjures an unstable orb of magic that detonates upon impact with a target"
    },
    "devine_judgement": {
        name: "Devine Judgement",
        path: "textures/ui/magic_list/devine_judgement",
        attribute: [ "transmutation", "light" ],
        grade: "advance",
        type: "create",
        cast_duration: 28,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 24,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "devine_judgement",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: -60,
                                    additive: 2400
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.createSourceDummy,
                    modifier: {
                        spell: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.createParticle,
                                        modifier: {
                                            particle: "magic:area_circle",
                                            offset: {
                                                x: 0,
                                                y: 0.01,
                                                z: 0
                                            },
                                            data: [
                                                {
                                                    name: "data",
                                                    data: {
                                                        x: 16,
                                                        y: 25,
                                                        z: 31
                                                    }
                                                },
                                                {
                                                    name: "data_2",
                                                    data: {
                                                        x: 0,
                                                        y: 0,
                                                        z: 0
                                                    }
                                                },
                                                {
                                                    name: "color",
                                                    data: {
                                                        red: 0.9,
                                                        green: 0.84,
                                                        blue: 0.04,
                                                        alpha: 0.45
                                                    }
                                                }
                                            ]
                                        }
                                    },
                                    {
                                        id: magicFunction.burstCast,
                                        modifier: {
                                            delay: 50,
                                            duration: 500,
                                            enable_cooldown: false,
                                            force_slot: false,
                                            can_cancel: false,
                                            spell: {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: 16,
                                                    single_scan: true,
                                                    exclude_families: [ "inanimate" ],
                                                    impact: {
                                                        id: magicFunction.castMultipleLocation,
                                                        modifier: {
                                                            formation: [
                                                                [ "X" ]
                                                            ],
                                                            gap: 1,
                                                            ancor: [ 1, 1 ],
                                                            focus: { x: 0, y: -1, z: 0 },
                                                            offset: { x: 0, y: 32, z: 0 },
                                                            impact: {
                                                                id: magicFunction.castSpellAtView,
                                                                modifier: {
                                                                    range: 32,
                                                                    impact: {
                                                                        id: magicFunction.sequenceCast,
                                                                        modifier: {
                                                                            delay: 7,
                                                                            spell: [
                                                                                {
                                                                                    id: magicFunction.createCircleBlastFromSource,
                                                                                    modifier: {
                                                                                        r: 1,
                                                                                        g: 0.9,
                                                                                        b: 0.1,
                                                                                        a: 0.25,
                                                                                        size: 3,
                                                                                        duration: 0.9,
                                                                                        offset: {x: 0, y: 0.2, z: 0}
                                                                                    }
                                                                                },
                                                                                {
                                                                                    id: magicFunction.burstCast,
                                                                                    modifier: {
                                                                                        duration: 5,
                                                                                        spell: {
                                                                                            id: magicFunction.lightBeam,
                                                                                            modifier: {
                                                                                                strength: {
                                                                                                    magic_attributes: [
                                                                                                        {
                                                                                                            magic_type: "light_magic",
                                                                                                            multiply: 1,
                                                                                                            additive: 2
                                                                                                        }
                                                                                                    ]
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                },
                                                                                {
                                                                                    id: magicFunction.explosion,
                                                                                    modifier: {
                                                                                        radius: 4,
                                                                                        break: true,
                                                                                        underwater: false
                                                                                    }
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                ]
                            }
                        }
                    }
                }
            ]
        },
        description: "Summons a zone of purifying light that scorches entities within it with divine energy"
    },
    "sonic_boom": {
        name: "Sonic Boom",
        path: "textures/ui/magic_list/sonic_boom",
        attribute: [ "transmutation", "void", "dark" ],
        grade: "advance",
        type: "create",
        cast_duration: 48,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 34,
        function: magicFunction.sonicBoom,
        modifier: {
            strength: {
                magic_attributes: [
                    {
                        magic_type: "void_magic",
                        multiply: 3,
                        additive: 8
                    },
                    {
                        magic_type: "dark_magic",
                        multiply: 3,
                        additive: 0
                    }
                ]
            },
            length: 8
        },
        description: "Replicates the concussive sonic attack of the Warden damaging and repelling targets"
    },
    "mutation_vines": {
        name: "Mutation Vines",
        path: "textures/ui/magic_list/mutation_vines",
        attribute: [ "transmutation", "nature" ],
        grade: "intermediate",
        type: "curse",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 21,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 32,
            impact: {
                id: magicFunction.summonAtFloor,
                modifier: {
                    type: "amw:mutation_vines",
                    despawn: 100,
                    spell: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.createParticle,
                                    modifier: {
                                        particle: "magic:area_circle",
                                        offset: {
                                            x: 0,
                                            y: 0.01,
                                            z: 0
                                        },
                                        data: [
                                            {
                                                name: "data",
                                                data: {
                                                    x: 4,
                                                    y: 5,
                                                    z: 15
                                                }
                                            },
                                            {
                                                name: "data_2",
                                                data: {
                                                    x: 1,
                                                    y: 0,
                                                    z: 0
                                                }
                                            },
                                            {
                                                name: "color",
                                                data: {
                                                    red: 0.49,
                                                    green: 0.91,
                                                    blue: 0.4,
                                                    alpha: 0.5
                                                }
                                            }
                                        ]
                                    }
                                },
                                {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 1.5,
                                        impact: {
                                            id: magicFunction.setAttributeTarget,
                                            modifier: {
                                                duration: 100,
                                                attributes: [
                                                    {
                                                        type: "minecraft:movement",
                                                        multiply: 0
                                                    }
                                                ],
                                                immobilize: true,
                                                prevent_jump: true,
                                                prevent_rotation: true
                                            }
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Conjures enchanted vines that erupt from the ground to entrap and immobilize a target"
    },
    "recall": {
        name: "Recall",
        path: "textures/ui/magic_list/recall",
        attribute: [ "conjuration", "void" ],
        grade: "advance",
        type: "action",
        cast_duration: 60,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 75,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "recall",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "void_magic",
                                    multiply: -100,
                                    additive: 2400,
                                    min: 600
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.sequenceCast,
                    modifier: {
                        delay: 7,
                        spell: [
                            {
                                id: magicFunction.createCircleBlastFromSource,
                                modifier: {
                                    r: 0.4,
                                    g: 0.26,
                                    b: 0.672,
                                    a: 0.7,
                                    size: 2,
                                    duration: 0.1,
                                    offset: {x: 0, y: 0.1, z: 0}
                                }
                            },
                            {
                                id: magicFunction.teleportToTarget,
                                modifier: {
                                    target: "spawn_point"
                                }
                            }
                        ]
                    }
                }
            ]
        },
        description: "Instantly teleports the caster back to their set spawn point"
    },
    "self_healing": {
        name: "Self Healing",
        path: "textures/ui/magic_list/heals",
        attribute: [ "restoration", "light" ],
        grade: "basic",
        type: "enchance",
        cast_duration: 45,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 25,
        function: magicFunction.healing,
        modifier: {
            strength: {
                magic_attributes: [
                    {
                        magic_type: "light_magic",
                        multiply: 1,
                        additive: 2
                    }
                ]
            }
        },
        description: "Channels magic to restore the caster's health and satiation"
    },
    "devine_healing": {
        name: "Devine Healing",
        path: "textures/ui/magic_list/devine_healing",
        attribute: [ "restoration", "light" ],
        grade: "advance",
        type: "enchance",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 25,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.createParticle,
                    modifier: {
                        particle: "magic:magic_swirl",
                        offset: {
                            x: 0,
                            y: 1,
                            z: 0
                        },
                        data: [
                            {
                                name: "modifier",
                                data: {
                                    x: 4,
                                    y: 0.5,
                                    z: 0
                                }
                            },
                            {
                                name: "color",
                                data: {
                                    red: 0.93,
                                    green: 0.86,
                                    blue: 0.12,
                                    alpha: 0.5
                                }
                            }
                        ]
                    }
                },
                {
                    id: magicFunction.distanceTarget,
                    modifier: {
                        distance: { x: 8, y: 4, z: 8 },
                        type: "minecraft:player",
                        include_actor: true,
                        include_source: true,
                        impact: {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 200,
                                delay: 5,
                                enable_cooldown: true,
                                spell: {
                                    id: magicFunction.healing,
                                    modifier: {
                                        strength: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "light_magic",
                                                    multiply: 0.2,
                                                    additive: 0.2
                                                }
                                            ]
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Emits a wave of healing energy that restores the health of all nearby players"
    },
    "aegis": {
        name: "Aegis",
        path: "textures/ui/magic_list/aegis",
        attribute: [ "restoration", "light" ],
        grade: "advance",
        type: "enchance",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 35,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "aegis",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: -10,
                                    additive: 400
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.summonAtLocation,
                    modifier: {
                        type: "amw:aegis_aura<set_charged>",
                        despawn: 400,
                        spell: {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 399,
                                spell: {
                                    id: magicFunction.teleportToTarget,
                                    modifier: {
                                        head_location: true,
                                        use_rotation: false
                                    }
                                }
                            }
                        }
                    }
                },
                {
                    id: magicFunction.burstCast,
                    modifier: {
                        duration: 400,
                        enable_cooldown: false,
                        force_slot: false,
                        can_cancel: false,
                        spell: {
                            id: magicFunction.setEffect,
                            modifier: {
                                effect: "resistance",
                                duration: 2,
                                amplifier: 255,
                                particle: false
                            }
                        }
                    }
                }
            ]
        },
        description: "Conjures a protective magical shield that orbits the caster blocking incoming attacks"
    },
    "magic_lasso": {
        name: "Magic Lasso",
        path: "textures/ui/magic_list/magic_lasso",
        attribute: [ "conjuration", "nature" ],
        grade: "advance",
        type: "action",
        cast_duration: 30,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 23,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:magic_orb<nature_orb>",
            power: 0.6,
            duration: 40,
            impact: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.createParticle,
                            modifier: {
                                particle: "magic:magic_swirl",
                                offset: {
                                    x: 0,
                                    y: 1,
                                    z: 0
                                },
                                data: [
                                    {
                                        name: "modifier",
                                        data: {
                                            x: 4,
                                            y: 0.4,
                                            z: 0
                                        }
                                    },
                                    {
                                        name: "color",
                                        data: {
                                            red: 0.49,
                                            green: 0.91,
                                            blue: 0.4,
                                            alpha: 1.0
                                        }
                                    }
                                ]
                            }
                        },
                        {
                            id: magicFunction.distanceTarget,
                            modifier: {
                                distance: 4,
                                include_source: true,
                                impact: {
                                    id: magicFunction.burstCast,
                                    modifier: {
                                        duration: 400,
                                        spell: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.createLineSpellActorToSource,
                                                        modifier: {
                                                            r: 0.49,
                                                            g: 0.91,
                                                            b: 0.4,
                                                            start: "self",
                                                            end: "actor"
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.setKnockbackToTarget,
                                                        modifier: {
                                                            target: "actor",
                                                            deadzone: 8,
                                                            offset: {
                                                                x: 0,
                                                                y: 2,
                                                                z: 0
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Launches a magical lasso that pulls the struck target towards the caster"
    },
    "magnetism": {
        name: "Magnetism",
        path: "textures/ui/magic_list/magnetism",
        attribute: [ "conjuration", "thunder" ],
        grade: "advance",
        type: "action",
        cast_duration: 30,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 23,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:magic_orb<thunder_orb>",
            power: 0.9,
            duration: 30,
            impact: {
                id: magicFunction.distanceTarget,
                modifier: {
                    distance: 2,
                    single_scan: true,
                    impact: {
                        id: magicFunction.burstCast,
                        modifier: {
                            duration: 200,
                            spell: {
                                id: magicFunction.distanceTarget,
                                modifier: {
                                    distance: 12,
                                    impact:  {
                                        id: magicFunction.setKnockbackToTarget,
                                        modifier: {
                                            target: "source",
                                            deadzone: 2,
                                            offset: {
                                                x: 0,
                                                y: 1,
                                                z: 0
                                            },
                                            strength: {
                                                magic_attributes: [
                                                    {
                                                        magic_type: "thunder_magic",
                                                        multiply: 0.2,
                                                        additive: 0.2
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Fires an orb that upon striking a target creates a powerful magnetic pull dragging nearby entities towards the impact point"
    },
    "soul_detection": {
        name: "Soul Detection",
        path: "textures/ui/magic_list/soul_detection",
        attribute: [ "conjuration", "nature" ],
        grade: "advance",
        type: "enchance",
        cast_duration: 30,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 23,
        function: magicFunction.distanceTarget,
        modifier: {
            distance: 64,
            exclude_families: [ "inanimate" ],
            impact: {
                id: magicFunction.summonAtLocation,
                modifier: {
                    type: "amw:soul_viewer",
                    despawn: 400,
                    spell: {
                        id: magicFunction.burstCast,
                        modifier: {
                            duration: 399,
                            spell: {
                                id: magicFunction.castMultipleSpell,
                                modifier: {
                                    spell: [
                                        {
                                            id: magicFunction.playAnimation,
                                            modifier: {
                                                animation: "animation.general.invisible_root",
                                                show_to: "except_actor"
                                            }
                                        },
                                        {
                                            id: magicFunction.teleportToTarget,
                                            modifier: {
                                                head_location: true
                                            }
                                        }
                                    ]
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Reveals the spiritual essence of all living entities making their souls visible to the caster"
    },
    "book_of_healing": {
        name: "Book Of Healing",
        path: "textures/ui/magic_list/book_of_healing",
        attribute: [ "restoration", "light" ],
        grade: "advance",
        type: "enchance",
        cast_duration: 33,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 21,
        function: magicFunction.burstCast,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "light_magic",
                        multiply: 50,
                        additive: 400
                    }
                ]
            },
            delay: 2,
            enable_cooldown: true,
            force_slot: false,
            spell: {
                id: magicFunction.distanceTarget,
                modifier: {
                    distance: {
                        magic_attributes: [
                            {
                                magic_type: "light_magic",
                                multiply: 1,
                                additive: 7
                            }
                        ]
                    },
                    exclude_families: [ "monster", "inamimate" ],
                    impact: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.healing,
                                    modifier: {
                                        strength: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "light_magic",
                                                    multiply: 0.1,
                                                    additive: 0.1
                                                }
                                            ]
                                        }
                                    }
                                },
                                {
                                    id: magicFunction.createLineSpellActorToSource,
                                    modifier: {
                                        r: 0.08,
                                        g: 0.72,
                                        b: 0.55,
                                        duration: 2,
                                        start: "self",
                                        end: "actor"
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Channels restorative magic to heal all players and friendly animals in the vicinity"
    },
    "blood_drain": {
        name: "Blood Drain",
        path: "textures/ui/magic_list/blood_drain",
        attribute: [ "restoration", "dark" ],
        grade: "advance",
        type: "enchance",
        cast_duration: 23,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 21,
        function: magicFunction.burstCast,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "dark_magic",
                        multiply: 30,
                        additive: 150
                    }
                ]
            },
            enable_cooldown: true,
            use_animation: false,
            spell: {
                id: magicFunction.sourceTest,
                modifier: {
                    health: {
                        in_percent: true,
                        operator: "<",
                        value: 99
                    },
                    spell: {
                        id: magicFunction.castSpellAtView,
                        modifier: {
                            range: 13,
                            impact: {
                                id: magicFunction.distanceTarget,
                                modifier: {
                                    distance: 4,
                                    exclude_families: [ "inamimate", "undead" ],
                                    impact: {
                                        id: magicFunction.castMultipleSpell,
                                        modifier: {
                                            spell: [
                                                {
                                                    id: magicFunction.healing,
                                                    modifier: {
                                                        strength: -0.05
                                                    }
                                                },
                                                {
                                                    id: magicFunction.createLineSpellActorToSource,
                                                    modifier: {
                                                        r: 0.58,
                                                        g: 0.08,
                                                        b: 0.0,
                                                        start: "self",
                                                        end: "actor"
                                                    }
                                                },
                                                {
                                                    id: magicFunction.castAtActor,
                                                    modifier: {
                                                       spell: {
                                                            id: magicFunction.castMultipleSpell,
                                                            modifier: {
                                                                spell: [
                                                                    {
                                                                        id: magicFunction.healing,
                                                                        modifier: {
                                                                            strength: 0.025
                                                                        }
                                                                    },
                                                                    {
                                                                        id: magicFunction.playAnimation,
                                                                        modifier: {
                                                                            animation: "animation.item_hand.rising",
                                                                            controller: "pulling_controller"
                                                                        }
                                                                    }
                                                                ]
                                                            }
                                                       }
                                                    }
                                                }
                                            ]
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Siphons the health from a target entity transferring it to the caster"
    },
    "thundering": {
        name: "Thundering",
        path: "textures/ui/magic_list/thundering",
        attribute: [ "transmutation", "thunder" ],
        grade: "basic",
        type: "create",
        cast_duration: 13,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 15,
        function: magicFunction.burstCast,
        modifier: {
            duration: 300,
            delay: 7,
            enable_cooldown: true,
            spell: {
                id: magicFunction.distanceTarget,
                modifier: {
                    single_scan: true,
                    distance: 7,
                    exclude_families: [ "inanimate" ],
                    impact: {
                        id: magicFunction.sequenceCast,
                        modifier: {
                            delay: 5,
                            spell: [
                                {
                                    id: magicFunction.thunderStreak,
                                    modifier: {
                                        strength: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "thunder_magic",
                                                    multiply: 1,
                                                    additive: 2
                                                }
                                            ]
                                        }
                                    }
                                },
                                {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        single_scan: true,
                                        distance: 7,
                                        exclude_families: [ "inanimate" ],
                                        impact: {
                                            id: magicFunction.thunderStreak,
                                            modifier: {
                                                strength: {
                                                    magic_attributes: [
                                                        {
                                                            magic_type: "thunder_magic",
                                                            multiply: 0.5,
                                                            additive: 1
                                                        }
                                                    ]
                                                }
                                            }
                                        }
                                    }
                                }
                            ]
                        }
                    },
                    empty_spell: {
                        id: magicFunction.castRandomRotatedSpell,
                        modifier: {
                            strength: 0.8,
                            head_location: true,
                            spell: {
                                id: magicFunction.castSpellInlineView,
                                modifier: {
                                    distance: 3,
                                    deadzone: 2,
                                    gap: 3,
                                    spell: {
                                        id: magicFunction.thunderStreak,
                                        modifier: {
                                            strength: {
                                                magic_attributes: [
                                                    {
                                                        magic_type: "thunder_magic",
                                                        multiply: 0.5,
                                                        additive: 1
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Summons a localized thunderstorm around the caster for a brief duration"
    },
    "cumulonimbus": {
        name: "Cumulonimbus",
        path: "textures/ui/magic_list/cumulonimbus",
        attribute: [ "transmutation", "thunder" ],
        grade: "expert",
        type: "create",
        cast_duration: 43,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 55,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 128,
            create_new_source: true,
            impact: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.addVolume,
                            modifier: {
                                type: "amw:fog_rain",
                                size: 25,
                                duration: 600
                            }
                        },
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 600,
                                delay: 30,
                                enable_cooldown: true,
                                force_slot: false,
                                can_cancel: false,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.createParticle,
                                                modifier: {
                                                    offset: { x: 0, y: 24, z: 0 },
                                                    particle: "magic:cumulonimbus_area"
                                                }
                                            },
                                            {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    single_scan: true,
                                                    distance: 24,
                                                    exclude_families: [ "inanimate" ],
                                                    impact: {
                                                        id: magicFunction.sequenceCast,
                                                        modifier: {
                                                            delay: 5,
                                                            spell: [
                                                                {
                                                                    id: magicFunction.lightning,
                                                                    modifier: {
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.distanceTarget,
                                                                    modifier: {
                                                                        distance: 6,
                                                                        exclude_families: [ "inanimate" ],
                                                                        impact: {
                                                                            id: magicFunction.thunderStreak,
                                                                            modifier: {
                                                                                strength: {
                                                                                    magic_attributes: [
                                                                                        {
                                                                                            magic_type: "thunder_magic",
                                                                                            multiply: 1,
                                                                                            additive: 1
                                                                                        }
                                                                                    ]
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Conjures a dark thundercloud that strikes lightning bolts down below"
    },
    "turn_undead": {
        name: "Turn Undead",
        path: "textures/ui/magic_list/turn_undead",
        attribute: [ "destruction", "light" ],
        grade: "advance",
        type: "curse",
        cast_duration: 33,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 21,
        function: magicFunction.createSourceDummy,
        modifier: {
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.createParticle,
                            modifier: {
                                particle: "magic:area_circle",
                                offset: {
                                    x: 0,
                                    y: 0.01,
                                    z: 0
                                },
                                data: [
                                    {
                                        name: "data",
                                        data: {
                                            x: 10,
                                            y: 60,
                                            z: 30
                                        }
                                    },
                                    {
                                        name: "data_2",
                                        data: {
                                            x: 0,
                                            y: 0,
                                            z: 0
                                        }
                                    },
                                    {
                                        name: "color",
                                        data: {
                                            red: 0.8,
                                            green: 0.96,
                                            blue: 1.0,
                                            alpha: 0.5
                                        }
                                    }
                                ]
                            }
                        },
                        {
                            id: magicFunction.createParticle,
                            modifier: {
                                particle: "magic:area_circle_blend",
                                offset: {
                                    x: 0,
                                    y: 0.01,
                                    z: 0
                                },
                                data: [
                                    {
                                        name: "data",
                                        data: {
                                            x: 10,
                                            y: 60,
                                            z: 30
                                        }
                                    },
                                    {
                                        name: "color",
                                        data: {
                                            red: 0.5,
                                            green: 0.86,
                                            blue: 1.0,
                                            alpha: 0.5
                                        }
                                    }
                                ]
                            }
                        },
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 1200,
                                delay: 5,
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 10,
                                        families: [ "undead" ],
                                        impact: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.damageToSource,
                                                        modifier: {
                                                            strength: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "thunder_magic",
                                                                        multiply: 0.2,
                                                                        additive: 0.1
                                                                    }
                                                                ]
                                                            }
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.sourceTest,
                                                        modifier: {
                                                            health: {
                                                                operator: "<",
                                                                value: 10
                                                            },
                                                            spell: {
                                                                id: magicFunction.sequenceCast,
                                                                modifier: {
                                                                    spell: [
                                                                        {
                                                                            id: magicFunction.createBoxParticleFromSource,
                                                                            modifier: {
                                                                                size: 1,
                                                                                duration: 10,
                                                                                height: 4,
                                                                                r: 0.8,
                                                                                g: 0.96,
                                                                                b: 1.0,
                                                                                a: 0.5
                                                                            }
                                                                        },
                                                                        {
                                                                            id: magicFunction.instantKill,
                                                                            modifier: {
                                                                            }
                                                                        },
                                                                        {
                                                                            id: magicFunction.createBoxParticleFromSource,
                                                                            modifier: {
                                                                                size: 0.9,
                                                                                duration: 12,
                                                                                height: 3,
                                                                                r: 0.8,
                                                                                g: 0.96,
                                                                                b: 1.0,
                                                                                a: 0.4
                                                                            }
                                                                        },
                                                                        {
                                                                            id: magicFunction.createBoxParticleFromSource,
                                                                            modifier: {
                                                                                size: 0.8,
                                                                                duration: 14,
                                                                                height: 2,
                                                                                r: 0.8,
                                                                                g: 0.96,
                                                                                b: 1.0,
                                                                                a: 0.2
                                                                            }
                                                                        },
                                                                        {
                                                                            id: magicFunction.createBoxParticleFromSource,
                                                                            modifier: {
                                                                                size: 0.7,
                                                                                duration: 16,
                                                                                height: 1,
                                                                                r: 0.8,
                                                                                g: 0.96,
                                                                                b: 1.0,
                                                                                a: 0.1
                                                                            }
                                                                        }
                                                                    ]
                                                                }
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Creates a holy area that instantly destroys any undead creature with less than 10 health points"
    },
    "magic_shield": {
        name: "Magic Shield",
        path: "textures/ui/magic_list/magic_shield",
        attribute: [ "creation", "light" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 31,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 28,
        function: magicFunction.castMultipleLocation,
        modifier: {
            formation: [
                [ "O", "X", "X", "X", "O" ],
                [ "X", "O", "O", "O", "X" ],
                [ "O", "O", "O", "O", "O" ],
                [ "O", "O", "O", "O", "O" ],
                [ "O", "O", "O", "O", "O" ]
            ],
            gap: 0.75,
            ancor: [ 3, 5 ],
            focus: { x: 0, y: 0, z: 0 },
            offset: { x: 0, y: 1, z: 0 },
            impact: {
                id: magicFunction.summonAtFloor,
                modifier: {
                    type: "amw:reflect_projectile_entity<h2>",
                    despawn: 400,
                    offset: { x: 0, y: 0, z: 0 },
                    copy_rotation: false,
                    spell: {
                        id: magicFunction.summonAtLocation,
                        modifier: {
                            type: "amw:solid_entity<h2>",
                            despawn: 400,
                            spell: {
                                id: magicFunction.castMultipleSpell,
                                modifier: {
                                    spell: [
                                        {
                                            id: magicFunction.createBoxParticleFromSource,
                                            modifier: {
                                                size: 1,
                                                duration: 400,
                                                height: 2,
                                                r: 0.3,
                                                g: 0.4,
                                                b: 0.5,
                                                a: 0.3
                                            }
                                        },
                                        {
                                            id: magicFunction.createBoxParticleFromSource,
                                            modifier: {
                                                size: 1.1,
                                                duration: 400,
                                                height: 0.5,
                                                r: 0.8,
                                                g: 0.85,
                                                b: 0.9,
                                                a: 0.3
                                            }
                                        },
                                        {
                                            id: magicFunction.createBoxParticleFromSource,
                                            modifier: {
                                                size: 1.1,
                                                duration: 400,
                                                height: 0,
                                                offset: { x: 0, y: 2, z: 0 },
                                                r: 0.8,
                                                g: 0.85,
                                                b: 0.9,
                                                a: 0.3
                                            }
                                        }
                                    ]
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Manifests a stationary translucent barrier of magic in front of the caster to block projectiles and attacks"
    },
    "area_heals": {
        name: "Area Heals",
        path: "textures/ui/magic_list/area_heals",
        attribute: [ "restoration", "light" ],
        grade: "intermediate",
        type: "enchance",
        cast_duration: 27,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 18,
        function: magicFunction.createSourceDummy,
        modifier: {
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 200,
                                delay: 4,
                                enable_cooldown: false,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.createParticle,
                                                modifier: {
                                                    particle: "magic:potion_effect",
                                                    data: [
                                                        {
                                                            name: "size_density_and_duration",
                                                            data: {
                                                                x: 5,
                                                                y: 40,
                                                                z: 1
                                                            }
                                                        },
                                                        {
                                                            name: "color",
                                                            data: {
                                                                red: 0.43,
                                                                green: 1,
                                                                blue: 0.73,
                                                                alpha: 1.0
                                                            }
                                                        }
                                                    ]
                                                }
                                            },
                                            {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: {x: 8, y: 8, z: 8},
                                                    include_actor: true,
                                                    include_source: true,
                                                    exclude_families: [ "monster" ],
                                                    impact: {
                                                        id: magicFunction.healing,
                                                        modifier: {
                                                            strength: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "light_magic",
                                                                        multiply: 0.3,
                                                                        additive: 0.3
                                                                    }
                                                                ]
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 8,
                                duration: 200,
                                height: 1,
                                r: 0.43,
                                g: 1,
                                b: 0.73,
                                a: 0.25
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 0.6,
                                duration: 200,
                                height: 0.5,
                                r: 0.43,
                                g: 1,
                                b: 0.73,
                                a: 0.25
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 0.35,
                                duration: 200,
                                height: 2.5,
                                r: 0.43,
                                g: 1,
                                b: 0.73,
                                a: 0.5
                            }
                        }
                    ]
                }
            }
        },
        description: "Creates a lingering zone of positive energy that gradually heals entities within it"
    },
    "healing_totem": {
        name: "Healing Totem",
        path: "textures/ui/magic_list/healing_totem",
        attribute: [ "restoration", "light", "nature", "creation" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 47,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 28,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 32,
            create_new_source: true,
            impact: {
                id: magicFunction.summonAtFloor,
                modifier: {
                    type: "amw:healing_totem",
                    despawn: {
                        magic_attributes: [
                            {
                                magic_type: "nature_magic",
                                multiply: 40,
                                additive: 200
                            }
                        ]
                    },
                    spell: {
                        id: magicFunction.sequenceCast,
                        modifier: {
                            delay: 1,
                            spell: [
                                {
                                    id: magicFunction.burstCast,
                                    modifier: {
                                        duration: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "nature_magic",
                                                    multiply: 40,
                                                    additive: 200
                                                }
                                            ]
                                        },
                                        delay: 5,
                                        enable_cooldown: false,
                                        spell: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.createParticle,
                                                        modifier: {
                                                            particle: "magic:potion_effect",
                                                            data: [
                                                                {
                                                                    name: "size_density_and_duration",
                                                                    data: {
                                                                        x: 5,
                                                                        y: 25,
                                                                        z: 1
                                                                    }
                                                                },
                                                                {
                                                                    name: "color",
                                                                    data: {
                                                                        red: 0.43,
                                                                        green: 1,
                                                                        blue: 0.73,
                                                                        alpha: 1.0
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: {x: 8, y: 8, z: 8},
                                                            include_actor: true,
                                                            include_source: true,
                                                            exclude_families: [ "monster" ],
                                                            impact: {
                                                                id: magicFunction.healing,
                                                                modifier: {
                                                                    strength: {
                                                                        magic_attributes: [
                                                                            {
                                                                                magic_type: "light_magic",
                                                                                multiply: 0.1,
                                                                                additive: 0.1
                                                                            }
                                                                        ]
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                },
                                {
                                    id: magicFunction.playAnimation,
                                    modifier: {
                                        animation: "animation.general.summoned",
                                        controller: "body_controller"
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Summons a totem that pulses with healing energy restoring health to nearby entities over time"
    },
    "lava_land": {
        name: "Lava Land",
        path: "textures/ui/magic_list/lava_land",
        attribute: [ "transmutation", "fire" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 55,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 35,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 96,
            set_to_floor: true,
            impact: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "fire_magic",
                                            multiply: 10,
                                            additive: 150
                                        }
                                    ]
                                },
                                delay: 4,
                                enable_cooldown: false,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: {
                                                        x: 6, y: 6, z: 6
                                                    },
                                                    offset: {
                                                        x: 0, y: 3, z: 0
                                                    },
                                                    impact: {
                                                        id: magicFunction.setFire,
                                                        modifier: {
                                                            strength: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "fire_magic",
                                                                        multiply: 1,
                                                                        additive: 1
                                                                    }
                                                                ]
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                            {
                                                id: magicFunction.createParticle,
                                                modifier: {
                                                    particle: "magic:fire_land_circle",
                                                    data: [
                                                        {
                                                            name: "scale",
                                                            data: 4
                                                        }
                                                    ]
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 0.5,
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "fire_magic",
                                            multiply: 10,
                                            additive: 150
                                        }
                                    ]
                                },
                                height: 8,
                                r: 0.97,
                                g: 0.98,
                                b: 0.89,
                                a: 0.55
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 1,
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "fire_magic",
                                            multiply: 10,
                                            additive: 150
                                        }
                                    ]
                                },
                                height: 5,
                                r: 0.97,
                                g: 0.68,
                                b: 0.19,
                                a: 0.3
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 2,
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "fire_magic",
                                            multiply: 10,
                                            additive: 150
                                        }
                                    ]
                                },
                                height: 4,
                                r: 0.97,
                                g: 0.88,
                                b: 0.19,
                                a: 0.3
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 4,
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "fire_magic",
                                            multiply: 10,
                                            additive: 150
                                        }
                                    ]
                                },
                                height: 3,
                                r: 0.97,
                                g: 0.68,
                                b: 0.19,
                                a: 0.3
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 6,
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "fire_magic",
                                            multiply: 10,
                                            additive: 150
                                        }
                                    ]
                                },
                                height: 2,
                                r: 0.97,
                                g: 0.38,
                                b: 0.01,
                                a: 0.3
                            }
                        }
                    ]
                }
            }
        },
        description: "Transforms the targeted area into a temporary arena of searing lava burning all within"
    },
    "purify": {
        name: "Purify",
        path: "textures/ui/magic_list/purify",
        attribute: [ "restoration", "light" ],
        grade: "intermediate",
        type: "enchance",
        cast_duration: 45,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 20,
        function: magicFunction.purify,
        modifier: {
        },
        description: "Cleanses the caster of all negative status effects and potion debuffs"
    },
    "self_rewind": {
        name: "Self Rewind",
        path: "textures/ui/magic_list/self_rewind",
        attribute: [ "restoration", "dark", "void" ],
        grade: "expert",
        type: "action",
        cast_duration: 7,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 50,
        function: magicFunction.burstCast,
        modifier: {
            duration: 200,
            delay: 0,
            enable_cooldown: true,
            spell: {
                id: magicFunction.rewind,
                modifier: {
                }
            },
            stop_spell: {
                id: magicFunction.stopRewind,
                modifier: {
                }
            }
        },
        description: "Reverses time for the caster returning them to their position and state from up to 10 seconds ago"
    },
    "flight": {
        name: "Flight",
        path: "textures/ui/magic_list/flight",
        attribute: [ "conjuration", "wind" ],
        grade: "expert",
        type: "action",
        cast_duration: 75,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 45,
        function: magicFunction.flight,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "wind_magic",
                        multiply: 40,
                        additive: 300
                    }
                ]
            }
        },
        description: "Grants the caster the temporary ability to fly freely through the air"
    },
    "astral_mount": {
        name: "Astral Mount",
        path: "textures/ui/magic_list/astral_mount",
        attribute: [ "conjuration", "light" ],
        grade: "advance",
        type: "summon",
        cast_duration: 28,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 27,
        function: magicFunction.addMount,
        modifier: {
            type: "amw:astral_mount"
        },
        description: "Summons a spectral horse from the astral plane to serve as a temporary mount"
    },
    "blessing": {
        name: "Blessing",
        path: "textures/ui/magic_list/blessing",
        attribute: [ "restoration", "light" ],
        grade: "intermediate",
        type: "enchance",
        cast_duration: 40,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 15,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "blessing",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: -60,
                                    additive: 1200
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.blessing,
                    modifier: {
                        strength: {
                            to_int: true,
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: 1,
                                    additive: 1,
                                }
                            ]
                        },
                        duration: 1200
                    }
                }
            ]
        },
        description: "Bestows a random beneficial status effect upon the caster for 60 seconds"
    },
    "burning_wall": {
        name: "Burning Wall",
        path: "textures/ui/magic_list/burning_wall",
        attribute: [ "transmutation", "fire" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 22,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 30,
        function: magicFunction.castWhenCharging,
        modifier: {
            action_type: "hold",
            duration: {
                magic_attributes: [
                    {
                        magic_type: "fire_magic",
                        multiply: 5,
                        additive: 10
                    }
                ]
            },
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.playAnimation,
                            modifier: {
                                animation: "animation.item_hand.center_pull",
                                controller: "pulling_controller"
                            }
                        },
                        {
                            id: magicFunction.castSpellAtView,
                            modifier: {
                                range: 16,
                                create_new_source: true,
                                set_to_floor: true,
                                impact: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.burstCast,
                                                modifier: {
                                                    duration: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "fire_magic",
                                                                multiply: 40,
                                                                additive: 200
                                                            }
                                                        ]
                                                    },
                                                    delay: 2,
                                                    enable_cooldown: false,
                                                    spell: {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: {
                                                                x: 1,
                                                                y: 4,
                                                                z: 1
                                                            },
                                                            offset: {
                                                                x: 0,
                                                                y: 2,
                                                                z: 0
                                                            },
                                                            include_actor: true,
                                                            exclude_families: "none",
                                                            impact: {
                                                                id: magicFunction.castMultipleSpell,
                                                                modifier: {
                                                                    spell: [
                                                                        {
                                                                            id: magicFunction.setKnockbackToTarget,
                                                                            modifier: {
                                                                                target: "source",
                                                                                inverse: true,
                                                                                strength: {
                                                                                    x: 0.5,
                                                                                    y: 0.01,
                                                                                    z: 0.5
                                                                                }
                                                                            }
                                                                        },
                                                                        {
                                                                            id: magicFunction.setFire,
                                                                            modifier: {
                                                                                strength: {
                                                                                    magic_attributes: [
                                                                                        {
                                                                                            magic_type: "fire_magic",
                                                                                            multiply: 1,
                                                                                            additive: 2
                                                                                        }
                                                                                    ]
                                                                                }
                                                                            }
                                                                        }
                                                                    ]
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 1.05,
                                                    duration: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "fire_magic",
                                                                multiply: 40,
                                                                additive: 200
                                                            }
                                                        ]
                                                    },
                                                    height: 3,
                                                    r: 0.76,
                                                    g: 0.31,
                                                    b: 0.08,
                                                    a: 0.4
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 1,
                                                    duration: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "fire_magic",
                                                                multiply: 40,
                                                                additive: 200
                                                            }
                                                        ]
                                                    },
                                                    height: 6,
                                                    r: 0.76,
                                                    g: 0.31,
                                                    b: 0.08,
                                                    a: 0.4
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.9,
                                                    duration: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "fire_magic",
                                                                multiply: 40,
                                                                additive: 200
                                                            }
                                                        ]
                                                    },
                                                    height: 1,
                                                    r: 1.0,
                                                    g: 0.9,
                                                    b: 0.8,
                                                    a: 0.4
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Conjures a towering wall of intense flames at the targeted location"
    },
    "devine_ascension": {
        name: "Devine Ascension",
        path: "textures/ui/magic_list/devine_ascension",
        attribute: [ "destruction", "transmutation", "light" ],
        grade: "master",
        type: "action",
        cast_duration: 56,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 80,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "devine_ascension_control",
                        restart_cluster: true,
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: 70,
                                    additive: 100
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castWhenCharging,
                    modifier: {
                        action_type: "hold",
                        ticking_duration: true,
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: 70,
                                    additive: 90
                                }
                            ]
                        },
                        spell: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.playAnimation,
                                        modifier: {
                                            animation: "animation.humanoid.magic.flight",
                                            controller: "pulling_body_controller",
                                            stop_state: "!query.is_using_item",
                                            blend: 0.1
                                        }
                                    },
                                    {
                                        id: magicFunction.setKnockbackToTarget,
                                        modifier: {
                                            target: "view",
                                            remove_fall_damage: true,
                                            strength: {
                                                magic_attributes: [
                                                    {
                                                        magic_type: "light_magic",
                                                        multiply: 0.3,
                                                        additive: 0.2
                                                    }
                                                ]
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.addSingleScan,
                                        modifier: {
                                            cluster_name: "devine_ascension_control",
                                            duration: 5
                                        }
                                    },
                                    {
                                        id: magicFunction.sourceTest,
                                        modifier: {
                                            blocking: {
                                                operator: "<",
                                                value: 4
                                            },
                                            spell: {
                                                id: magicFunction.explosion,
                                                modifier: {
                                                    radius: 4,
                                                    break: true,
                                                    underwater: true
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.sourceTest,
                                        modifier: {
                                            velocity: {
                                                operator: "<",
                                                value: 0.05
                                            },
                                            spell: {
                                                id: magicFunction.explosion,
                                                modifier: {
                                                    radius: 4,
                                                    break: true,
                                                    underwater: true
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.sourceTest,
                                        modifier: {
                                            is_on_ground: true,
                                            spell: {
                                                id: magicFunction.explosion,
                                                modifier: {
                                                    radius: 4,
                                                    break: true,
                                                    underwater: true
                                                }
                                            }
                                        }
                                    }
                                ]
                            }
                        }
                    }
                },
                {
                    id: magicFunction.burstCast,
                    modifier: {
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: 70,
                                    additive: 90
                                }
                            ]
                        },
                        spell: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.createParticle,
                                        modifier: {
                                            particle: "magic:light_effect",
                                            offset: {
                                                x: 0,
                                                y: 1.5,
                                                z: 0
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.sourceTest,
                                        modifier: {
                                            is_sneaking: true,
                                            spell: {
                                                id: magicFunction.stopCast,
                                                modifier: {}
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.sourceTest,
                                        modifier: {
                                            single_scan:{
                                                cluster_name: "devine_ascension_control"
                                            },
                                            is_jumping: false,
                                            spell: {
                                                id: magicFunction.setKnockbackToTarget,
                                                modifier: {
                                                    remove_fall_damage: true,
                                                    target: "self",
                                                    offset: {
                                                        x: 0, 
                                                        y: 0.005, 
                                                        z: 0
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.sourceTest,
                                        modifier: {
                                            single_scan:{
                                                cluster_name: "devine_ascension_control"
                                            },
                                            is_jumping: true,
                                            spell: {
                                                id: magicFunction.setKnockbackToTarget,
                                                modifier: {
                                                    remove_fall_damage: true,
                                                    target: "self",
                                                    offset: {
                                                        x: 0, 
                                                        y: 0.5, 
                                                        z: 0
                                                    },
                                                    strength: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "light_magic",
                                                                multiply: 0.1,
                                                                additive: 0.1
                                                            }
                                                        ]
                                                    }
                                                }
                                            }
                                        }
                                    }
                                ]
                            }
                        },
                        stop_spell: {
                            id: magicFunction.castCooldown,
                            modifier: {
                                cooldown_spell: "devine_ascension",
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "light_magic",
                                            multiply: -180,
                                            additive: 2400
                                        }
                                    ]
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Empowers the caster with divine flight allowing them to phase through solid objects. Activate by interacting with the casting weapon"
    },
    "dragon_breath": {
        name: "Dragon Breath",
        path: "textures/ui/magic_list/dragon_breath",
        attribute: [ "transmutation", "nature", "void" ],
        grade: "advance",
        type: "action",
        cast_duration: 15,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 30,
        function: magicFunction.castWhenCharging,
        modifier: {
            action_type: "hold",
            duration: {
                magic_attributes: [
                    {
                        magic_type: "void_magic",
                        multiply: 20,
                        additive: 60
                    }
                ]
            },
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.playAnimation,
                            modifier: {
                                animation: "animation.item_hand.center_pull",
                                controller: "pulling_controller"
                            }
                        },
                        {
                            id: magicFunction.castRandomRotatedSpell,
                            modifier: {
                                strength: 0.1,
                                head_location: true,
                                spell: {
                                    id: magicFunction.castProjectile,
                                    modifier: {
                                        type: "amw:magic_orb_dummy",
                                        power: 1.4,
                                        despawn: 200,
                                        spell: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.changeProjectileComponents,
                                                        modifier: {
                                                            gravity: 0.1,
                                                            air_inertia: 0.8
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.burstCast,
                                                        modifier: {
                                                            duration: 20,
                                                            enable_cooldown: false,
                                                            spell: {
                                                                id: magicFunction.castRandomLocationSpell,
                                                                modifier: {
                                                                    size: { x: 1, y: 1, z: 1 },
                                                                    offset: { x: 0, y: 0, z: 0 },
                                                                    strength: 0.1,
                                                                    spell: {
                                                                        id: magicFunction.createParticle,
                                                                        modifier: {
                                                                            particle: "minecraft:dragon_breath_trail",
                                                                            data: []
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.projectileHitCast,
                                                        modifier: {
                                                            impact: {
                                                                id: magicFunction.createSourceDummy,
                                                                modifier: {
                                                                    spell: {
                                                                        id: magicFunction.castMultipleSpell,
                                                                        modifier: {
                                                                            spell: [
                                                                                {
                                                                                    id: magicFunction.burstCast,
                                                                                    modifier: {
                                                                                        duration: 60,
                                                                                        delay: 6,
                                                                                        enable_cooldown: false,
                                                                                        spell: {
                                                                                            id: magicFunction.distanceTarget,
                                                                                            modifier: {
                                                                                                distance: {
                                                                                                    x: 5,
                                                                                                    y: 3,
                                                                                                    z: 5
                                                                                                },
                                                                                                offset: {
                                                                                                    x: 0,
                                                                                                    y: 1.5,
                                                                                                    z: 0
                                                                                                },
                                                                                                include_actor: false,
                                                                                                impact: {
                                                                                                    id: magicFunction.damageToSource,
                                                                                                    modifier: {
                                                                                                        strength: {
                                                                                                            magic_attributes: [
                                                                                                                {
                                                                                                                    magic_type: "void_magic",
                                                                                                                    multiply: 0.1,
                                                                                                                    additive: 1
                                                                                                                },
                                                                                                                {
                                                                                                                    magic_type: "nature_magic",
                                                                                                                    multiply: 0.1,
                                                                                                                    additive: 0
                                                                                                                }
                                                                                                            ]
                                                                                                        }
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                },
                                                                                {
                                                                                    id: magicFunction.createParticle,
                                                                                    modifier: {
                                                                                        particle: "minecraft:dragon_breath_lingering",
                                                                                        offset: {
                                                                                            x: 0,
                                                                                            y: 0.1,
                                                                                            z: 0
                                                                                        },
                                                                                        data: [
                                                                                            {
                                                                                                name: "cloud_radius",
                                                                                                data: 5
                                                                                            },
                                                                                            {
                                                                                                name: "cloud_lifetime",
                                                                                                data: 1
                                                                                            },
                                                                                            {
                                                                                                name: "particle_multiplier",
                                                                                                data: 0.45
                                                                                            }
                                                                                        ]
                                                                                    }
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Replicates the destructive cone of fire breath employed by the Ender Dragon"
    },
    "fire_breath": {
        name: "Fire Breath",
        path: "textures/ui/magic_list/fire_breath",
        attribute: [ "transmutation", "fire" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 20,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 20,
        function: magicFunction.castWhenCharging,
        modifier: {
            action_type: "hold",
            duration: {
                magic_attributes: [
                    {
                        magic_type: "fire_magic",
                        multiply: 20,
                        additive: 60
                    }
                ]
            },
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.playAnimation,
                            modifier: {
                                animation: "animation.item_hand.center_pull",
                                controller: "pulling_controller"
                            }
                        },
                        {
                            id: magicFunction.fireBreath,
                            modifier: {
                                strength: 3
                            }
                        }
                    ]
                }
            }
        },
        description: "Allows the caster to exhale a stream of fire setting targets ablaze"
    },
    "machine_gun_arrow": {
        name: "Machine Gun Arrow",
        path: "textures/ui/magic_list/machine_gun_arrow",
        attribute: [ "creation", "manipulation", "nature" ],
        grade: "intermediate",
        type: "combat",
        cast_duration: 26,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 40,
        function: magicFunction.castWhenCharging,
        modifier: {
            action_type: "hold",
            duration: {
                magic_attributes: [
                    {
                        magic_type: "nature_magic",
                        multiply: 10,
                        additive: 30
                    }
                ]
            },
            spell:  {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.playAnimation,
                            modifier: {
                                animation: "animation.item_hand.center_pull",
                                controller: "pulling_controller"
                            }
                        },
                        {
                            id: magicFunction.castRandomRotatedSpell,
                            modifier: {
                                strength: 0.075,
                                head_location: true,
                                spell: {
                                    id: magicFunction.castProjectile,
                                    modifier: {
                                        type: "amw:magic_arrow",
                                        power: 1.4,
                                        despawn: 150
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Unleashes a rapid volley of magical arrows in the direction the caster is facing"
    },
    "air_vortex": {
        name: "Air Vortex",
        path: "textures/ui/magic_list/air_vortex",
        attribute: [ "transmutation", "wind" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 20,
        function: magicFunction.castWhenCharging,
        modifier: {
            action_type: "hold",
            duration: 100,
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.playAnimation,
                            modifier: {
                                animation: "animation.item_hand.center_pull",
                                controller: "pulling_controller"
                            }
                        },
                        {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.castSpellInlineView,
                                        modifier: {
                                            distance: 6,
                                            gap: 6,
                                            spell: {
                                                id: magicFunction.castMultipleSpell,
                                                modifier: {
                                                    spell: [
                                                        {
                                                            id: magicFunction.createParticle,
                                                            modifier: {
                                                                particle: "magic:wind_magic_effect",
                                                                offset: {
                                                                    x: 0,
                                                                    y: 0.1,
                                                                    z: 0
                                                                },
                                                                data: []
                                                            }
                                                        },
                                                        {
                                                            id: magicFunction.distanceTarget,
                                                            modifier: {
                                                                distance: 6,
                                                                impact: {
                                                                    id: magicFunction.setKnockbackToTarget,
                                                                    modifier: {
                                                                        target: "source",
                                                                        strength: 0.5,
                                                                        deadzone: 0.1
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    ]
                                                }
                                            }
                                        }
                                    }
                                ]
                            }
                        }
                    ]
                }
            },
            stop_spell: "spell_deactive",
            spell_deactive: {
                cast_after_used: true,
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.castSpellInlineView,
                            modifier: {
                                distance: 6,
                                gap: 6,
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 6,
                                        impact: {
                                            id: magicFunction.setKnockbackToTarget,
                                            modifier: {
                                                target: "actor",
                                                inverse: true,
                                                offset: {
                                                    x: 0,
                                                    y: 1.5,
                                                    z: 0
                                                },
                                                strength: {
                                                    magic_attributes: [
                                                        {
                                                            magic_type: "wind_magic",
                                                            multiply: 0.4,
                                                            additive: 0.75
                                                        }
                                                    ]
                                                },
                                                multiplier: {
                                                    x: 1,
                                                    y: 0.3,
                                                    z: 1
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.stopCast,
                            modifier: {}
                        }
                    ]
                }
            }
        },
        description: "Creates a swirling vortex of air in front of the caster. Holding interact pulls entities in; releasing it hurls them away"
    },
    "wind_barrier": {
        name: "Wind Barrier",
        path: "textures/ui/magic_list/wind_barrier",
        attribute: [ "transmutation", "wind" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 20,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 40,
        function: magicFunction.castSpellInlineDistance,
        modifier: {
            range: 32,
            length: 16,
            gap: 2,
            spell_from: {
                id: magicFunction.castCooldown,
                modifier: {
                    target: "actor",
                    cooldown_spell: "wind_barrier",
                    duration: {
                        magic_attributes: [
                            {
                                magic_type: "wind_magic",
                                multiply: 10,
                                additive: 200
                            }
                        ]
                    }
                }
            },
            spell: {
                id: magicFunction.castAtFloor,
                modifier: {
                    offset: {
                        x: 0,
                        y: 2,
                        z: 0
                    },
                    spell: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.burstCast,
                                    modifier: {
                                        duration: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "wind_magic",
                                                    multiply: 30,
                                                    additive: 200
                                                }
                                            ]
                                        },
                                        delay: 2,
                                        enable_cooldown: false,
                                        spell: {
                                            id: magicFunction.distanceTarget,
                                            modifier: {
                                                distance: {
                                                    x: 4,
                                                    y: 8,
                                                    z: 4
                                                },
                                                offset: {
                                                    x: 0,
                                                    y: 4,
                                                    z: 0
                                                },
                                                include_actor: true,
                                                exclude_families: "none",
                                                impact: {
                                                    id: magicFunction.setKnockbackToTarget,
                                                    modifier: {
                                                        target: "source",
                                                        inverse: true,
                                                        strength: {
                                                            x: 2,
                                                            y: 1,
                                                            z: 2
                                                        },
                                                        offset: {
                                                            x: 0,
                                                            y: -1,
                                                            z: 0
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                {
                                    id: magicFunction.createBoxParticleFromSource,
                                    modifier: {
                                        size: 1,
                                        duration: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "wind_magic",
                                                    multiply: 30,
                                                    additive: 200
                                                }
                                            ]
                                        },
                                        height: 8,
                                        r: 0.6,
                                        g: 1.0,
                                        b: 0.8,
                                        a: 0.3
                                    }
                                },
                                {
                                    id: magicFunction.createBoxParticleFromSource,
                                    modifier: {
                                        size: 2,
                                        duration: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "wind_magic",
                                                    multiply: 30,
                                                    additive: 200
                                                }
                                            ]
                                        },
                                        height: 6,
                                        r: 0.5,
                                        g: 0.91,
                                        b: 0.86,
                                        a: 0.2
                                    }
                                },
                                {
                                    id: magicFunction.createBoxParticleFromSource,
                                    modifier: {
                                        size: 4,
                                        duration: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "wind_magic",
                                                    multiply: 30,
                                                    additive: 200
                                                }
                                            ]
                                        },
                                        height: 3,
                                        r: 0.47,
                                        g: 0.88,
                                        b: 0.79,
                                        a: 0.1
                                    }
                                },
                                {
                                    id: magicFunction.createBoxParticleFromSource,
                                    modifier: {
                                        size: 6,
                                        duration: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "wind_magic",
                                                    multiply: 30,
                                                    additive: 200
                                                }
                                            ]
                                        },
                                        height: 2,
                                        r: 0.47,
                                        g: 0.88,
                                        b: 0.79,
                                        a: 0.1
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Conjures a barrier of forceful winds that knocks back any entities attempting to pass through it"
    },
    "invisible_bridge": {
        name: "Invisible Bridge",
        path: "textures/ui/magic_list/invisible_bridge",
        attribute: [ "transmutation", "void" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 60,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 60,
        function: magicFunction.castSpellInlineDistance,
        modifier: {
            range: 32,
            gap: 1,
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "X", "X", "X" ],
                                    [ "X", "X", "X" ],
                                    [ "X", "X", "X" ]
                                ],
                                gap: 1,
                                ancor: [ 2, 2 ],
                                focus: "view",
                                offset: { x: 0, y: 0, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtLocation,
                                    modifier: {
                                        type: "amw:solid_entity<h0.5>",
                                        despawn:  {
                                            magic_attributes: [
                                                {
                                                    magic_type: "void_magic",
                                                    multiply: 80,
                                                    additive: 880
                                                }
                                            ]
                                        }
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 3,
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "void_magic",
                                            multiply: 80,
                                            additive: 880
                                        }
                                    ]
                                },
                                height: 1.5,
                                r: 0.5,
                                g: 0.6,
                                b: 0.8,
                                a: 0.25
                            }
                        }
                    ]
                }
            },
            spell_from: {
                id: magicFunction.castCooldown,
                modifier: {
                    target: "actor",
                    cooldown_spell: "invisible_bridge",
                    duration: {
                        magic_attributes: [
                            {
                                magic_type: "void_magic",
                                multiply: 80,
                                additive: 800
                            }
                        ]
                    }
                }
            }
        },
        description: "Allows the caster to create a bridge of solidified invisible magic by drawing a line while holding the interact key"
    },
    "spider_climb": {
        name: "Spider Climb",
        path: "textures/ui/magic_list/spider_climb",
        attribute: [ "transmutation", "dark" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 8,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 13,
        function: magicFunction.burstCast,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "dark_magic",
                        multiply: 20,
                        additive: 250
                    }
                ]
            },
            delay: 0,
            enable_cooldown: true,
            force_slot: false,
            spell: {
                id: magicFunction.wallClimb,
                modifier: {
                }
            }
        },
        description: "Grants the caster the ability to cling to vertical surfaces like a spider for a short time"
    },
    "enchance_vegetation": {
        name: "Enchance Vegetation",
        path: "textures/ui/magic_list/enchance_vegetation",
        attribute: [ "transmutation", "nature" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 18,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 13,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.createParticle,
                    modifier: {
                        particle: "magic:area_circle",
                        offset: {
                            x: 0,
                            y: 0.1,
                            z: 0
                        },
                        data: [
                            {
                                name: "data",
                                data: {
                                    x: 5,
                                    y: 1,
                                    z: 14
                                }
                            },
                            {
                                name: "data_2",
                                data: {
                                    x: 1,
                                    y: 0,
                                    z: 0
                                }
                            },
                            {
                                name: "color",
                                data: {
                                    red: 0.2,
                                    green: 0.7,
                                    blue: 0.3,
                                    alpha: 0.8
                                }
                            }
                        ]
                    }
                },
                {
                    id: magicFunction.castMultipleLocation,
                    modifier: {
                        formation: [
                            [ "O", "X", "X", "X", "O" ],
                            [ "X", "X", "X", "X", "X" ],
                            [ "X", "X", "X", "X", "X" ],
                            [ "X", "X", "X", "X", "X" ],
                            [ "O", "X", "X", "X", "O" ]
                        ],
                        gap: 1,
                        ancor: [ 3, 3 ],
                        focus: "view",
                        offset: { x: 0, y: 3, z: 0 },
                        impact: {
                            id: magicFunction.summonAtFloor,
                            modifier: {
                                type: "amw:magic_execution_dummy<grows_crop>",
                                despawn: 5
                            }
                        }
                    }
                }
            ]
        },
        description: "Accelerates the growth and maturity of all nearby crops and vegetation"
    },
    "snowball_burst": {
        name: "Snowball Burst",
        path: "textures/ui/magic_list/snowball_burst",
        attribute: [ "transmutation", "ice" ],
        grade: "basic",
        type: "create",
        cast_duration: 8,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 13,
        function: magicFunction.castWhenCharging,
        modifier: {
            action_type: "hold",
            duration: {
                magic_attributes: [
                    {
                        magic_type: "ice_magic",
                        multiply: 7,
                        additive: 20
                    }
                ]
            },
            spell:  {
                id: magicFunction.castRandomRotatedSpell,
                modifier: {
                    strength: 0.05,
                    head_location: true,
                    spell: {
                        id: magicFunction.castProjectile,
                        modifier: {
                            type: "minecraft:snowball",
                            power: 1.8
                        }
                    }
                }
            }
        },
        description: "Conjures and launches a barrage of hardened magical snowballs"
    },
    "light_source": {
        name: "Light Source",
        path: "textures/ui/magic_list/light_source",
        attribute: [ "transmutation", "light", "nature" ],
        grade: "basic",
        type: "create",
        cast_duration: 8,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 13,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "light_source_control",
                        restart_cluster: true,
                        duration: 1200
                    }
                },
                {
                    id: magicFunction.summonAtLocation,
                    modifier: {
                        type: "amw:magic_light_source",
                        despawn: 1200,
                        spell: {
                            id: magicFunction.addSingleScanEntity,
                            modifier: {
                                cluster_name: "light_source_control",
                                duration: 1199
                            }
                        }
                    }
                },
                {
                    id: magicFunction.burstCast,
                    modifier: {
                        duration: 1199,
                        enable_cooldown: true,
                        force_slot: false,
                        spell: {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "X" ]
                                ],
                                gap: 2,
                                ancor: [ 1, 1 ],
                                focus: { x: 0, y: 1, z: 0 },
                                offset: { x: 1.5, y: 1.2, z: -1 },
                                impact: {
                                    id: magicFunction.castAtScanEntity,
                                    modifier: {
                                        cluster_name: "light_source_control",
                                        spell: {
                                            id: magicFunction.setKnockbackToTarget,
                                            modifier: {
                                                target: "source",
                                                strength: 0.5,
                                                deadzone: 0.2
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        stop_spell: {
                            id: magicFunction.castAtScanEntity,
                            modifier: {
                                cluster_name: "light_source_control",
                                spell: {
                                    id: magicFunction.despawnTarget,
                                    modifier: {}
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Conjures a floating source of light that follows the caster illuminating the area"
    },
    "illuminate": {
        name: "Illuminate",
        path: "textures/ui/magic_list/illuminate",
        attribute: [ "transmutation", "light", "nature" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 18,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 13,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "illuminate_control",
                        restart_cluster: true,
                        duration: 1200
                    }
                },
                {
                    id: magicFunction.summonAtLocation,
                    modifier: {
                        type: "amw:magic_light_source",
                        despawn: 1200,
                        spell: {
                            id: magicFunction.addSingleScanEntity,
                            modifier: {
                                cluster_name: "illuminate_control",
                                duration: 1199
                            }
                        }
                    }
                },
                {
                    id: magicFunction.castSpellAtView,
                    modifier: {
                        range: 32,
                        create_new_source: true,
                        impact: {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 1100,
                                enable_cooldown: false,
                                force_slot: false,
                                spell:  {
                                    id: magicFunction.castAtScanEntity,
                                    modifier: {
                                        cluster_name: "illuminate_control",
                                        spell: {
                                            id: magicFunction.setKnockbackToTarget,
                                            modifier: {
                                                target: "source",
                                                strength: 0.3
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
            ]
        },
        description: "Creates a stationary glowing orb of light at the targeted location"
    },
    // "swarm_of_bats": {
    //     name: "Swarm Of Bats",
    //     path: "textures/ui/magic_list/swarm_of_bats",
    //     attribute: [ "creation", "conjuration", "nature" ],
    //     grade: "intermediate",
    //     type: "summon",
    //     cast_duration: 18,
    //     soul_cost: 29,
    //     function: magicFunction.castMultipleSpell,
    //     modifier: {
    //         spell: [
    //             {
    //                 id: magicFunction.setupSingleScan,
    //                 modifier: {
    //                     cluster_name: "bubble_rush_effect",
    //                     duration: 360
    //                 }
    //             },
    //             {
    //                 id: magicFunction.burstCast,
    //                 modifier: {
    //                     duration: 90,
    //                     delay: 2,
    //                     enable_cooldown: true,
    //                     spell: {
    //                         id: magicFunction.castRandomRotatedSpell,
    //                         modifier: {
    //                             strength: 0.1,
    //                             head_location: true,
    //                             spell: {
    //                                 id: magicFunction.castSpellOrb,
    //                                 modifier: {
    //                                     type: "minecraft:bat",
    //                                     power: 1.6,
    //                                     duration: 40,
    //                                     create_new_source: true,
    //                                     particles: "minecraft:water_splash_particle_manual"
    //                                 }
    //                             }
    //                         }
    //                     }
    //                 }
    //             }
    //         ]
    //     },
    //     description: "Conjure a magic orb that will attach target with bubble."
    // },
    "bubble_rush": {
        name: "Bubble Rush",
        path: "textures/ui/magic_list/bubble_rush",
        attribute: [ "transmutation", "conjuration", "water" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 18,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 29,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "bubble_rush_effect",
                        duration: 360
                    }
                },
                {
                    id: magicFunction.burstCast,
                    modifier: {
                        duration: 90,
                        delay: 2,
                        enable_cooldown: true,
                        spell: {
                            id: magicFunction.castRandomRotatedSpell,
                            modifier: {
                                strength: 0.1,
                                head_location: true,
                                spell: {
                                    id: magicFunction.castSpellOrb,
                                    modifier: {
                                        type: "amw:magic_orb<water_orb>",
                                        power: 1.6,
                                        duration: 40,
                                        create_new_source: true,
                                        particles: "minecraft:water_splash_particle_manual",
                                        impact: {
                                            id: magicFunction.distanceTarget,
                                            modifier: {
                                                distance: 2,
                                                single_scan: true,
                                                exclude_families: [ "inanimate" ],
                                                impact: {
                                                    id: magicFunction.sourceTest,
                                                    modifier: {
                                                        single_scan: {
                                                            cluster_name: "bubble_rush_effect"
                                                        },
                                                        spell: {
                                                            id: magicFunction.castMultipleSpell,
                                                            modifier: {
                                                                spell: [
                                                                    {
                                                                        id: magicFunction.summonAtLocation,
                                                                        modifier: {
                                                                            type: "amw:bubble_trap<set_small>",
                                                                            despawn: 270,
                                                                            spell: {
                                                                                id: magicFunction.burstCast,
                                                                                modifier: {
                                                                                    duration: 269,
                                                                                    spell: {
                                                                                        id: magicFunction.teleportToTarget,
                                                                                        modifier: {
                                                                                            head_location: true
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    },
                                                                    {
                                                                        id: magicFunction.burstCast,
                                                                        modifier: {
                                                                            duration: 269,
                                                                            spell: {
                                                                                id: magicFunction.damageToSource,
                                                                                modifier: {
                                                                                    strength: 0.3
                                                                                }
                                                                            }
                                                                        }
                                                                    },
                                                                    {
                                                                        id: magicFunction.addSingleScan,
                                                                        modifier: {
                                                                            cluster_name: "bubble_rush_effect"
                                                                        }
                                                                    }
                                                                ]
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Shoots a bubble of magic that envelops the target trapping them within"
    },
    "throwing_ancor": {
        name: "Throwing Ancor",
        path: "textures/ui/magic_list/throwing_ancor",
        attribute: [ "transmutation", "creation", "nature" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 18,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 19,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:ancor",
            power: {
                magic_attributes: [
                    {
                        magic_type: "nature_magic",
                        multiply: 0.1,
                        additive: 0.4
                    }
                ]
            },
            duration: 50,
            ongoing: {
                id: magicFunction.distanceTarget,
                delay: 2,
                modifier: {
                    distance: 3,
                    impact: {
                        id: magicFunction.setKnockbackToTarget,
                        modifier: {
                            target: "source"
                        }
                    }
                }
            }
        },
        description: "Throws a spectral anchor that impacts with great force damaging and knocking back nearby entities"
    },
    "charged_ancor": {
        name: "Charged Ancor",
        path: "textures/ui/magic_list/charged_ancor",
        attribute: [ "transmutation", "creation", "nature", "thunder" ],
        grade: "advance",
        type: "create",
        cast_duration: 31,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 37,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "charged_ancor",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "thunder_magic",
                                    multiply: -10,
                                    additive: 350
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castSpellAtView,
                    modifier: {
                        range: 72,
                        create_new_source: true,
                        impact:  {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "X"]
                                ],
                                gap: 1,
                                ancor: [ 1, 1 ],
                                focus: { x: 0, y: -1, z: 0 },
                                offset: { x: 0, y: 32, z: 0 },
                                impact: {
                                    id: magicFunction.castSpellOrb,
                                    modifier: {
                                        type: "amw:ancor<set_charged>",
                                        power: 1.6,
                                        duration: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "thunder_magic",
                                                    multiply: 10,
                                                    additive: 350
                                                }
                                            ]
                                        },
                                        ongoing: {
                                            id: magicFunction.distanceTarget,
                                            delay: 10,
                                            modifier: {
                                                distance: 7,
                                                exclude_families: [ "inanimate" ],
                                                single_scan: true,
                                                impact: {
                                                    id: magicFunction.castMultipleSpell,
                                                    modifier: {
                                                        spell: [
                                                            {
                                                                id: magicFunction.thunderStreak,
                                                                modifier: {
                                                                    strength: {
                                                                        magic_attributes: [
                                                                            {
                                                                                magic_type: "thunder_magic",
                                                                                multiply: 1,
                                                                                additive: 2
                                                                            }
                                                                        ]
                                                                    },
                                                                    offset: { x: 0, y: 1.5, z: 0 }
                                                                }
                                                            },
                                                            {
                                                                id: magicFunction.distanceTarget,
                                                                delay: 10,
                                                                modifier: {
                                                                    distance: 5,
                                                                    exclude_families: [ "inanimate" ],
                                                                    single_scan: true,
                                                                    impact: {
                                                                        id: magicFunction.castMultipleSpell,
                                                                        modifier: {
                                                                            spell: [
                                                                                {
                                                                                    id: magicFunction.thunderStreak,
                                                                                    modifier: {
                                                                                        strength: {
                                                                                            magic_attributes: [
                                                                                                {
                                                                                                    magic_type: "thunder_magic",
                                                                                                    multiply: 0.45,
                                                                                                    additive: 0.5
                                                                                                }
                                                                                            ]
                                                                                        }
                                                                                    }
                                                                                },
                                                                                {
                                                                                    id: magicFunction.distanceTarget,
                                                                                    delay: 10,
                                                                                    modifier: {
                                                                                        distance: 3,
                                                                                        exclude_families: [ "inanimate" ],
                                                                                        single_scan: true,
                                                                                        impact: {
                                                                                            id: magicFunction.thunderStreak,
                                                                                            modifier: {
                                                                                                strength: {
                                                                                                    magic_attributes: [
                                                                                                        {
                                                                                                            magic_type: "thunder_magic",
                                                                                                            multiply: 0.5,
                                                                                                            additive: 1
                                                                                                        }
                                                                                                    ]
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        ]
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Places a charged anchor at the target location which periodically strikes the nearest entity with lightning"
    },
    "ice_branch": {
        name: "Ice Branch",
        path: "textures/ui/magic_list/ice_branch",
        attribute: [ "transmutation", "ice" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 18,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 35,
        function: magicFunction.castRotatedSpell,
        modifier: {
            count: 3,
            degree: 90,
            distance: 1.5,
            axis: "y",
            reset_axis: "x",
            spell: {
                id: magicFunction.castRandomRotatedSpell,
                modifier: {
                    strength: 0.15,
                    spell: {
                        id: magicFunction.castSpellOrb,
                        modifier: {
                            type: "amw:magic_orb_dummy",
                            power: 1.3,
                            duration: 10,
                            ongoing: {
                                delay: 2,
                                id: magicFunction.summonAtFloor,
                                modifier: {
                                    type: "amw:ice_spike",
                                    despawn: 60,
                                    spell: {
                                        id: magicFunction.distanceTarget,
                                        modifier: {
                                            distance: 3,
                                            exclude_families: [ "inanimate" ],
                                            impact: {
                                                id: magicFunction.setFreeze,
                                                modifier: {
                                                    type: "stunt",
                                                    duration: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "ice_magic",
                                                                multiply: 50,
                                                                additive: 120
                                                            }
                                                        ]
                                                    },
                                                    strength: {
                                                        to_int: true,
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "ice_magic",
                                                                multiply: 0.5,
                                                                additive: 0.1
                                                            }
                                                        ]
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Conjures a path of branching ice crystals along the ground"
    },
    "ice_shard": {
        name: "Ice Shard",
        path: "textures/ui/magic_list/ice_shard",
        attribute: [ "transmutation", "ice" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 33,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 13,
        function: magicFunction.castMultipleLocation,
        modifier: {
            formation: [
                [ "X"]
            ],
            gap: 1,
            ancor: [ 1, 1 ],
            focus: "view",
            offset: { x: 0, y: 16, z: 10 },
            impact: {
                id: magicFunction.castRotatedSpell,
                modifier: {
                    count: 3,
                    degree: 50,
                    distance: 1,
                    axis: "y",
                    spell: {
                        id: magicFunction.castSpellOrb,
                        modifier: {
                            type: "amw:ice_shard",
                            power: 1.8,
                            duration: 100,
                            impact: {
                                id: magicFunction.summonAtFloor,
                                modifier: {
                                    type: "amw:ice_spike<set_large>",
                                    despawn: 300,
                                    spell: {
                                        id: magicFunction.castMultipleSpell,
                                        modifier: {
                                            spell: [
                                                {
                                                    id: magicFunction.createParticle,
                                                    modifier: {
                                                        particle: "magic:area_circle_blend",
                                                        offset: {
                                                            x: 0,
                                                            y: 0.01,
                                                            z: 0
                                                        },
                                                        data: [
                                                            {
                                                                name: "data",
                                                                data: {
                                                                    x: 5,
                                                                    y: 15,
                                                                    z: 30
                                                                }
                                                            },
                                                            {
                                                                name: "color",
                                                                data: {
                                                                    red: 0.5,
                                                                    green: 0.86,
                                                                    blue: 1.0,
                                                                    alpha: 0.5
                                                                }
                                                            }
                                                        ]
                                                    }
                                                },
                                                {
                                                    id: magicFunction.burstCast,
                                                    modifier: {
                                                        duration: 300,
                                                        spell: {
                                                            id: magicFunction.distanceTarget,
                                                            modifier: {
                                                                distance: 5,
                                                                impact: {
                                                                    id: magicFunction.setFreeze,
                                                                    modifier: {
                                                                        type: "stunt",
                                                                        duration: 305,
                                                                        strength: {
                                                                            to_int: true,
                                                                            magic_attributes: [
                                                                                {
                                                                                    magic_type: "ice_magic",
                                                                                    multiply: 0.5,
                                                                                    additive: 0.1
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            ]
                                        }
                                    }
                                } 
                            }
                        }
                    }
                }
            }
        },
        description: "Conjures three large shards of ice that fly forward. Upon impact each shard creates an area that freezes entities"
    },
    "shepherd": {
        name: "Shepherd",
        path: "textures/ui/magic_list/shepherd",
        attribute: [ "conjuration", "nature", "dark" ],
        grade: "advance",
        type: "action",
        cast_duration: 33,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 23,
        function: magicFunction.burstCast,
        modifier: {
            duration: 800,
            enable_cooldown: true,
            spell: {
                id: magicFunction.castSpellAtView,
                modifier: {
                    range: 72,
                    create_new_source: true,
                    impact: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.createBoxParticleFromSource,
                                    modifier: {
                                        size: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "dark_magic",
                                                    multiply: 2,
                                                    additive: 20
                                                }
                                            ]
                                        },
                                        duration: 4,
                                        height: 2,
                                        r: 1,
                                        g: 1,
                                        b: 1,
                                        a: 0.25
                                    }
                                },
                                {
                                    id: magicFunction.createBoxParticleFromSource,
                                    modifier: {
                                        size: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "dark_magic",
                                                    multiply: 1,
                                                    additive: 10
                                                }
                                            ]
                                        },
                                        duration: 4,
                                        height: 2,
                                        r: 1,
                                        g: 1,
                                        b: 1,
                                        a: 0.15
                                    }
                                },
                                {
                                    id: magicFunction.createBoxParticleFromSource,
                                    modifier: {
                                        size: 1,
                                        duration: 4,
                                        height: 5,
                                        r: 1,
                                        g: 1,
                                        b: 1,
                                        a: 0.1
                                    }
                                },
                                {
                                    id: magicFunction.createBoxParticleFromSource,
                                    modifier: {
                                        size: 0.5,
                                        duration: 4,
                                        height: 16,
                                        r: 1,
                                        g: 1,
                                        b: 1,
                                        a: 0.15
                                    }
                                },
                                {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "dark_magic",
                                                    multiply: 1,
                                                    additive: 10
                                                }
                                            ]
                                        },
                                        exclude_families: [ "player", "monster", "inanimate" ],
                                        deadzone: 1,
                                        impact: {
                                            id: magicFunction.navigationToTarget,
                                            modifier: {
                                                offset: {
                                                    x: 0, 
                                                    y: 1, 
                                                    z: 0
                                                }
                                            }
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Creates a magical zone that attracts all nearby animals to a specific point for 40 seconds"
    },
    "undead_army": {
        name: "Undead Army",
        path: "textures/ui/magic_list/undead_army",
        attribute: [ "creation", "dark" ],
        grade: "advance",
        type: "summon",
        cast_duration: 39,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 100,
        function: magicFunction.sequenceCast,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "undead_army",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "dark_magic",
                                    multiply: -30,
                                    additive: 900
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castMultipleLocation,
                    modifier: {
                        formation: [
                            [ "O", "X", "O" ],
                            [ "O", "O", "O" ],
                            [ "X", "O", "X" ]
                        ],
                        gap: 2,
                        ancor: [ 2, 2 ],
                        focus: "self",
                        offset: { x: 0, y: 4, z: 0 },
                        impact: {
                            id: magicFunction.summonAtFloor,
                            modifier: {
                                type: "amw:magic_zombie",
                                despawn: 1200,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.setEquipment,
                                                modifier: {
                                                    equipment: [
                                                        {
                                                            slot: "head",
                                                            item: {
                                                                name: "minecraft:chainmail_helmet"
                                                            }
                                                        },
                                                        {
                                                            slot: "offhand",
                                                            item: {
                                                                name: "minecraft:shield"
                                                            }
                                                        },
                                                        {
                                                            slot: "mainhand",
                                                            item: {
                                                                name: "minecraft:wooden_sword"
                                                            }
                                                        }
                                                    ]
                                                }
                                            },
                                            {
                                                id: magicFunction.changeNameTag,
                                                modifier: {
                                                    name: "{NAME}'s Zombie"
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 1,
                                                    duration: 7,
                                                    height: 5,
                                                    r: 1,
                                                    g: 0.16,
                                                    b: 0.01,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.9,
                                                    duration: 8,
                                                    height: 5,
                                                    r: 1,
                                                    g: 0.16,
                                                    b: 0.01,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.7,
                                                    duration: 9,
                                                    height: 5,
                                                    r: 1,
                                                    g: 0.16,
                                                    b: 0.01,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.4,
                                                    duration: 10,
                                                    height: 5,
                                                    r: 1,
                                                    g: 0.16,
                                                    b: 0.01,
                                                    a: 1
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Summons a group of three zombies to fight for the caster"
    },
    "skull_army": {
        name: "Skull Army",
        path: "textures/ui/magic_list/skull_army",
        attribute: [ "creation", "dark" ],
        grade: "advance",
        type: "summon",
        cast_duration: 39,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 100,
        function: magicFunction.sequenceCast,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "skull_army",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "dark_magic",
                                    multiply: -30,
                                    additive: 900
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castMultipleLocation,
                    modifier: {
                        formation: [
                            [ "O", "X", "O" ],
                            [ "O", "O", "O" ],
                            [ "X", "O", "X" ]
                        ],
                        gap: 2,
                        ancor: [ 2, 2 ],
                        focus: "self",
                        offset: { x: 0, y: 4, z: 0 },
                        impact: {
                            id: magicFunction.summonAtFloor,
                            modifier: {
                                type: "amw:magic_skeleton",
                                despawn: 1200,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.setEquipment,
                                                modifier: {
                                                    equipment: [
                                                        {
                                                            slot: "head",
                                                            item: {
                                                                name: "minecraft:iron_helmet"
                                                            }
                                                        },
                                                        {
                                                            slot: "offhand",
                                                            item: {
                                                                name: "minecraft:shield"
                                                            }
                                                        },
                                                        {
                                                            slot: "mainhand",
                                                            item: {
                                                                name: "minecraft:stone_sword"
                                                            }
                                                        }
                                                    ]
                                                }
                                            },
                                            {
                                                id: magicFunction.changeNameTag,
                                                modifier: {
                                                    name: "{NAME}'s Skeleton"
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 1,
                                                    duration: 7,
                                                    height: 5,
                                                    r: 1,
                                                    g: 0.16,
                                                    b: 0.01,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.9,
                                                    duration: 8,
                                                    height: 5,
                                                    r: 1,
                                                    g: 0.16,
                                                    b: 0.01,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.7,
                                                    duration: 9,
                                                    height: 5,
                                                    r: 1,
                                                    g: 0.16,
                                                    b: 0.01,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.4,
                                                    duration: 10,
                                                    height: 5,
                                                    r: 1,
                                                    g: 0.16,
                                                    b: 0.01,
                                                    a: 1
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Summons a group of three skeletons to fight for the caster"
    },
    "vex_army": {
        name: "Vex Army",
        path: "textures/ui/magic_list/vex_army",
        attribute: [ "creation", "dark" ],
        grade: "advance",
        type: "summon",
        cast_duration: 39,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 70,
        function: magicFunction.sequenceCast,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "vex_army",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "dark_magic",
                                    multiply: -20,
                                    additive: 600
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castMultipleLocation,
                    modifier: {
                        formation: [
                            [ "O", "X", "O" ],
                            [ "O", "O", "O" ],
                            [ "X", "O", "X" ]
                        ],
                        gap: 2,
                        ancor: [ 2, 2 ],
                        focus: "self",
                        offset: { x: 0, y: 2, z: 0 },
                        impact: {
                            id: magicFunction.summonAtLocation,
                            modifier: {
                                type: "amw:magic_vex",
                                despawn: 1200,
                                spell: {
                                    id: magicFunction.changeNameTag,
                                    modifier: {
                                        name: "{NAME}'s Vex"
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Summons a group of three vexes to fight for the caster"
    },
    "dimensional_stash": {
        name: "Dimensional Stash",
        path: "textures/ui/magic_list/dimensional_stash",
        attribute: [ "creation", "void" ],
        grade: "master",
        type: "summon",
        cast_duration: 16,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 33,
        function: magicFunction.sequenceCast,
        modifier: {
            delay: 900,
            spell: [
                {
                    id: magicFunction.castMultipleSpell,
                    modifier: {
                        spell: [
                            {
                                id: magicFunction.setupSingleScan,
                                modifier: {
                                    cluster_name: "dimensional_stash_control",
                                    restart_cluster: true,
                                    duration: 1000
                                }
                            },
                            {
                                id: magicFunction.castCooldown,
                                modifier: {
                                    cooldown_spell: "dimensional_stash",
                                    duration: 1000
                                }
                            },
                            {
                                id: magicFunction.castSpellAtView,
                                modifier: {
                                    range: 5,
                                    create_new_source: true,
                                    impact: {
                                        id: magicFunction.castMultipleSpell,
                                        modifier: {
                                            spell: [
                                                {
                                                    id: magicFunction.createParticle,
                                                    modifier: {
                                                        particle: "magic:dimensional_stash",
                                                        data: [
                                                            {
                                                                name: "duration",
                                                                data: 45
                                                            }
                                                        ]
                                                    }
                                                },
                                                {
                                                    id: magicFunction.summonAtLocation,
                                                    modifier: {
                                                        type: "amw:dimensional_stash",
                                                        offset: {
                                                            x: 0,
                                                            y: -0.5,
                                                            z: 0
                                                        },
                                                        spell: {
                                                            id: magicFunction.castMultipleSpell,
                                                            modifier: {
                                                                spell: [
                                                                    {
                                                                        id: magicFunction.addSingleScanEntity,
                                                                        modifier: {
                                                                            cluster_name: "dimensional_stash_control"
                                                                        }
                                                                    },
                                                                    {
                                                                        id: magicFunction.changeNameTag,
                                                                        modifier: {
                                                                            name: "{NAME}'s Stash"
                                                                        }
                                                                    },
                                                                    {
                                                                        id: magicFunction.applyPrivateStashToInventory,
                                                                        modifier: {
                                                                            identifier: "DFZ"
                                                                        }
                                                                    }
                                                                ]
                                                            }
                                                        }
                                                    }
                                                }
                                            ]
                                        }
                                    }
                                }
                            }
                        ]
                    }
                },
                {
                    id: magicFunction.castAtScanEntity,
                    modifier: {
                        cluster_name: "dimensional_stash_control",
                        spell: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.savePrivateStash,
                                        modifier: {
                                            identifier: "DFZ"
                                        }
                                    },
                                    {
                                        id: magicFunction.despawnTarget,
                                        modifier: {
                                            target: "self"
                                        }
                                    }
                                ]
                            }
                        }
                    }
                }
                
            ]
        },
        description: "Opens a portal to a personal pocket dimension allowing access to the caster's inventory"
    },
    "bees_army": {
        name: "Bees Army",
        path: "textures/ui/magic_list/bees_army",
        attribute: [ "creation", "nature" ],
        grade: "intermediate",
        type: "summon",
        cast_duration: 36,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 33,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "bees_army",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "nature_magic",
                                    multiply: -10,
                                    additive: 350
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castMultipleLocation,
                    modifier: {
                        formation: [
                            [ "X", "X", "X" ],
                            [ "X", "O", "X" ],
                            [ "O", "O", "O" ]
                        ],
                        gap: 2,
                        ancor: [ 2, 2 ],
                        focus: "self",
                        offset: { x: 0, y: 1, z: 0 },
                        impact: {
                            id: magicFunction.summonAtLocation,
                            modifier: {
                                type: "amw:bees_army",
                                despawn: 450,
                                spell: {
                                    id: magicFunction.changeNameTag,
                                    modifier: {
                                        name: "{NAME}'s Bee"
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Summons a swarm of five bees to defend the caster and attack foes"
    },
    "zombie_servant": {
        name: "Zombie Servant",
        path: "textures/ui/magic_list/zombie_servant",
        attribute: [ "creation", "dark" ],
        grade: "advance",
        type: "summon",
        cast_duration: 39,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 70,
        function: magicFunction.sequenceCast,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "zombie_servant",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "dark_magic",
                                    multiply: -10,
                                    additive: 300
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castSpellAtView,
                    modifier: {
                        range: 16,
                        impact: {
                            id: magicFunction.summonAtFloor,
                            modifier: {
                                type: "amw:magic_zombie",
                                despawn: 6000,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.changeNameTag,
                                                modifier: {
                                                    name: "{NAME}'s Zombie"
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 1,
                                                    duration: 7,
                                                    height: 5,
                                                    r: 0.1,
                                                    g: 0.56,
                                                    b: 0.25,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.9,
                                                    duration: 8,
                                                    height: 5,
                                                    r: 0.1,
                                                    g: 0.56,
                                                    b: 0.25,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.7,
                                                    duration: 9,
                                                    height: 5,
                                                    r: 0.1,
                                                    g: 0.56,
                                                    b: 0.25,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.4,
                                                    duration: 10,
                                                    height: 5,
                                                    r: 0.1,
                                                    g: 0.56,
                                                    b: 0.25,
                                                    a: 1
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Summons a single zombie minion to serve and protect the caster"
    },
    "iron_golem_guard": {
        name: "Iron Golem Guard",
        path: "textures/ui/magic_list/iron_golem_guard",
        attribute: [ "creation", "nature" ],
        grade: "advance",
        type: "summon",
        cast_duration: 49,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 90,
        function: magicFunction.sequenceCast,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "iron_golem_guard",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "nature_magic",
                                    multiply: -10,
                                    additive: 300
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castSpellAtView,
                    modifier: {
                        range: 16,
                        impact: {
                            id: magicFunction.summonAtFloor,
                            modifier: {
                                type: "amw:magic_iron_golem",
                                despawn: 600,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.changeNameTag,
                                                modifier: {
                                                    name: "{NAME}'s Iron Golem"
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 2,
                                                    duration: 7,
                                                    height: 5,
                                                    r: 0.1,
                                                    g: 0.56,
                                                    b: 0.25,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 1.9,
                                                    duration: 8,
                                                    height: 5,
                                                    r: 0.1,
                                                    g: 0.56,
                                                    b: 0.25,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 1.7,
                                                    duration: 9,
                                                    height: 5,
                                                    r: 0.1,
                                                    g: 0.56,
                                                    b: 0.25,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 1.4,
                                                    duration: 10,
                                                    height: 5,
                                                    r: 0.1,
                                                    g: 0.56,
                                                    b: 0.25,
                                                    a: 1
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Summons a loyal iron golem to act as a powerful guardian for the caster"
    },
    "skeleton_servant": {
        name: "Skeleton Servant",
        path: "textures/ui/magic_list/skeleton_servant",
        attribute: [ "creation", "dark" ],
        grade: "advance",
        type: "summon",
        cast_duration: 39,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 70,
        function: magicFunction.sequenceCast,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "skeleton_servant",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "dark_magic",
                                    multiply: -10,
                                    additive: 300
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castSpellAtView,
                    modifier: {
                        range: 16,
                        impact: {
                            id: magicFunction.summonAtFloor,
                            modifier: {
                                type: "amw:magic_skeleton",
                                despawn: 6000,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.setEquipment,
                                                modifier: {
                                                    equipment: [
                                                        {
                                                            slot: "mainhand",
                                                            item: {
                                                                name: "minecraft:bow"
                                                            }
                                                        }
                                                    ]
                                                }
                                            },
                                            {
                                                id: magicFunction.changeNameTag,
                                                modifier: {
                                                    name: "{NAME}'s Skeleton"
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 1,
                                                    duration: 7,
                                                    height: 5,
                                                    r: 1,
                                                    g: 0.16,
                                                    b: 0.01,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.9,
                                                    duration: 8,
                                                    height: 5,
                                                    r: 1,
                                                    g: 0.16,
                                                    b: 0.01,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.7,
                                                    duration: 9,
                                                    height: 5,
                                                    r: 1,
                                                    g: 0.16,
                                                    b: 0.01,
                                                    a: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.createBoxParticleFromSource,
                                                modifier: {
                                                    size: 0.4,
                                                    duration: 10,
                                                    height: 5,
                                                    r: 1,
                                                    g: 0.16,
                                                    b: 0.01,
                                                    a: 1
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Summons a single skeleton minion to serve and fight for the caster"
    },
    "ice_sculpture": {
        name: "Ice Sculpture",
        path: "textures/ui/magic_list/ice_sculpture",
        attribute: [ "creation", "nature" ],
        grade: "advance",
        type: "summon",
        cast_duration: 16,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 43,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "ice_sculpture",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "nature_magic",
                                    multiply: -10,
                                    additive: 500
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.summonAtLocation,
                    modifier: {
                        type: "amw:ice_sculpture",
                        despawn: 560,
                        spell: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.copyEquipment,
                                        modifier: {
                                            from: "actor",
                                            to: "self"
                                        }
                                    },
                                    {
                                        id: magicFunction.changeNameTag,
                                        modifier: {
                                            name: "{NAME}"
                                        }
                                    },
                                    {
                                        id: magicFunction.createBoxParticleFromSource,
                                        modifier: {
                                            size: 1,
                                            duration: 7,
                                            height: 5,
                                            r: 0.3,
                                            g: 0.8,
                                            b: 1,
                                            a: 1
                                        }
                                    },
                                    {
                                        id: magicFunction.createBoxParticleFromSource,
                                        modifier: {
                                            size: 0.9,
                                            duration: 8,
                                            height: 5,
                                            r: 0.3,
                                            g: 0.8,
                                            b: 1,
                                            a: 1
                                        }
                                    },
                                    {
                                        id: magicFunction.createBoxParticleFromSource,
                                        modifier: {
                                            size: 0.7,
                                            duration: 9,
                                            height: 5,
                                            r: 0.3,
                                            g: 0.8,
                                            b: 1,
                                            a: 1
                                        }
                                    },
                                    {
                                        id: magicFunction.createBoxParticleFromSource,
                                        modifier: {
                                            size: 0.4,
                                            duration: 10,
                                            height: 5,
                                            r: 0.3,
                                            g: 0.8,
                                            b: 1,
                                            a: 1
                                        }
                                    }
                                ]
                            }
                        }
                    }
                },
                {
                    id: magicFunction.setKnockbackToTarget,
                    modifier: {
                        target: "view",
                        strength: 2,
                        inverse: true
                    }
                }
            ]
        },
        description: "Creates a perfect ice replica of the caster to distract and bait enemies"
    },
    "light_judgement": {
        name: "Light Judgement",
        path: "textures/ui/magic_list/light_judgement",
        attribute: [ "transmutation", "light" ],
        grade: "advance",
        type: "create",
        cast_duration: 32,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 44,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 64,
            impact: {
                id: magicFunction.burstCast,
                modifier: {
                    duration: {
                        magic_attributes: [
                            {
                                magic_type: "light_magic",
                                multiply: 20,
                                additive: 150
                            }
                        ]
                    },
                    enable_cooldown: false,
                    spell: {
                        id: magicFunction.castRandomLocationSpell,
                        modifier: {
                            size: { x: 6, y: 2, z: 6 },
                            offset: { x: 0, y: 16, z: 0 },
                            focus: { x: 0, y: -1, z: 0 },
                            strength: 1.0,
                            spell: {
                                id: magicFunction.castRandomRotatedSpell,
                                modifier: {
                                    strength: 0.15,
                                    head_location: true,
                                    spell: {
                                        id: magicFunction.castSpellAtView,
                                        modifier: {
                                            range: 64,
                                            impact: {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: 2,
                                                    single_scan: true,
                                                    passthru_source: true,
                                                    impact: {
                                                        id: magicFunction.burstCast,
                                                        modifier: {
                                                            duration: 4,
                                                            spell: {
                                                                id: magicFunction.lightBeam,
                                                                modifier: {
                                                                    strength: 3
                                                                }
                                                            }
                                                        }
                                                    },
                                                    empty_spell: {
                                                        id: magicFunction.burstCast,
                                                        modifier: {
                                                            duration: 2,
                                                            spell: {
                                                                id: magicFunction.lightBeam,
                                                                modifier: {
                                                                    strength: 3
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Summons random bursts of damaging light at the targeted location for 20.5 seconds"
    },
    "entangled": {
        name: "Entangled",
        path: "textures/ui/magic_list/entangled",
        attribute: [ "transmutation", "nature" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 32,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 14,
        function: magicFunction.castSpellAtView,
        modifier: {
            set_to_floor: true,
            range: 64,
            impact: {
                id: magicFunction.burstCast,
                modifier: {
                    duration: {
                        magic_attributes: [
                            {
                                magic_type: "nature_magic",
                                multiply: 20,
                                additive: 200
                            }
                        ]
                    },
                    delay: 2,
                    spell: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.createParticle,
                                    modifier: {
                                        particle: "magic:entangled",
                                        data: [
                                            {
                                                name: "range_and_density",
                                                data: {
                                                    x: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "nature_magic",
                                                                multiply: 0.4,
                                                                additive: 4
                                                            }
                                                        ]
                                                    },
                                                    y: 3,
                                                    z: 0
                                                }
                                            }
                                        ]
                                    }
                                },
                                {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "nature_magic",
                                                    multiply: 0.4,
                                                    additive: 4
                                                }
                                            ]
                                        },
                                        include_actor: false,
                                        include_source: true,
                                        impact: {
                                            id: magicFunction.setAttributeTarget,
                                            modifier: {
                                                duration: 2,
                                                attributes: [
                                                    {
                                                        type: "minecraft:movement",
                                                        multiply: 0.3
                                                    }
                                                ],
                                                prevent_jump: true
                                            }
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Creates a zone of enchanted grasping plants that inflict slowness and weakness on entities within"
    },
    "possesion": {
        name: "Possesion",
        path: "textures/ui/magic_list/possesion",
        attribute: [ "conjuration", "dark" ],
        grade: "expert",
        type: "curse",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 8,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:magic_orb<dark_orb>",
            power: 0.85,
            duration: 1000,
            impact: {
                id: magicFunction.distanceTarget,
                modifier: {
                    distance: 2,
                    single_scan: true,
                    impact: {
                        id: magicFunction.burstCast,
                        modifier: {
                            duration: {
                                magic_attributes: [
                                    {
                                        magic_type: "dark_magic",
                                        multiply: 60,
                                        additive: 600
                                    }
                                ]
                            },
                            delay: 0,
                            enable_cooldown: true,
                            spell: {
                                id: magicFunction.possesion,
                                modifier: {
                                    controller: "actor"
                                }
                            },
                            stop_spell: {
                                id: magicFunction.stopPossesion,
                                modifier: {
                                    controller: "actor"
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Allows the caster to take control of a target entity's movements for 35 seconds"
    },
    "telekenesis": {
        name: "Telekenesis",
        path: "textures/ui/magic_list/telekenesis",
        attribute: [ "conjuration", "void" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.burstCast,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "void_magic",
                        multiply: 20,
                        additive: 200
                    }
                ]
            },
            delay: 2,
            enable_cooldown: true,
            spell: {
                id: magicFunction.castSpellAtView,
                modifier: {
                    range: {
                        magic_attributes: [
                            {
                                magic_type: "void_magic",
                                multiply: 8,
                                additive: 16
                            }
                        ]
                    },
                    impact: {
                        id: magicFunction.distanceTarget,
                        modifier: {
                            distance: 1,
                            single_scan: true,
                            include_source: true,
                            impact: {
                                id: magicFunction.setKnockbackToTarget,
                                modifier: {
                                    target: "actor"
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Reaches out with magical force to pull a targeted entity directly to the caster's location"
    },
    "atomic_hole": {
        name: "Atomic Hole",
        path: "textures/ui/magic_list/atomic_hole",
        attribute: [ "creation", "void" ],
        grade: "master",
        type: "create",
        cast_duration: 55,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 77,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "atomic_hole",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "void_magic",
                                    multiply: -60,
                                    additive: 1200
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castSpellAtView,
                    modifier: {
                        range: 72,
                        impact: {
                            id: magicFunction.summonAtLocation,
                            modifier: {
                                type: "amw:atomic_hole",
                                source_target: "summon",
                                spell: {
                                    id: magicFunction.burstCast,
                                    modifier: {
                                        duration: 200,
                                        delay: 5,
                                        enable_cooldown: true,
                                        spell: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "void_magic",
                                                                        multiply: 6,
                                                                        additive: 48
                                                                    }
                                                                ]
                                                            },
                                                            deadzone: 2,
                                                            impact: {
                                                                id: magicFunction.setKnockbackToTarget,
                                                                modifier: {
                                                                    target: "source"
                                                                }
                                                            }
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.setCameraShake,
                                                        modifier: {
                                                            radius: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "void_magic",
                                                                        multiply: 5,
                                                                        additive: 32
                                                                    }
                                                                ]
                                                            },
                                                            duration: 5,
                                                            strength: 0.1
                                                        }
                                                    }
                                                ]
                                            }
                                        },
                                        stop_spell: {
                                            id: magicFunction.sequenceCast,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.createCircleBlastFromSource,
                                                        modifier: {
                                                            r: 0.15,
                                                            g: 0.1,
                                                            b: 0.2,
                                                            a: 1,
                                                            size: 12,
                                                            duration: 0.5
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.setCameraShake,
                                                        modifier: {
                                                            radius: 48,
                                                            duration: 60,
                                                            strength: 0.6
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: 32,
                                                            deadzone: 2,
                                                            impact: {
                                                                id: magicFunction.setKnockbackToTarget,
                                                                modifier: {
                                                                    target: "source",
                                                                    inverse: true,
                                                                    strength: {
                                                                        magic_attributes: [
                                                                            {
                                                                                magic_type: "void_magic",
                                                                                multiply: 0.5,
                                                                                additive: 3
                                                                            }
                                                                        ]
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.explosion,
                                                        modifier: {
                                                            radius: 8,
                                                            break: true
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.despawnTarget,
                                                        modifier: {
                                                            target: "self"
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        
                    }
                }
            ]
        },
        description: "Creates a unstable void singularity that pulls entities in for 10 seconds before collapsing in a violent explosion"
    },
    "atomic_destruction": {
        name: "Atomic Destruction",
        path: "textures/ui/magic_list/atomic_destruction",
        attribute: [ "creation", "void", "destruction" ],
        grade: "master",
        type: "create",
        cast_duration: 65,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 86,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "atomic_destruction",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "void_magic",
                                    multiply: -10,
                                    additive: 600
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castSpellAtView,
                    modifier: {
                        range: 72,
                        impact: {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "X" ]
                                ],
                                gap: 1,
                                ancor: [ 1, 1 ],
                                focus: { x: 0, y: -1, z: 0 },
                                offset: { x: 0, y: 16, z: 0 },
                                impact: {
                                    id: magicFunction.castSpellOrb,
                                    modifier: {
                                        type: "amw:atomic_hole",
                                        power: 0.045,
                                        duration: 300,
                                        impact: {
                                            id: magicFunction.sequenceCast,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.createCircleBlastFromSource,
                                                        modifier: {
                                                            r: 0.15,
                                                            g: 0.1,
                                                            b: 0.2,
                                                            a: 1,
                                                            size: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "void_magic",
                                                                        multiply: 2,
                                                                        additive: 16
                                                                    }
                                                                ]
                                                            },
                                                            duration: 0.3
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.explosion,
                                                        modifier: {
                                                            radius: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "void_magic",
                                                                        multiply: 4,
                                                                        additive: 32
                                                                    }
                                                                ]
                                                            },
                                                            break: true,
                                                            underwater: true,
                                                            fire: true
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Fires a projectile that creates a devastating magical explosion upon impact with the ground"
    },
    "fireball": {
        name: "Fireball",
        path: "textures/ui/magic_list/fireball",
        attribute: [ "transmutation", "fire" ],
        grade: "basic",
        type: "create",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castProjectile,
        modifier: {
            type: "amw:magic_fireball",
            power: 0.9
        },
        description: "Conjures and hurls a classic ball of fire"
    },
    "wind_charge": {
        name: "Wind Charge",
        path: "textures/ui/magic_list/wind_charge",
        attribute: [ "transmutation", "wind" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 24,
        function: magicFunction.castProjectile,
        modifier: {
            type: "minecraft:wind_charge_projectile",
            power: 0.9
        },
        description: "Conjures and launches a compact ball of concussive wind"
    },
    "water_bomb": {
        name: "Water Bomb",
        path: "textures/ui/magic_list/water_bomb",
        attribute: [ "transmutation", "water" ],
        grade: "basic",
        type: "create",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castProjectile,
        modifier: {
            type: "amw:magic_orb<water_orb>",
            power: 0.9,
            spell: {
                id: magicFunction.projectileHitCast,
                modifier: {
                    impact: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.createParticle,
                                    modifier: {
                                        particle: "magic:water_bomb",
                                        data: [
                                            {
                                                name: "scatter",
                                                data: 1.5
                                            },
                                            {
                                                name: "lifetime",
                                                data: 1
                                            },
                                            {
                                                name: "explosion",
                                                data: 4
                                            },
                                            {
                                                name: "direction",
                                                data: {
                                                    x: 0.2,
                                                    y: 1,
                                                    z: 0.2
                                                }
                                            }
                                        ]
                                    }
                                },
                                {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 6,
                                        include_source: true,
                                        impact: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.setKnockbackToTarget,
                                                        modifier: {
                                                            target: "source",
                                                            inverse: true,
                                                            strength: 1.5,
                                                            offset: {
                                                                x: 0, y: -1, z: 0
                                                            }
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.damageToSource,
                                                        modifier: {
                                                            strength: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "water_magic",
                                                                        multiply: 1,
                                                                        additive: 1
                                                                    }
                                                                ]
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Conjures an orb of water that explodes on impact drenching the area"
    },
    "ice_bounce": {
        name: "Ice Bounce",
        path: "textures/ui/magic_list/ice_bounce",
        attribute: [ "transmutation", "ice" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castProjectile,
        modifier: {
            type: "amw:magic_icicle<absolute>",
            power: 0.5,
            despawn: 600,
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.setBounceProjectile,
                            modifier: {
                                max_step: 3
                            }
                        },
                        {
                            id: magicFunction.projectileHitCast,
                            modifier: {
                                max_step: 4,
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "amw:ice_spike",
                                        despawn: 60,
                                        copy_rotation: false,
                                        spell: {
                                            id: magicFunction.distanceTarget,
                                            modifier: {
                                                distance: 4,
                                                impact: {
                                                    id: magicFunction.setFreeze,
                                                    modifier: {
                                                        type: "stunt",
                                                        duration: {
                                                            magic_attributes: [
                                                                {
                                                                    magic_type: "ice_magic",
                                                                    multiply: 90,
                                                                    additive: 60
                                                                }
                                                            ]
                                                        },
                                                        strength: {
                                                            to_int: true,
                                                            magic_attributes: [
                                                                {
                                                                    magic_type: "ice_magic",
                                                                    multiply: 0.5,
                                                                    additive: 1
                                                                }
                                                            ]
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Conjures a shard of ice that ricochets off surfaces. Each bounce generates a patch of frost that freezes nearby entities"
    },
    "icicle": {
        name: "Icicle",
        path: "textures/ui/magic_list/icicle",
        attribute: [ "transmutation", "ice" ],
        grade: "basic",
        type: "create",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castProjectile,
        modifier: {
            type: "amw:magic_icicle",
            power: 1.4,
            spell: {
                id: magicFunction.projectileHitCast,
                modifier: {
                    impact: {
                        id: magicFunction.summonAtFloor,
                        modifier: {
                            type: "amw:ice_spike",
                            despawn: 60,
                            copy_rotation: false,
                            spell: {
                                id: magicFunction.distanceTarget,
                                modifier: {
                                    distance: 4,
                                    impact: {
                                        id: magicFunction.setFreeze,
                                        modifier: {
                                            type: "stunt",
                                            duration: {
                                                magic_attributes: [
                                                    {
                                                        magic_type: "ice_magic",
                                                        multiply: 90,
                                                        additive: 60
                                                    }
                                                ]
                                            },
                                            strength: {
                                                to_int: true,
                                                magic_attributes: [
                                                    {
                                                        magic_type: "ice_magic",
                                                        multiply: 0.5,
                                                        additive: 1
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Conjures a sharp icicle that flies forward. On impact it creates a patch of ice that freezes entities nearby"
    },
    "icicle_bomb": {
        name: "Icicle Bomb",
        path: "textures/ui/magic_list/icicle_bomb",
        attribute: [ "transmutation", "ice" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castProjectile,
        modifier: {
            type: "amw:magic_orb<hard_ice_orb>",
            power: 1.8,
            spell: {
                id: magicFunction.projectileHitCast,
                modifier: {
                    hit_type: "block",
                    impact: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.createSourceDummy,
                                    modifier: {
                                        spell: {
                                            id: magicFunction.castRotatedSpell,
                                            modifier: {
                                                degree: -25,
                                                distance: 0.1,
                                                axis: "x",
                                                reset_axis: "x",
                                                spell: {
                                                    id: magicFunction.castRotatedSpell,
                                                    modifier: {
                                                        count: {
                                                            magic_attributes: [
                                                                {
                                                                    magic_type: "ice_magic",
                                                                    multiply: 3,
                                                                    additive: 6
                                                                }
                                                            ]
                                                        },
                                                        degree: 360,
                                                        distance: 0.1,
                                                        axis: "y",
                                                        spell: {
                                                            id: magicFunction.castRandomRotatedSpell,
                                                            modifier: {
                                                                strength: 0.25,
                                                                spell: {
                                                                    id: magicFunction.castProjectile,
                                                                    modifier: {
                                                                        type: "amw:magic_icicle<absolute>",
                                                                        power: 1.1,
                                                                        despawn: 100,
                                                                        spell: {
                                                                            id: magicFunction.projectileHitCast,
                                                                            modifier: {
                                                                                hit_type: "entity",
                                                                                impact: {
                                                                                    id: magicFunction.setFreeze,
                                                                                    modifier: {
                                                                                        type: "slow",
                                                                                        duration: {
                                                                                            magic_attributes: [
                                                                                                {
                                                                                                    magic_type: "ice_magic",
                                                                                                    multiply: 40,
                                                                                                    additive: 20
                                                                                                }
                                                                                            ]
                                                                                        },
                                                                                        strength: 1
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                {
                                    id: magicFunction.despawnTarget,
                                    modifier: {}
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Conjures an orb that explodes on impact releasing a shower of piercing ice shards in all directions"
    },
    "burning_heals": {
        name: "Burning Heals",
        path: "textures/ui/magic_list/burning_heals",
        attribute: [ "transmutation", "restoration", "fire" ],
        grade: "advance",
        type: "create",
        cast_duration: 35,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 24,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 72,
            impact: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 8,
                                duration: 300,
                                height: 4,
                                r: 0.51,
                                g: 0.08,
                                b: 0.26,
                                a: 0.85
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 7.9,
                                duration: 300,
                                height: 3,
                                r: 0.95,
                                g: 0.8,
                                b: 0.38,
                                a: 0.6
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 7.7,
                                duration: 300,
                                height: 2,
                                r: 0.95,
                                g: 0.86,
                                b: 0.72,
                                a: 0.3
                            }
                        },
                        {
                            id: magicFunction.summonAtLocation,
                            modifier: {
                                type: "amw:fireflies_soul",
                                offset: {
                                    x: 0,
                                    y: 1.2,
                                    z: 0
                                },
                                despawn: 300,
                                spell: {
                                    id: magicFunction.burstCast,
                                    modifier:{
                                        duration: 200,
                                        delay: 7,
                                        spell: {
                                            id: magicFunction.floating,
                                            modifier: {
                                                strength: 0.01,
                                                height: 2
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 300,
                                delay: 4,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: { x: 8, y: 4, z: 8 },
                                                    offset: { x: 0, y: 2, z: 0 },
                                                    include_actor: true,
                                                    include_source: true,
                                                    exclude_families: [ "monster" ],
                                                    impact: {
                                                        id: magicFunction.healing,
                                                        modifier: {
                                                            strength: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "fire_magic",
                                                                        multiply: 0.2,
                                                                        additive: 0.6
                                                                    }
                                                                ]
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                            {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: { x: 8, y: 4, z: 8 },
                                                    offset: { x: 0, y: 2, z: 0 },
                                                    include_actor: true,
                                                    include_source: true,
                                                    impact: {
                                                        id: magicFunction.setFire,
                                                        modifier: {
                                                            strength: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "fire_magic",
                                                                        multiply: 1,
                                                                        additive: 1
                                                                    }
                                                                ]
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Summons benevolent firefly spirits that simultaneously heal allies and burn enemies within their aura"
    },
    "fireflies_soul": {
        name: "Fireflies Soul",
        path: "textures/ui/magic_list/fireflies_soul",
        attribute: [ "creation", "fire" ],
        grade: "advance",
        type: "summon",
        cast_duration: 55,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 37,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "fireflies_control",
                        restart_cluster: true,
                        duration: 200
                    }
                },
                {
                    id: magicFunction.castSpellOrb,
                    modifier: {
                        type: "amw:fireflies_soul",
                        power: 0.15,
                        duration: 100,
                        ongoing: {
                            id: magicFunction.distanceTarget,
                            modifier: {
                                distance: 5,
                                impact: {
                                    id: magicFunction.sourceTest,
                                    modifier: {
                                        on_fire: false,
                                        single_scan: {
                                            cluster_name: "fireflies_control"
                                        },
                                        spell: {
                                            id: magicFunction.sequenceCast,
                                            modifier: {
                                                delay: 10,
                                                spell: [
                                                    {
                                                        id: magicFunction.castMultipleSpell,
                                                        modifier: {
                                                            spell: [
                                                                {
                                                                    id: magicFunction.createCircleBlastFromSource,
                                                                    modifier: {
                                                                        r: 1,
                                                                        g: 0.4,
                                                                        b: 0,
                                                                        a: 0.5,
                                                                        size: 5,
                                                                        duration: 0.5,
                                                                        offset: {x: 0, y: 0.1, z: 0}
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.createParticle,
                                                                    modifier: {
                                                                        particle: "magic:fire_drip_effect"
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.setFire,
                                                                    modifier: {
                                                                        strength: 7
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.addSingleScan,
                                                                    modifier: {
                                                                        cluster_name: "fireflies_control",
                                                                        duration: 60
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.setKnockbackToTarget,
                                                                    modifier: {
                                                                        target: "self",
                                                                        offset: {
                                                                            x: 0,
                                                                            y: 0.1,
                                                                            z: 0
                                                                        }
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.setCameraShake,
                                                                    modifier: {
                                                                        radius: 8,
                                                                        duration: 20,
                                                                        strength: 0.1
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: 5,
                                                            impact: {
                                                                id: magicFunction.sourceTest,
                                                                modifier: {
                                                                    on_fire: false,
                                                                    single_scan: {
                                                                        cluster_name: "fireflies_control"
                                                                    },
                                                                    spell: {
                                                                        id: magicFunction.sequenceCast,
                                                                        modifier: {
                                                                            delay: 10,
                                                                            spell: [
                                                                                {
                                                                                    id: magicFunction.castMultipleSpell,
                                                                                    modifier: {
                                                                                        spell: [
                                                                                            {
                                                                                                id: magicFunction.createCircleBlastFromSource,
                                                                                                modifier: {
                                                                                                    r: 1,
                                                                                                    g: 0.4,
                                                                                                    b: 0,
                                                                                                    a: 0.5,
                                                                                                    size: 5,
                                                                                                    duration: 0.5,
                                                                                                    offset: {x: 0, y: 0.1, z: 0}
                                                                                                }
                                                                                            },
                                                                                            {
                                                                                                id: magicFunction.createParticle,
                                                                                                modifier: {
                                                                                                    particle: "magic:fire_drip_effect"
                                                                                                }
                                                                                            },
                                                                                            {
                                                                                                id: magicFunction.setFire,
                                                                                                modifier: {
                                                                                                    strength: 6
                                                                                                }
                                                                                            },
                                                                                            {
                                                                                                id: magicFunction.addSingleScan,
                                                                                                modifier: {
                                                                                                    cluster_name: "fireflies_control",
                                                                                                    duration: 60
                                                                                                }
                                                                                            },
                                                                                            {
                                                                                                id: magicFunction.setKnockbackToTarget,
                                                                                                modifier: {
                                                                                                    target: "self",
                                                                                                    offset: {
                                                                                                        x: 0,
                                                                                                        y: 0.1,
                                                                                                        z: 0
                                                                                                    }
                                                                                                }
                                                                                            },
                                                                                            {
                                                                                                id: magicFunction.setCameraShake,
                                                                                                modifier: {
                                                                                                    radius: 8,
                                                                                                    duration: 20,
                                                                                                    strength: 0.1
                                                                                                }
                                                                                            }
                                                                                        ]
                                                                                    }
                                                                                },
                                                                                {
                                                                                    id: magicFunction.distanceTarget,
                                                                                    modifier: {
                                                                                        distance: 5,
                                                                                        impact: {
                                                                                            id: magicFunction.sourceTest,
                                                                                            modifier: {
                                                                                                on_fire: false,
                                                                                                single_scan: {
                                                                                                    cluster_name: "fireflies_control"
                                                                                                },
                                                                                                spell: {
                                                                                                    id: magicFunction.sequenceCast,
                                                                                                    modifier: {
                                                                                                        delay: 10,
                                                                                                        spell: [
                                                                                                            {
                                                                                                                id: magicFunction.castMultipleSpell,
                                                                                                                modifier: {
                                                                                                                    spell: [
                                                                                                                        {
                                                                                                                            id: magicFunction.createCircleBlastFromSource,
                                                                                                                            modifier: {
                                                                                                                                r: 1,
                                                                                                                                g: 0.4,
                                                                                                                                b: 0,
                                                                                                                                a: 0.5,
                                                                                                                                size: 5,
                                                                                                                                duration: 0.5,
                                                                                                                                offset: {x: 0, y: 0.1, z: 0}
                                                                                                                            }
                                                                                                                        },
                                                                                                                        {
                                                                                                                            id: magicFunction.createParticle,
                                                                                                                            modifier: {
                                                                                                                                particle: "magic:fire_drip_effect"
                                                                                                                            }
                                                                                                                        },
                                                                                                                        {
                                                                                                                            id: magicFunction.setFire,
                                                                                                                            modifier: {
                                                                                                                                strength: 5
                                                                                                                            }
                                                                                                                        },
                                                                                                                        {
                                                                                                                            id: magicFunction.addSingleScan,
                                                                                                                            modifier: {
                                                                                                                                cluster_name: "fireflies_control",
                                                                                                                                duration: 60
                                                                                                                            }
                                                                                                                        },
                                                                                                                        {
                                                                                                                            id: magicFunction.setKnockbackToTarget,
                                                                                                                            modifier: {
                                                                                                                                target: "self",
                                                                                                                                offset: {
                                                                                                                                    x: 0,
                                                                                                                                    y: 0.1,
                                                                                                                                    z: 0
                                                                                                                                }
                                                                                                                            }
                                                                                                                        },
                                                                                                                        {
                                                                                                                            id: magicFunction.setCameraShake,
                                                                                                                            modifier: {
                                                                                                                                radius: 8,
                                                                                                                                duration: 20,
                                                                                                                                strength: 0.1
                                                                                                                            }
                                                                                                                        }
                                                                                                                    ]
                                                                                                                }
                                                                                                            },
                                                                                                            {
                                                                                                                id: magicFunction.distanceTarget,
                                                                                                                modifier: {
                                                                                                                    distance: 5,
                                                                                                                    impact: {
                                                                                                                        id: magicFunction.sourceTest,
                                                                                                                        modifier: {
                                                                                                                            on_fire: false,
                                                                                                                            single_scan: {
                                                                                                                                cluster_name: "fireflies_control"
                                                                                                                            },
                                                                                                                            spell: {
                                                                                                                                id: magicFunction.sequenceCast,
                                                                                                                                modifier: {
                                                                                                                                    delay: 10,
                                                                                                                                    spell: [
                                                                                                                                        {
                                                                                                                                            id: magicFunction.castMultipleSpell,
                                                                                                                                            modifier: {
                                                                                                                                                spell: [
                                                                                                                                                    {
                                                                                                                                                        id: magicFunction.createCircleBlastFromSource,
                                                                                                                                                        modifier: {
                                                                                                                                                            r: 1,
                                                                                                                                                            g: 0.4,
                                                                                                                                                            b: 0,
                                                                                                                                                            a: 0.5,
                                                                                                                                                            size: 5,
                                                                                                                                                            duration: 0.5,
                                                                                                                                                            offset: {x: 0, y: 0.1, z: 0}
                                                                                                                                                        }
                                                                                                                                                    },
                                                                                                                                                    {
                                                                                                                                                        id: magicFunction.createParticle,
                                                                                                                                                        modifier: {
                                                                                                                                                            particle: "magic:fire_drip_effect"
                                                                                                                                                        }
                                                                                                                                                    },
                                                                                                                                                    {
                                                                                                                                                        id: magicFunction.setFire,
                                                                                                                                                        modifier: {
                                                                                                                                                            strength: 4
                                                                                                                                                        }
                                                                                                                                                    },
                                                                                                                                                    {
                                                                                                                                                        id: magicFunction.addSingleScan,
                                                                                                                                                        modifier: {
                                                                                                                                                            cluster_name: "fireflies_control",
                                                                                                                                                            duration: 60
                                                                                                                                                        }
                                                                                                                                                    },
                                                                                                                                                    {
                                                                                                                                                        id: magicFunction.setKnockbackToTarget,
                                                                                                                                                        modifier: {
                                                                                                                                                            target: "self",
                                                                                                                                                            offset: {
                                                                                                                                                                x: 0,
                                                                                                                                                                y: 0.1,
                                                                                                                                                                z: 0
                                                                                                                                                            }
                                                                                                                                                        }
                                                                                                                                                    },
                                                                                                                                                    {
                                                                                                                                                        id: magicFunction.setCameraShake,
                                                                                                                                                        modifier: {
                                                                                                                                                            radius: 8,
                                                                                                                                                            duration: 20,
                                                                                                                                                            strength: 0.1
                                                                                                                                                        }
                                                                                                                                                    }
                                                                                                                                                ]
                                                                                                                                            }
                                                                                                                                        },
                                                                                                                                        {
                                                                                                                                            id: magicFunction.distanceTarget,
                                                                                                                                            modifier: {
                                                                                                                                                distance: 5,
                                                                                                                                                impact: {
                                                                                                                                                    id: magicFunction.sourceTest,
                                                                                                                                                    modifier: {
                                                                                                                                                        on_fire: false,
                                                                                                                                                        single_scan: {
                                                                                                                                                            cluster_name: "fireflies_control"
                                                                                                                                                        },
                                                                                                                                                        spell: {
                                                                                                                                                            id: magicFunction.sequenceCast,
                                                                                                                                                            modifier: {
                                                                                                                                                                delay: 10,
                                                                                                                                                                spell: [
                                                                                                                                                                    {
                                                                                                                                                                        id: magicFunction.castMultipleSpell,
                                                                                                                                                                        modifier: {
                                                                                                                                                                            spell: [
                                                                                                                                                                                {
                                                                                                                                                                                    id: magicFunction.createCircleBlastFromSource,
                                                                                                                                                                                    modifier: {
                                                                                                                                                                                        r: 1,
                                                                                                                                                                                        g: 0.4,
                                                                                                                                                                                        b: 0,
                                                                                                                                                                                        a: 0.5,
                                                                                                                                                                                        size: 5,
                                                                                                                                                                                        duration: 0.5,
                                                                                                                                                                                        offset: {x: 0, y: 0.1, z: 0}
                                                                                                                                                                                    }
                                                                                                                                                                                },
                                                                                                                                                                                {
                                                                                                                                                                                    id: magicFunction.createParticle,
                                                                                                                                                                                    modifier: {
                                                                                                                                                                                        particle: "magic:fire_drip_effect"
                                                                                                                                                                                    }
                                                                                                                                                                                },
                                                                                                                                                                                {
                                                                                                                                                                                    id: magicFunction.setFire,
                                                                                                                                                                                    modifier: {
                                                                                                                                                                                        strength: 3
                                                                                                                                                                                    }
                                                                                                                                                                                },
                                                                                                                                                                                {
                                                                                                                                                                                    id: magicFunction.addSingleScan,
                                                                                                                                                                                    modifier: {
                                                                                                                                                                                        cluster_name: "fireflies_control",
                                                                                                                                                                                        duration: 60
                                                                                                                                                                                    }
                                                                                                                                                                                },
                                                                                                                                                                                {
                                                                                                                                                                                    id: magicFunction.setKnockbackToTarget,
                                                                                                                                                                                    modifier: {
                                                                                                                                                                                        target: "self",
                                                                                                                                                                                        offset: {
                                                                                                                                                                                            x: 0,
                                                                                                                                                                                            y: 0.1,
                                                                                                                                                                                            z: 0
                                                                                                                                                                                        }
                                                                                                                                                                                    }
                                                                                                                                                                                },
                                                                                                                                                                                {
                                                                                                                                                                                    id: magicFunction.setCameraShake,
                                                                                                                                                                                    modifier: {
                                                                                                                                                                                        radius: 8,
                                                                                                                                                                                        duration: 20,
                                                                                                                                                                                        strength: 0.1
                                                                                                                                                                                    }
                                                                                                                                                                                }
                                                                                                                                                                            ]
                                                                                                                                                                        }
                                                                                                                                                                    },
                                                                                                                                                                    {
                                                                                                                                                                        id: magicFunction.distanceTarget,
                                                                                                                                                                        modifier: {
                                                                                                                                                                            distance: 5,
                                                                                                                                                                            impact: {
                                                                                                                                                                                id: magicFunction.sourceTest,
                                                                                                                                                                                modifier: {
                                                                                                                                                                                    on_fire: false,
                                                                                                                                                                                    single_scan: {
                                                                                                                                                                                        cluster_name: "fireflies_control"
                                                                                                                                                                                    },
                                                                                                                                                                                    spell: {
                                                                                                                                                                                        id: magicFunction.sequenceCast,
                                                                                                                                                                                        modifier: {
                                                                                                                                                                                            delay: 10,
                                                                                                                                                                                            spell: [
                                                                                                                                                                                                {
                                                                                                                                                                                                    id: magicFunction.castMultipleSpell,
                                                                                                                                                                                                    modifier: {
                                                                                                                                                                                                        spell: [
                                                                                                                                                                                                            {
                                                                                                                                                                                                                id: magicFunction.createCircleBlastFromSource,
                                                                                                                                                                                                                modifier: {
                                                                                                                                                                                                                    r: 1,
                                                                                                                                                                                                                    g: 0.4,
                                                                                                                                                                                                                    b: 0,
                                                                                                                                                                                                                    a: 0.5,
                                                                                                                                                                                                                    size: 5,
                                                                                                                                                                                                                    duration: 0.5,
                                                                                                                                                                                                                    offset: {x: 0, y: 0.1, z: 0}
                                                                                                                                                                                                                }
                                                                                                                                                                                                            },
                                                                                                                                                                                                            {
                                                                                                                                                                                                                id: magicFunction.createParticle,
                                                                                                                                                                                                                modifier: {
                                                                                                                                                                                                                    particle: "magic:fire_drip_effect"
                                                                                                                                                                                                                }
                                                                                                                                                                                                            },
                                                                                                                                                                                                            {
                                                                                                                                                                                                                id: magicFunction.setFire,
                                                                                                                                                                                                                modifier: {
                                                                                                                                                                                                                    strength: 2
                                                                                                                                                                                                                }
                                                                                                                                                                                                            },
                                                                                                                                                                                                            {
                                                                                                                                                                                                                id: magicFunction.addSingleScan,
                                                                                                                                                                                                                modifier: {
                                                                                                                                                                                                                    cluster_name: "fireflies_control",
                                                                                                                                                                                                                    duration: 60
                                                                                                                                                                                                                }
                                                                                                                                                                                                            },
                                                                                                                                                                                                            {
                                                                                                                                                                                                                id: magicFunction.setKnockbackToTarget,
                                                                                                                                                                                                                modifier: {
                                                                                                                                                                                                                    target: "self",
                                                                                                                                                                                                                    offset: {
                                                                                                                                                                                                                        x: 0,
                                                                                                                                                                                                                        y: 0.1,
                                                                                                                                                                                                                        z: 0
                                                                                                                                                                                                                    }
                                                                                                                                                                                                                }
                                                                                                                                                                                                            },
                                                                                                                                                                                                            {
                                                                                                                                                                                                                id: magicFunction.setCameraShake,
                                                                                                                                                                                                                modifier: {
                                                                                                                                                                                                                    radius: 8,
                                                                                                                                                                                                                    duration: 20,
                                                                                                                                                                                                                    strength: 0.1
                                                                                                                                                                                                                }
                                                                                                                                                                                                            }
                                                                                                                                                                                                        ]
                                                                                                                                                                                                    }
                                                                                                                                                                                                },
                                                                                                                                                                                                {
                                                                                                                                                                                                    id: magicFunction.distanceTarget,
                                                                                                                                                                                                    modifier: {
                                                                                                                                                                                                        distance: 5,
                                                                                                                                                                                                        impact: {
                                                                                                                                                                                                            id: magicFunction.sourceTest,
                                                                                                                                                                                                            modifier: {
                                                                                                                                                                                                                on_fire: false,
                                                                                                                                                                                                                single_scan: {
                                                                                                                                                                                                                    cluster_name: "fireflies_control"
                                                                                                                                                                                                                },
                                                                                                                                                                                                                spell: {
                                                                                                                                                                                                                    id: magicFunction.castMultipleSpell,
                                                                                                                                                                                                                    modifier: {
                                                                                                                                                                                                                        spell: [
                                                                                                                                                                                                                            {
                                                                                                                                                                                                                                id: magicFunction.createCircleBlastFromSource,
                                                                                                                                                                                                                                modifier: {
                                                                                                                                                                                                                                    r: 1,
                                                                                                                                                                                                                                    g: 0.4,
                                                                                                                                                                                                                                    b: 0,
                                                                                                                                                                                                                                    a: 0.5,
                                                                                                                                                                                                                                    size: 5,
                                                                                                                                                                                                                                    duration: 0.5,
                                                                                                                                                                                                                                    offset: {x: 0, y: 0.1, z: 0}
                                                                                                                                                                                                                                }
                                                                                                                                                                                                                            },
                                                                                                                                                                                                                            {
                                                                                                                                                                                                                                id: magicFunction.createParticle,
                                                                                                                                                                                                                                modifier: {
                                                                                                                                                                                                                                    particle: "magic:fire_drip_effect"
                                                                                                                                                                                                                                }
                                                                                                                                                                                                                            },
                                                                                                                                                                                                                            {
                                                                                                                                                                                                                                id: magicFunction.setFire,
                                                                                                                                                                                                                                modifier: {
                                                                                                                                                                                                                                    strength: 1
                                                                                                                                                                                                                                }
                                                                                                                                                                                                                            },
                                                                                                                                                                                                                            {
                                                                                                                                                                                                                                id: magicFunction.addSingleScan,
                                                                                                                                                                                                                                modifier: {
                                                                                                                                                                                                                                    cluster_name: "fireflies_control",
                                                                                                                                                                                                                                    duration: 60
                                                                                                                                                                                                                                }
                                                                                                                                                                                                                            },
                                                                                                                                                                                                                            {
                                                                                                                                                                                                                                id: magicFunction.setKnockbackToTarget,
                                                                                                                                                                                                                                modifier: {
                                                                                                                                                                                                                                    target: "self",
                                                                                                                                                                                                                                    offset: {
                                                                                                                                                                                                                                        x: 0,
                                                                                                                                                                                                                                        y: 0.1,
                                                                                                                                                                                                                                        z: 0
                                                                                                                                                                                                                                    }
                                                                                                                                                                                                                                }
                                                                                                                                                                                                                            },
                                                                                                                                                                                                                            {
                                                                                                                                                                                                                                id: magicFunction.setCameraShake,
                                                                                                                                                                                                                                modifier: {
                                                                                                                                                                                                                                    radius: 8,
                                                                                                                                                                                                                                    duration: 20,
                                                                                                                                                                                                                                    strength: 0.1
                                                                                                                                                                                                                                }
                                                                                                                                                                                                                            }
                                                                                                                                                                                                                        ]
                                                                                                                                                                                                                    }
                                                                                                                                                                                                                }
                                                                                                                                                                                                            }
                                                                                                                                                                                                        }
                                                                                                                                                                                                    }
                                                                                                                                                                                                }
                                                                                                                                                                                            ]
                                                                                                                                                                                        }
                                                                                                                                                                                    }
                                                                                                                                                                                }
                                                                                                                                                                            }
                                                                                                                                                                        }
                                                                                                                                                                    }
                                                                                                                                                                ]
                                                                                                                                                            }
                                                                                                                                                        }
                                                                                                                                                    }
                                                                                                                                                }
                                                                                                                                            }
                                                                                                                                        }
                                                                                                                                    ]
                                                                                                                                }
                                                                                                                            }
                                                                                                                        }
                                                                                                                    }
                                                                                                                }
                                                                                                            }
                                                                                                        ]
                                                                                                    }
                                                                                                }
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Summons malevolent firefly spirits that latch onto a target dealing fire damage and spreading to nearby entities"
    },
    "fire_bullet": {
        name: "Fire Bullet",
        path: "textures/ui/magic_list/fire_bullet",
        attribute: [ "transmutation", "fire" ],
        grade: "basic",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 8,
        function: magicFunction.castWhenCharging,
        modifier: {
            action_type: "release",
            duration: {
                magic_attributes: [
                    {
                        magic_type: "fire_magic",
                        multiply: 0.75,
                        additive: 0
                    }
                ],
                to_int: true
            },
            spell: {
                id: magicFunction.castSpellOrb,
                modifier: {
                    type: "amw:magic_orb<fire_orb>",
                    power: {
                        magic_attributes: [
                            {
                                magic_type: "fire_magic",
                                multiply: 0.2,
                                additive: 0.3
                            }
                        ]
                    },
                    duration: 200,
                    particles: "magic:fireball_effect",
                    impact: {
                        id: magicFunction.distanceTarget,
                        particles: "magic:fire_impact",
                        modifier: {
                            distance: {
                                magic_attributes: [
                                    {
                                        magic_type: "fire_magic",
                                        multiply: 0.1,
                                        additive: 2
                                    }
                                ]
                            },
                            impact: {
                                id: magicFunction.setFire,
                                modifier: {
                                    strength: {
                                        magic_attributes: [
                                            {
                                                magic_type: "fire_magic",
                                                multiply: 1,
                                                additive: 2
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Fires a small fast-moving projectile that sets its target on fire"
    },
    "snowflake": {
        name: "Snowflake",
        path: "textures/ui/magic_list/snowflake",
        attribute: [ "transmutation", "ice" ],
        grade: "basic",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 8,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:magic_orb_dummy",
            power: {
                magic_attributes: [
                    {
                        magic_type: "ice_magic",
                        multiply: 0.1,
                        additive: 0.05
                    }
                ]
            },
            duration: 200,
            particles: "minecraft:snowflake_particle",
            impact: {
                id: magicFunction.distanceTarget,
                modifier: {
                    distance: {
                        magic_attributes: [
                            {
                                magic_type: "fire_magic",
                                multiply: 0.1,
                                additive: 2
                            }
                        ]
                    },
                    impact: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.damageToSource,
                                    modifier: {
                                        strength: 1
                                    }
                                },
                                {
                                    id: magicFunction.setFreeze,
                                    modifier: {
                                        type: "slow",
                                        duration: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "ice_magic",
                                                    multiply: 20,
                                                    additive: 20
                                                }
                                            ]
                                        },
                                        strength: {
                                            to_int: true,
                                            magic_attributes: [
                                                {
                                                    magic_type: "ice_magic",
                                                    multiply: 0.3,
                                                    additive: 0
                                                }
                                            ]
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Fires a delicate but potent snowflake projectile that freezes its target on contact"
    },
    "bubble_trap": {
        name: "Bubble Trap",
        path: "textures/ui/magic_list/bubble_trap",
        attribute: [ "transmutation", "water" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 13,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:magic_orb<water_orb>",
            power: {
                magic_attributes: [
                    {
                        magic_type: "water_magic",
                        multiply: 0.1,
                        additive: 0.6
                    }
                ]
            },
            duration: 200,
            particles: "minecraft:water_splash_particle_manual",
            impact: {
                id: magicFunction.distanceTarget,
                modifier: {
                    distance: 2,
                    include_source: true,
                    impact: {
                        id: magicFunction.bubbleTrap,
                        modifier: {
                            duration: {
                                magic_attributes: [
                                    {
                                        magic_type: "water_magic",
                                        multiply: 15,
                                        additive: 200
                                    }
                                ]
                            }
                        }
                    }
                }
            }
        },
        description: "Places a magical trap that when triggered encases the victim in a bubble causing them to float for 10 seconds"
    },
    "water_pudding": {
        name: "Water Pudding",
        path: "textures/ui/magic_list/water_pudding",
        attribute: [ "transmutation", "water" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 8,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 16,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 72,
            impact: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.summonAtLocation,
                            modifier: {
                                type: "amw:bubble_trap",
                                offset: {
                                    x: 0,
                                    y: 1.5,
                                    z: 0
                                },
                                despawn: {
                                    magic_attributes: [
                                        {
                                            magic_type: "water_magic",
                                            multiply: 20,
                                            additive: 300
                                        }
                                    ]
                                }
                            }
                        },
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "water_magic",
                                            multiply: 20,
                                            additive: 300
                                        }
                                    ]
                                },
                                delay: 2,
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: {
                                            x: 3,
                                            y: 3,
                                            z: 3
                                        },
                                        include_actor: true,
                                        include_source: true,
                                        offset: {
                                            x: 0,
                                            y: 1.5,
                                            z: 0
                                        },
                                        impact: {
                                            id: magicFunction.bouncingMovement,
                                            modifier: {
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Creates a blob of resilient water that acts as a bouncy surface preventing fall damage and launching entities upward"
    },
    "toxic_flood": {
        name: "Toxic Flood",
        path: "textures/ui/magic_list/toxic_flood",
        attribute: [ "transmutation", "destruction", "dark", "water" ],
        grade: "advance",
        type: "curse",
        cast_duration: 18,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 26,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:magic_orb_dummy",
            deadzone: 2,
            power: 0.75,
            duration: 30,
            ongoing: {
                id: magicFunction.summonAtFloor,
                delay: 3,
                modifier: {
                    type: "amw:magic_orb_dummy",
                    spell: {
                        id: magicFunction.createSourceDummy,
                        modifier: {
                            spell: {
                                id: magicFunction.castMultipleSpell,
                                modifier: {
                                    spell: [
                                        {
                                            id: magicFunction.createParticle,
                                            modifier: {
                                                particle: "magic:floor_smoke",
                                                data: [
                                                    {
                                                        name: "color",
                                                        data: {
                                                            red: 0.4,
                                                            green: 0.84,
                                                            blue: 0.45
                                                        }
                                                    },
                                                    {
                                                        name: "modifier",
                                                        data: {
                                                            x: 4,
                                                            y: 40,
                                                            z: 2
                                                        }
                                                    }
                                                ]
                                            }
                                        },
                                        {
                                            id: magicFunction.burstCast,
                                            modifier: {
                                                duration: 600,
                                                delay: 20,
                                                spell: {
                                                    id: magicFunction.distanceTarget,
                                                    modifier: {
                                                        distance: 4,
                                                        impact: {
                                                            id: magicFunction.toxicEffect,
                                                            modifier: {
                                                                strength: {
                                                                    to_int: true,
                                                                    magic_attributes: [
                                                                        {
                                                                            magic_type: "water_magic",
                                                                            multiply: 1,
                                                                            additive: 0
                                                                        }
                                                                    ]
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    ]
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Projects a wave of toxic magic in front of the caster creating a pool that poisons entities standing in it"
    },
    "toxic_step": {
        name: "Toxic Step",
        path: "textures/ui/magic_list/toxic_step",
        attribute: [ "transmutation", "destruction", "dark", "water" ],
        grade: "intermediate",
        type: "curse",
        cast_duration: 15,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 30,
        function: magicFunction.burstCast,
        modifier: {
            enable_cooldown: true,
            duration: {
                magic_attributes: [
                    {
                        magic_type: "water_magic",
                        multiply: 20,
                        additive: 300
                    }
                ]
            },
            delay: 4,
            spell: {
                id: magicFunction.sourceTest,
                modifier: {
                    is_on_ground: true,
                    velocity: {
                        operator: ">",
                        value: 0.1
                    },
                    spell: {
                        id: magicFunction.createSourceDummy,
                        modifier: {
                            spell: {
                                id: magicFunction.castMultipleSpell,
                                modifier: {
                                    spell: [
                                        {
                                            id: magicFunction.createParticle,
                                            modifier: {
                                                particle: "magic:floor_smoke",
                                                data: [
                                                    {
                                                        name: "color",
                                                        data: {
                                                            red: 0.4,
                                                            green: 0.84,
                                                            blue: 0.45
                                                        }
                                                    },
                                                    {
                                                        name: "modifier",
                                                        data: {
                                                            x: 1,
                                                            y: 6,
                                                            z: 1
                                                        }
                                                    }
                                                ]
                                            }
                                        },
                                        {
                                            id: magicFunction.burstCast,
                                            modifier: {
                                                duration: 100,
                                                delay: 20,
                                                spell: {
                                                    id: magicFunction.distanceTarget,
                                                    modifier: {
                                                        distance: 2,
                                                        impact: {
                                                            id: magicFunction.toxicEffect,
                                                            modifier: {
                                                                strength: {
                                                                    to_int: true,
                                                                    magic_attributes: [
                                                                        {
                                                                            magic_type: "water_magic",
                                                                            multiply: 1,
                                                                            additive: 0
                                                                        }
                                                                    ]
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    ]
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Leaves a trail of poisonous residue on the ground as the caster moves harming pursuing entities"
    },
    "blood_pool": {
        name: "Blood Pool",
        path: "textures/ui/magic_list/blood_pool",
        attribute: [ "transmutation", "dark", "water" ],
        grade: "advance",
        type: "create",
        cast_duration: 28,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 48,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "blood_pool_control",
                        restart_cluster: true,
                        duration: 480
                    }
                },
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "blood_pool",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "dark_magic",
                                    multiply: 0,
                                    additive: 500
                                },
                                {
                                    magic_type: "dark_magic",
                                    multiply: -50,
                                    additive: 500,
                                    min: 0
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castSpellAtView,
                    modifier: {
                        range: 32,
                        impact: {
                            id: magicFunction.iterationCast,
                            modifier: {
                                iteration: 12,
                                spell: {
                                    id: magicFunction.castRandomLocationSpell,
                                    modifier: {
                                        size: { x: 6, y: 0, z: 6 },
                                        offset: { x: 0, y: 6, z: 0 },
                                        strength: 1,
                                        spell: {
                                            id: magicFunction.castAtFloor,
                                            modifier: {
                                                spell: {
                                                    id: magicFunction.castMultipleSpell,
                                                    modifier: {
                                                        spell: [
                                                            {
                                                                id: magicFunction.createParticle,
                                                                modifier: {
                                                                    particle: "magic:floor_smoke",
                                                                    data: [
                                                                        {
                                                                            name: "color",
                                                                            data: {
                                                                                red: 0.7,
                                                                                green: 0.083,
                                                                                blue: 0.05
                                                                            }
                                                                        },
                                                                        {
                                                                            name: "modifier",
                                                                            data: {
                                                                                x: 4,
                                                                                y: 18,
                                                                                z: 2.5
                                                                            }
                                                                        }
                                                                    ]
                                                                }
                                                            },
                                                            {
                                                                id: magicFunction.burstCast,
                                                                modifier: {
                                                                    duration: 350,
                                                                    delay: 4,
                                                                    spell: {
                                                                        id: magicFunction.distanceTarget,
                                                                        modifier: {
                                                                            distance: 4,
                                                                            include_source: false,
                                                                            offset: {
                                                                                x: 0,
                                                                                y: 1,
                                                                                z: 0
                                                                            },
                                                                            impact: {
                                                                                id: magicFunction.addSingleScanEntity,
                                                                                modifier: {
                                                                                    cluster_name: "blood_pool_control",
                                                                                    duration: 50
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        ]
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                {
                    id: magicFunction.burstCast,
                    modifier: {
                        duration: 350,
                        delay: 3,
                        spell: {
                            id: magicFunction.castAtScanEntity,
                            modifier: {
                                cluster_name: "blood_pool_control",
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.damageToSource,
                                                modifier: {
                                                    strength: 1
                                                }
                                            },
                                            {
                                                id: magicFunction.castAtFloor,
                                                modifier: {
                                                    spell: {
                                                        id: magicFunction.castMultipleSpell,
                                                        modifier: {
                                                            spell: [
                                                                {
                                                                    id: magicFunction.createParticle,
                                                                    modifier: {
                                                                        particle: "magic:floor_smoke",
                                                                        data: [
                                                                            {
                                                                                name: "color",
                                                                                data: {
                                                                                    red: 0.7,
                                                                                    green: 0.083,
                                                                                    blue: 0.05
                                                                                }
                                                                            },
                                                                            {
                                                                                name: "modifier",
                                                                                data: {
                                                                                    x: 2,
                                                                                    y: 5,
                                                                                    z: 1
                                                                                }
                                                                            }
                                                                        ]
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.burstCast,
                                                                    modifier: {
                                                                        duration: 100,
                                                                        delay: 8,
                                                                        spell: {
                                                                            id: magicFunction.distanceTarget,
                                                                            modifier: {
                                                                                distance: 2,
                                                                                include_source: false,
                                                                                offset: {
                                                                                    x: 0,
                                                                                    y: 1,
                                                                                    z: 0
                                                                                },
                                                                                impact: {
                                                                                    id: magicFunction.addSingleScanEntity,
                                                                                    modifier: {
                                                                                        cluster_name: "blood_pool_control",
                                                                                        duration: 50
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Creates a pool of cursed blood that drains the health of entities within it. The pool expands as it drains more health"
    },
    "tentacle_area": {
        name: "Tentacle Area",
        path: "textures/ui/magic_list/tentacle_area",
        attribute: [ "transmutation", "dark" ],
        grade: "advance",
        type: "curse",
        cast_duration: 28,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 36,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 72,
            impact: {
                id: magicFunction.castRandomSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "X", "O" , "X" , "O" ],
                                    [ "O", "O", "O" , "O" , "X" ],
                                    [ "X", "O", "X" , "X" , "O" ],
                                    [ "O", "O", "O" , "O" , "X" ],
                                    [ "O", "X", "O" , "O" , "O" ]
                                ],
                                gap: Math.random()*2+1.5,
                                ancor: [ 2, 2 ],
                                focus: { x: 0, y: -1, z: 0 },
                                offset: { x: 0, y: 8, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "amw:tentacle",
                                        source_target: "summon",
                                        spell: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.castRandomLocationSpell,
                                                        modifier: {
                                                            size: { x: 4, y: 0, z: 4 },
                                                            offset: { x: 0, y: 6, z: 0 },
                                                            strength: 1,
                                                            spell: {
                                                                id: magicFunction.castAtFloor,
                                                                modifier: {
                                                                    spell: {
                                                                        id: magicFunction.createParticle,
                                                                        modifier: {
                                                                            particle: "magic:tentacle_shadow",
                                                                            data: [
                                                                                {
                                                                                    name: "duration",
                                                                                    data: 5
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.createParticle,
                                                        modifier: {
                                                            particle: "magic:floor_smoke",
                                                            data: [
                                                                {
                                                                    name: "color",
                                                                    data: {
                                                                        red: 0.35,
                                                                        green: 0.3,
                                                                        blue: 0.5
                                                                    }
                                                                },
                                                                {
                                                                    name: "modifier",
                                                                    data: {
                                                                        x: 5,
                                                                        y: 7,
                                                                        z: 3
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.burstCast,
                                                        modifier: {
                                                            duration: 120,
                                                            delay: 2,
                                                            spell: {
                                                                id: magicFunction.distanceTarget,
                                                                modifier: {
                                                                    distance: 4,
                                                                    include_source: false,
                                                                    offset: {
                                                                        x: 0,
                                                                        y: 0,
                                                                        z: 0
                                                                    },
                                                                    impact: {
                                                                        id: magicFunction.tentacleEffect,
                                                                        modifier: {
                                                                            strength: 2
                                                                        }
                                                                    }
                                                                }
                                                            },
                                                            stop_spell: {
                                                                id: magicFunction.despawnTarget,
                                                                modifier: {
                                                                }
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "X", "O" , "X" , "O" ],
                                    [ "O", "O", "X" , "O" , "X" ],
                                    [ "X", "O", "O" , "X" , "O" ],
                                    [ "O", "X", "O" , "O" , "O" ],
                                    [ "O", "O", "X" , "O" , "X" ]
                                ],
                                gap: Math.random()*2+1.5,
                                ancor: [ 2, 2 ],
                                focus: { x: 0, y: -1, z: 0 },
                                offset: { x: 0, y: 8, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "amw:tentacle",
                                        source_target: "summon",
                                        spell: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.castRandomLocationSpell,
                                                        modifier: {
                                                            size: { x: 4, y: 0, z: 4 },
                                                            offset: { x: 0, y: 6, z: 0 },
                                                            strength: 1,
                                                            spell: {
                                                                id: magicFunction.castAtFloor,
                                                                modifier: {
                                                                    spell: {
                                                                        id: magicFunction.createParticle,
                                                                        modifier: {
                                                                            particle: "magic:tentacle_shadow",
                                                                            data: [
                                                                                {
                                                                                    name: "duration",
                                                                                    data: 5
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.createParticle,
                                                        modifier: {
                                                            particle: "magic:floor_smoke",
                                                            data: [
                                                                {
                                                                    name: "color",
                                                                    data: {
                                                                        red: 0.35,
                                                                        green: 0.3,
                                                                        blue: 0.5
                                                                    }
                                                                },
                                                                {
                                                                    name: "modifier",
                                                                    data: {
                                                                        x: 5,
                                                                        y: 7,
                                                                        z: 3
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.burstCast,
                                                        modifier: {
                                                            duration: 120,
                                                            delay: 2,
                                                            spell: {
                                                                id: magicFunction.distanceTarget,
                                                                modifier: {
                                                                    distance: 4,
                                                                    include_source: false,
                                                                    offset: {
                                                                        x: 0,
                                                                        y: 0,
                                                                        z: 0
                                                                    },
                                                                    impact: {
                                                                        id: magicFunction.tentacleEffect,
                                                                        modifier: {
                                                                            strength: 2
                                                                        }
                                                                    }
                                                                }
                                                            },
                                                            stop_spell: {
                                                                id: magicFunction.despawnTarget,
                                                                modifier: {
                                                                }
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "X", "O" , "O" , "X" ],
                                    [ "O", "O", "X" , "O" , "O" ],
                                    [ "X", "O", "O" , "O" , "X" ],
                                    [ "O", "O", "X" , "O" , "O" ],
                                    [ "O", "X", "O" , "X" , "O" ]
                                ],
                                gap: Math.random()*2+1.5,
                                ancor: [ 2, 2 ],
                                focus: { x: 0, y: -1, z: 0 },
                                offset: { x: 0, y: 8, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "amw:tentacle",
                                        source_target: "summon",
                                        spell: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.castRandomLocationSpell,
                                                        modifier: {
                                                            size: { x: 4, y: 0, z: 4 },
                                                            offset: { x: 0, y: 6, z: 0 },
                                                            strength: 1,
                                                            spell: {
                                                                id: magicFunction.castAtFloor,
                                                                modifier: {
                                                                    spell: {
                                                                        id: magicFunction.createParticle,
                                                                        modifier: {
                                                                            particle: "magic:tentacle_shadow",
                                                                            data: [
                                                                                {
                                                                                    name: "duration",
                                                                                    data: 5
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.createParticle,
                                                        modifier: {
                                                            particle: "magic:floor_smoke",
                                                            data: [
                                                                {
                                                                    name: "color",
                                                                    data: {
                                                                        red: 0.35,
                                                                        green: 0.3,
                                                                        blue: 0.5
                                                                    }
                                                                },
                                                                {
                                                                    name: "modifier",
                                                                    data: {
                                                                        x: 5,
                                                                        y: 7,
                                                                        z: 3
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.burstCast,
                                                        modifier: {
                                                            duration: 120,
                                                            delay: 2,
                                                            spell: {
                                                                id: magicFunction.distanceTarget,
                                                                modifier: {
                                                                    distance: 4,
                                                                    include_source: false,
                                                                    offset: {
                                                                        x: 0,
                                                                        y: 0,
                                                                        z: 0
                                                                    },
                                                                    impact: {
                                                                        id: magicFunction.tentacleEffect,
                                                                        modifier: {
                                                                            strength: 2
                                                                        }
                                                                    }
                                                                }
                                                            },
                                                            stop_spell: {
                                                                id: magicFunction.despawnTarget,
                                                                modifier: {
                                                                }
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Summons a area of grasping tentacles from the ground that inflict damage over 6 seconds"
    },
    "tentacle": {
        name: "Tentacle",
        path: "textures/ui/magic_list/tentacle",
        attribute: [ "transmutation", "dark" ],
        grade: "intermediate",
        type: "curse",
        cast_duration: 13,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 26,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 72,
            impact: {
                id: magicFunction.summonAtFloor,
                modifier: {
                    type: "amw:tentacle",
                    source_target: "summon",
                    spell: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.iterationCast,
                                    modifier: {
                                        iteration: 3,
                                        spell: {
                                            id: magicFunction.castRandomLocationSpell,
                                            modifier: {
                                                size: { x: 4, y: 0, z: 4 },
                                                offset: { x: 0, y: 6, z: 0 },
                                                strength: 1,
                                                spell: {
                                                    id: magicFunction.castAtFloor,
                                                    modifier: {
                                                        spell: {
                                                            id: magicFunction.createParticle,
                                                            modifier: {
                                                                particle: "magic:tentacle_shadow",
                                                                data: [
                                                                    {
                                                                        name: "duration",
                                                                        data: 5
                                                                    }
                                                                ]
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                {
                                    id: magicFunction.createParticle,
                                    modifier: {
                                        particle: "magic:floor_smoke",
                                        data: [
                                            {
                                                name: "color",
                                                data: {
                                                    red: 0.35,
                                                    green: 0.3,
                                                    blue: 0.5
                                                }
                                            },
                                            {
                                                name: "modifier",
                                                data: {
                                                    x: 5,
                                                    y: 7,
                                                    z: 3
                                                }
                                            }
                                        ]
                                    }
                                },
                                {
                                    id: magicFunction.burstCast,
                                    modifier: {
                                        duration: 120,
                                        delay: 2,
                                        spell: {
                                            id: magicFunction.distanceTarget,
                                            modifier: {
                                                distance: 4,
                                                include_source: false,
                                                offset: {
                                                    x: 0,
                                                    y: 0,
                                                    z: 0
                                                },
                                                impact: {
                                                    id: magicFunction.tentacleEffect,
                                                    modifier: {
                                                        strength: 2
                                                    }
                                                }
                                            }
                                        },
                                        stop_spell: {
                                            id: magicFunction.despawnTarget,
                                            modifier: {
                                            }
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Summons a single damaging tentacle from the ground at the target location that attacks for 6 seconds"
    },
    "leviathan_aura": {
        name: "Leviathan Aura",
        path: "textures/ui/magic_list/leviathan_aura",
        attribute: [ "transmutation", "water" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 40,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 20,
        function: magicFunction.createSourceDummy,
        modifier: {
            head_location: true,
            spell: {
                id: magicFunction.burstCast,
                modifier: {
                    duration: {
                        magic_attributes: [
                            {
                                magic_type: "water_magic",
                                multiply: 10,
                                additive: 20
                            }
                        ]
                    },
                    spell: {
                        delay: 10,
                        id: magicFunction.castSpellOrb,
                        modifier: {
                            type: "amw:leviathan_aura",
                            power: 0.75,
                            duration: {
                                magic_attributes: [
                                    {
                                        magic_type: "water_magic",
                                        multiply: 10,
                                        additive: 40
                                    }
                                ]
                            },
                            ongoing: {
                                id: magicFunction.distanceTarget,
                                modifier: {
                                    distance: 2,
                                    impact: {
                                        id: magicFunction.castMultipleSpell,
                                        modifier: {
                                            spell: [
                                                {
                                                    id: magicFunction.damageToSource,
                                                    modifier: {
                                                        strength: 1
                                                    }
                                                },
                                                {
                                                    id: magicFunction.setKnockbackToTarget,
                                                    modifier: {
                                                        target: "source",
                                                        inverse: true,
                                                        strength: 3
                                                    }
                                                }
                                            ]
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Surrounds the caster with the intimidating and protective aura of a leviathan"
    },
    "multiple_fire_bullet": {
        name: "Multiple Fire Bullet",
        path: "textures/ui/magic_list/multiple_fire_bullet",
        attribute: [ "transmutation", "fire" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 30,
        function: magicFunction.castRotatedSpell,
        modifier: {
            count: {
                magic_attributes: [
                    {
                        magic_type: "fire_magic",
                        multiply: 1,
                        additive: 3
                    }
                ]
            },
            degree: 30,
            distance: 0.15,
            axis: "y",
            spell: {
                id: magicFunction.castSpellOrb,
                modifier: {
                    type: "amw:magic_orb<hard_fire_orb>",
                    power: {
                        magic_attributes: [
                            {
                                magic_type: "fire_magic",
                                multiply: 0.1,
                                additive: 0.1
                            }
                        ]
                    },
                    duration: 100,
                    particles: "magic:fireball_effect",
                    ongoing: {
                        id: magicFunction.distanceTarget,
                        particles: "magic:fire_impact",
                        modifier: {
                            distance: 1.6,
                            impact: {
                                id: magicFunction.setFire,
                                modifier: {
                                    strength: 4
                                }
                            }
                        }
                    },
                    impact: {
                        id: magicFunction.distanceTarget,
                        particles: "magic:fire_impact",
                        modifier: {
                            distance: 2,
                            impact: {
                                id: magicFunction.setFire,
                                modifier: {
                                    strength: 4
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Fires a spread of multiple fire projectiles in a fan pattern"
    },
    "void_swarm": {
        name: "Void Swarm",
        path: "textures/ui/magic_list/void_swarm",
        attribute: [ "creation", "void" ],
        grade: "advance",
        type: "create",
        cast_duration: 40,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 23,
        function: magicFunction.burstCast,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "void_magic",
                        multiply: 5,
                        additive: 10
                    }
                ]
            },
            delay: 5,
            enable_cooldown: true,
            can_cancel: true,
            use_animation: true,
            force_slot: true,
            spell: {
                id: magicFunction.castRotatedSpell,
                modifier: {
                    count: 3,
                    degree: 30,
                    distance: 0.15,
                    axis: "y",
                    spell: {
                        id: magicFunction.castRandomRotatedSpell,
                        modifier: {
                            strength: 0.015,
                            head_location: true,
                            spell: {
                                id: magicFunction.castProjectile,
                                modifier: {
                                    type: "amw:magic_orb<hard_void_orb>",
                                    power: 0.15,
                                    despawn: 1000,
                                    spell: {
                                        id: magicFunction.castMultipleSpell,
                                        modifier: {
                                            spell: [
                                                {
                                                    id: magicFunction.changeProjectileComponents,
                                                    modifier: {
                                                        gravity: 0.0,
                                                        air_inertia: 1.0
                                                    }
                                                },
                                                {
                                                    id: magicFunction.setBounceProjectile,
                                                    modifier: {
                                                        max_step: 16
                                                    }
                                                },
                                                {
                                                    id: magicFunction.projectileHitCast,
                                                    modifier: {
                                                        hit_type: "entity",
                                                        impact: {
                                                            id: magicFunction.damageToSource,
                                                            modifier: {
                                                                strength: 2
                                                            }
                                                        }
                                                    }
                                                }
                                            ]
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Conjures a swarm of void energy orbs that bounce erratically and damage entities they touch"
    },
    "arrow_burst": {
        name: "Arrow Burst",
        path: "textures/ui/magic_list/arrow_burst",
        attribute: [ "creation", "nature" ],
        grade: "intermediate",
        type: "combat",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 13,
        function: magicFunction.castRotatedSpell,
        modifier: {
            count: {
                magic_attributes: [
                    {
                        magic_type: "nature_magic",
                        multiply: 1,
                        additive: 2
                    }
                ]
            },
            degree: {
                magic_attributes: [
                    {
                        magic_type: "nature_magic",
                        multiply: 1,
                        additive: 10
                    }
                ]
            },
            distance: 0.05,
            axis: "y",
            spell: {
                id: magicFunction.castRandomRotatedSpell,
                modifier: {
                    strength: 0.075,
                    head_location: true,
                    spell: {
                        id: magicFunction.castProjectile,
                        modifier: {
                            type: "amw:magic_arrow",
                            power: {
                                magic_attributes: [
                                    {
                                        magic_type: "fire_magic",
                                        multiply: 0.15,
                                        additive: 1.3
                                    }
                                ]
                            },
                            despawn: 150
                        }
                    }
                }
            }
        },
        description: "Fires a dense cluster of arrows in a wide spread from the caster's position"
    },
    "burst_of_light": {
        name: "Burst Of Light",
        path: "textures/ui/magic_list/burst_of_light",
        attribute: [ "transmutation", "light" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 20,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 24,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castRotatedSpell,
                    modifier: {
                        count: 10,
                        degree: 360,
                        distance: 0.5,
                        axis: "y",
                        reset_axis: "x",
                        offset: {
                            x: 0, 
                            y: -0.6,
                            z: 0
                        },
                        spell: {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 4,
                                delay: 0,
                                spell: {
                                    id: magicFunction.castSpellAtView,
                                    modifier: {
                                        range: 16,
                                        impact: {
                                            id: magicFunction.lightBeam,
                                            modifier: {
                                                strength: 6
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                {
                    id: magicFunction.castRotatedSpell,
                    modifier: {
                        count: 24,
                        degree: 360,
                        distance: 0.5,
                        axis: "y",
                        reset_axis: "x",
                        offset: {
                            x: 0, 
                            y: -0.2,
                            z: 0
                        },
                        spell: {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 14,
                                delay: 0,
                                spell: {
                                    id: magicFunction.castSpellAtView,
                                    modifier: {
                                        range: 6,
                                        impact: {
                                            id: magicFunction.lightBeam,
                                            modifier: {
                                                strength: 9
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                {
                    id: magicFunction.castRotatedSpell,
                    modifier: {
                        count: 16,
                        degree: 360,
                        distance: 0.5,
                        axis: "y",
                        reset_axis: "x",
                        offset: {
                            x: 0, 
                            y: -0.8,
                            z: 0
                        },
                        spell: {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 14,
                                delay: 0,
                                spell: {
                                    id: magicFunction.castSpellAtView,
                                    modifier: {
                                        range: 8,
                                        impact: {
                                            id: magicFunction.lightBeam,
                                            modifier: {
                                                strength: 7
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Releases an expanding ring of blinding light around the caster damaging undead and repelling entities"
    },
    "meteor_rain": {
        name: "Meteor Rain",
        path: "textures/ui/magic_list/meteor_rain",
        attribute: [ "transmutation", "fire" ],
        grade: "advance",
        type: "create",
        cast_duration: 20,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 50,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 48,
            impact: {
                id: magicFunction.sequenceCast,
                modifier: {
                    delay: 10,
                    enable_cooldown: true,
                    spell: [
                        {
                            id: magicFunction.createCircleBlastFromSource,
                            modifier: {
                                r: 1,
                                g: 1,
                                b: 1,
                                a: 0.5,
                                size: 15,
                                duration: 2,
                                offset: {x: 0, y: 1.1, z: 0}
                            }
                        },
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "fire_magic",
                                            multiply: 20,
                                            additive: 180
                                        }
                                    ]
                                },
                                delay: {
                                    magic_attributes: [
                                        {
                                            magic_type: "fire_magic",
                                            multiply: -1,
                                            additive: 10
                                        }
                                    ]
                                },
                                enable_cooldown: true,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.castRandomSpell,
                                                modifier: {
                                                    spell: [
                                                        {
                                                            id: magicFunction.castMultipleLocation,
                                                            modifier: {
                                                                formation: [
                                                                    [ "O", "O", "O", "O", "O" ],
                                                                    [ "O", "O", "O", "O", "O" ],
                                                                    [ "X", "O", "O", "O", "O" ],
                                                                    [ "O", "O", "O", "O", "O" ],
                                                                    [ "O", "X", "O", "X", "O" ]
                                                                ],
                                                                gap: 4,
                                                                ancor: [ 3, 3 ],
                                                                focus: { x: Math.random() * 10 - 5, y: -40, z: Math.random() * 10 - 5 },
                                                                offset: { x: Math.random() * 10 - 5, y: 20, z: Math.random() * 10 - 5 },
                                                                impact: {
                                                                    id: magicFunction.castProjectile,
                                                                    modifier: {
                                                                        type: "amw:magic_fireball",
                                                                        power: Math.random() * 0.7 + 0.3
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        {
                                                            id: magicFunction.castMultipleLocation,
                                                            modifier: {
                                                                formation: [
                                                                    [ "O", "O", "O", "X", "O" ],
                                                                    [ "O", "O", "O", "O", "O" ],
                                                                    [ "X", "O", "X", "O", "O" ],
                                                                    [ "O", "O", "O", "O", "O" ],
                                                                    [ "O", "X", "O", "O", "O" ]
                                                                ],
                                                                gap: 4,
                                                                ancor: [ 3, 3 ],
                                                                focus: { x: Math.random() * 10 - 5, y: -40, z: Math.random() * 10 - 5 },
                                                                offset: { x: Math.random() * 10 - 5, y: 20, z: Math.random() * 10 - 5 },
                                                                impact: {
                                                                    id: magicFunction.castProjectile,
                                                                    modifier: {
                                                                        type: "amw:magic_fireball",
                                                                        power: Math.random() * 0.5 + 0.5
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        {
                                                            id: magicFunction.castMultipleLocation,
                                                            modifier: {
                                                                formation: [
                                                                    [ "O", "O", "X", "O", "O" ],
                                                                    [ "X", "O", "O", "O", "O" ],
                                                                    [ "O", "O", "O", "O", "X" ],
                                                                    [ "O", "O", "O", "O", "O" ],
                                                                    [ "O", "O", "X", "O", "O" ]
                                                                ],
                                                                gap: 4,
                                                                ancor: [ 3, 3 ],
                                                                focus: { x: Math.random() * 10 - 5, y: -40, z: Math.random() * 10 - 5 },
                                                                offset: { x: Math.random() * 10 - 5, y: 20, z: Math.random() * 10 - 5 },
                                                                impact: {
                                                                    id: magicFunction.castProjectile,
                                                                    modifier: {
                                                                        type: "amw:magic_fireball",
                                                                        power: Math.random() * 0.4 + 0.6
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        {
                                                            id: magicFunction.castMultipleLocation,
                                                            modifier: {
                                                                formation: [
                                                                    [ "X", "O", "O", "O", "O" ],
                                                                    [ "O", "O", "O", "X", "O" ],
                                                                    [ "O", "X", "O", "O", "O" ],
                                                                    [ "O", "O", "O", "O", "O" ],
                                                                    [ "X", "O", "O", "O", "O" ]
                                                                ],
                                                                gap: 4,
                                                                ancor: [ 3, 3 ],
                                                                focus: { x: Math.random() * 10 - 5, y: -40, z: Math.random() * 10 - 5 },
                                                                offset: { x: Math.random() * 10 - 5, y: 20, z: Math.random() * 10 - 5 },
                                                                impact: {
                                                                    id: magicFunction.castProjectile,
                                                                    modifier: {
                                                                        type: "amw:magic_fireball",
                                                                        power: Math.random() * 0.6 + 0.4
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    ]
                                                }
                                            },
                                            {
                                                id: magicFunction.setCameraShake,
                                                modifier: {
                                                    radius: 32,
                                                    duration: 10,
                                                    strength: 0.01
                                                }
                                            }
                                        ]
                                    }
                                },
                                stop_spell: {
                                    id: magicFunction.setCameraShake,
                                    modifier: {
                                        radius: 32,
                                        duration: 40,
                                        strength: 0.1
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Summons a rain of destructive meteors from the sky that fall for 11 seconds"
    },
    "scorch": {
        name: "Scorch",
        path: "textures/ui/magic_list/scorch",
        attribute: [ "transmutation", "fire" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 20,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 15,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 96,
            create_new_source: true,
            impact: {
                id: magicFunction.sequenceCast,
                modifier: {
                    delay: 5,
                    enable_cooldown: true,
                    spell: [
                        {
                            id: magicFunction.createCircleBlastFromSource,
                            modifier: {
                                r: 0.71,
                                g: 0.29,
                                b: 0.05,
                                a: 0.5,
                                size: {
                                    magic_attributes: [
                                        {
                                            magic_type: "fire_magic",
                                            multiply: 0.5,
                                            additive: 1
                                        }
                                    ]
                                },
                                duration: 0.5,
                                offset: {x: 0, y: 0.2, z: 0}
                            }
                        },
                        {
                            id: magicFunction.distanceTarget,
                            modifier: {
                                distance: {
                                    magic_attributes: [
                                        {
                                            magic_type: "fire_magic",
                                            multiply: 0.25,
                                            additive: 4
                                        }
                                    ]
                                },
                                impact: {
                                    id: magicFunction.setFire,
                                    modifier: {
                                        strength: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "fire_magic",
                                                    multiply: 2,
                                                    additive: 3
                                                }
                                            ]
                                        }
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.createParticle,
                            modifier: {
                                particle: "magic:magic_swirl",
                                offset: {
                                    x: 0,
                                    y: 1,
                                    z: 0
                                },
                                data: [
                                    {
                                        name: "modifier",
                                        data: {
                                            x: 5,
                                            y: 0.4,
                                            z: 0
                                        }
                                    },
                                    {
                                        name: "color",
                                        data: {
                                            red: 0.71,
                                            green: 0.29,
                                            blue: 0.05,
                                            alpha: 1.0
                                        }
                                    }
                                ]
                            }
                        }
                    ]
                }
            }
        },
        description: "Ignites the ground near the caster creating a zone of fire and heat"
    },
    "lightning_bolt": {
        name: "Lightning Bolt",
        path: "textures/ui/magic_list/lightning_bolt",
        attribute: [ "transmutation", "thunder" ],
        grade: "basic",
        type: "create",
        cast_duration: 15,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 11,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 96,
            impact: {
                id: magicFunction.sequenceCast,
                modifier: {
                    delay: 10,
                    enable_cooldown: true,
                    spell: [
                        {
                            id: magicFunction.createCircleBlastFromSource,
                            modifier: {
                                r: 1,
                                g: 1,
                                b: 1,
                                a: 0.5,
                                size: 3,
                                duration: 0.9,
                                offset: {x: 0, y: 0.2, z: 0}
                            }
                        },
                        {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.lightning,
                                        modifier: {
                                        }
                                    },
                                    {
                                        id: magicFunction.setCameraShake,
                                        modifier: {
                                            radius: 16,
                                            duration: 10,
                                            strength: 0.1
                                        }
                                    }
                                ]
                            }
                        }
                    ]
                }
            }
        },
        description: "Calls down a single precise bolt of lightning at the targeted location"
    },
    "sacred_hammer": {
        name: "Sacred Hammer",
        path: "textures/ui/magic_list/sacred_hammer",
        attribute: [ "conjuration", "creation", "thunder" ],
        grade: "advance",
        type: "summon",
        cast_duration: 35,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 31,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "mjolnir_control",
                        restart_cluster: true,
                        duration: 600
                    }
                },
                {
                    id: magicFunction.summonAtLocation,
                    modifier: {
                        type: "amw:mjolnir",
                        despawn: 600,
                        spell: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.addSingleScanEntity,
                                        modifier: {
                                            cluster_name: "mjolnir_control",
                                            duration: 599
                                        }
                                    },
                                    {
                                        id: magicFunction.burstCast,
                                        modifier: {
                                            duration: 599,
                                            delay: 20,
                                            spell: {
                                                id: magicFunction.castMultipleSpell,
                                                modifier: {
                                                    spell: [
                                                        {
                                                            id: magicFunction.distanceTarget,
                                                            modifier: {
                                                                distance: 6,
                                                                exclude_families: [ "inanimate" ],
                                                                impact: {
                                                                    id: magicFunction.thunderStreak,
                                                                    modifier: {
                                                                        strength: {
                                                                            magic_attributes: [
                                                                                {
                                                                                    magic_type: "thunder_magic",
                                                                                    multiply: 2,
                                                                                    additive: 1
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        },
                                                        {
                                                            id: magicFunction.lookAtVelocity,
                                                            modifier: {}
                                                        },
                                                        {
                                                            id: magicFunction.createParticle,
                                                            modifier: {
                                                                particle: "magic:lightning_cast_impact"
                                                            }
                                                        }
                                                    ]
                                                }
                                            }
                                        }
                                    }
                                ]
                            }
                        }
                    }
                },
                {
                    id: magicFunction.burstCast,
                    modifier: {
                        duration: 599,
                        enable_cooldown: true,
                        force_slot: false,
                        spell: {
                            id: magicFunction.castSpellAtView,
                            modifier: {
                                range: 64,
                                create_new_source: true,
                                impact: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        single_scan: true,
                                        distance: 8,
                                        exclude_families: [ "inanimate" ],
                                        impact: {
                                            id: magicFunction.castAtScanEntity,
                                            modifier: {
                                                cluster_name: "mjolnir_control",
                                                spell: {
                                                    id: magicFunction.setKnockbackToTarget,
                                                    modifier: {
                                                        target: "source",
                                                        strength: 1.8,
                                                        offset: {
                                                            x: 0,
                                                            y: 3,
                                                            z: 0
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                        empty_spell: {
                                            id: magicFunction.castAtActor,
                                            modifier: {
                                                spell: {
                                                    id: magicFunction.castMultipleLocation,
                                                    modifier: {
                                                        formation: [
                                                            [ "X" ]
                                                        ],
                                                        gap: 2,
                                                        ancor: [ 1, 1 ],
                                                        focus: { x: 0, y: 1, z: 0 },
                                                        offset: { x: 3, y: 1, z: -2 },
                                                        impact: {
                                                            id: magicFunction.castAtScanEntity,
                                                            modifier: {
                                                                cluster_name: "mjolnir_control",
                                                                spell: {
                                                                    id: magicFunction.setKnockbackToTarget,
                                                                    modifier: {
                                                                        target: "source",
                                                                        strength: 0.5,
                                                                        deadzone: 0.2
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        stop_spell: {
                            id: magicFunction.castAtScanEntity,
                            modifier: {
                                cluster_name: "mjolnir_control",
                                spell: {
                                    id: magicFunction.despawnTarget,
                                    modifier: {}
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Summons the mighty Mjolnir beside the caster for 30 seconds. It can be commanded to strike distant targets with lightning"
    },
    "thunder_streak": {
        name: "Thunder Streak",
        path: "textures/ui/magic_list/thunder_streak",
        attribute: [ "transmutation", "thunder" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 21,
        function: magicFunction.sequenceCast,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "thunder_streak_chain",
                        restart_cluster: true,
                        duration: 15
                    }
                },
                {
                    id: magicFunction.distanceTarget,
                    modifier: {
                        distance: 6,
                        impact: {
                            id: magicFunction.sourceTest,
                            modifier: {
                                exclude_types: [ "minecraft:item", "minecraft:xp_orb" ],
                                single_scan: {
                                    cluster_name: "thunder_streak_chain"
                                },
                                spell: {
                                    id: magicFunction.sequenceCast,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.addSingleScan,
                                                modifier: {
                                                    cluster_name: "thunder_streak_chain"
                                                }
                                            },
                                            {
                                                id: magicFunction.thunderStreak,
                                                modifier: {
                                                    strength: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "thunder_magic",
                                                                multiply: 2,
                                                                additive: 4
                                                            }
                                                        ]
                                                    }
                                                }
                                            },
                                            {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: 6,
                                                    impact: {
                                                        id: magicFunction.sourceTest,
                                                        modifier: {
                                                            exclude_types: [ "minecraft:item", "minecraft:xp_orb" ],
                                                            single_scan: {
                                                                cluster_name: "thunder_streak_chain"
                                                            },
                                                            spell: {
                                                                id: magicFunction.sequenceCast,
                                                                modifier: {
                                                                    spell: [
                                                                        {
                                                                            id: magicFunction.addSingleScan,
                                                                            modifier: {
                                                                                cluster_name: "thunder_streak_chain"
                                                                            }
                                                                        },
                                                                        {
                                                                            id: magicFunction.thunderStreak,
                                                                            modifier: {
                                                                                strength: {
                                                                                    magic_attributes: [
                                                                                        {
                                                                                            magic_type: "thunder_magic",
                                                                                            multiply: 2,
                                                                                            additive: 3
                                                                                        }
                                                                                    ]
                                                                                }
                                                                            }
                                                                        },
                                                                        {
                                                                            id: magicFunction.distanceTarget,
                                                                            modifier: {
                                                                                distance: 6,
                                                                                impact: {
                                                                                    id: magicFunction.sourceTest,
                                                                                    modifier: {
                                                                                        exclude_types: [ "minecraft:item", "minecraft:xp_orb" ],
                                                                                        single_scan: {
                                                                                            cluster_name: "thunder_streak_chain"
                                                                                        },
                                                                                        spell: {
                                                                                            id: magicFunction.sequenceCast,
                                                                                            modifier: {
                                                                                                spell: [
                                                                                                    {
                                                                                                        id: magicFunction.addSingleScan,
                                                                                                        modifier: {
                                                                                                            cluster_name: "thunder_streak_chain"
                                                                                                        }
                                                                                                    },
                                                                                                    {
                                                                                                        id: magicFunction.thunderStreak,
                                                                                                        modifier: {
                                                                                                            strength: {
                                                                                                                magic_attributes: [
                                                                                                                    {
                                                                                                                        magic_type: "thunder_magic",
                                                                                                                        multiply: 1,
                                                                                                                        additive: 2
                                                                                                                    }
                                                                                                                ]
                                                                                                            }
                                                                                                        }
                                                                                                    },
                                                                                                    {
                                                                                                        id: magicFunction.distanceTarget,
                                                                                                        modifier: {
                                                                                                            distance: 6,
                                                                                                            impact: {
                                                                                                                id: magicFunction.sourceTest,
                                                                                                                modifier: {
                                                                                                                    exclude_types: [ "minecraft:item", "minecraft:xp_orb" ],
                                                                                                                    single_scan: {
                                                                                                                        cluster_name: "thunder_streak_chain"
                                                                                                                    },
                                                                                                                    spell: {
                                                                                                                        id: magicFunction.thunderStreak,
                                                                                                                        modifier: {
                                                                                                                            strength: {
                                                                                                                                magic_attributes: [
                                                                                                                                    {
                                                                                                                                        magic_type: "thunder_magic",
                                                                                                                                        multiply: 1,
                                                                                                                                        additive: 1
                                                                                                                                    }
                                                                                                                                ]
                                                                                                                            }
                                                                                                                        }
                                                                                                                    }
                                                                                                                }
                                                                                                            }
                                                                                                        }
                                                                                                    }
                                                                                                ]
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    ]
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Strikes a primary target with lightning which then arcs to damage additional nearby enemies"
    },
    "evoker_fang": {
        name: "Evoker Fang",
        path: "textures/ui/magic_list/evoker_fang",
        attribute: [ "creation", "conjuration", "dark" ],
        grade: "intermediate",
        type: "summon",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 24,
        function: magicFunction.castSpellInlineView,
        modifier: {
            distance: {
                magic_attributes: [
                    {
                        magic_type: "dark_magic",
                        multiply: 2,
                        additive: 12
                    }
                ]
            },
            deadzone: 2,
            gap: 1,
            spell: {
                id: magicFunction.summonAtFloor,
                delay: 0,
                modifier: {
                    type: "minecraft:evocation_fang"
                }
            }
        },
        description: "Conjures a magical fang that erupts from the ground mimicking the attack of an Evoker"
    },
    "fang_aura": {
        name: "Fang Aura",
        path: "textures/ui/magic_list/fang_aura",
        attribute: [ "creation", "conjuration", "dark", "nature" ],
        grade: "advance",
        type: "summon",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 64,
        function: magicFunction.burstCast,
        modifier: {
            delay: 36,
            duration: 720,
            enable_cooldown: true,
            force_slot: false,
            spell: {
                id: magicFunction.sequenceCast,
                modifier: {
                    delay: 2,
                    spell: [
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "X", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "X", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "X", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "X", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "X", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "X", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "X", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "X", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "X", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "X", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "X", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "X" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "X" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "X" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "X", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castMultipleLocation,
                            modifier: {
                                formation: [
                                    [ "O", "O", "O", "O", "X", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                    [ "O", "O", "O", "O", "O", "O", "O" ],
                                ],
                                gap: 1,
                                ancor: [ 4, 4 ],
                                focus: "view",
                                offset: { x: 0, y: 3, z: 0 },
                                impact: {
                                    id: magicFunction.summonAtFloor,
                                    modifier: {
                                        type: "minecraft:evocation_fang"
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Summons a protective ring of evoker fangs that erupt around the caster damaging nearby enemies"
    },
    "greater_evoker_fang": {
        name: "Greater Evoker Fang",
        path: "textures/ui/magic_list/greater_evoker_fang",
        attribute: [ "creation", "conjuration", "dark", "fire" ],
        grade: "expert",
        type: "summon",
        cast_duration: 30,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 26,
        function: magicFunction.sequenceCast,
        modifier: {
            delay: 2,
            spell: [
                {
                    id: magicFunction.castMultipleLocation,
                    modifier: {
                        formation: [
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "O", "O", "O", "X", "O", "O", "O" ],
                            [ "O", "O", "X", "O", "X", "O", "O" ],
                            [ "O", "O", "O", "X", "O", "O", "O" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                        ],
                        gap: 1.5,
                        ancor: [ 4, 4 ],
                        focus: "view",
                        offset: { x: 0, y: 3, z: 0 },
                        impact: {
                            id: magicFunction.summonAtFloor,
                            delay: 0,
                            modifier: {
                                do_not_spawn_at_actor: true,
                                type: "minecraft:evocation_fang",
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 1.5,
                                        exclude_families: [ "inanimate" ],
                                        impact: {
                                            id: magicFunction.sourceTest,
                                            modifier: {
                                                exclude_types: [ "minecraft:evocation_fang" ],
                                                spell: {
                                                    id: magicFunction.setFire,
                                                    modifier: {
                                                        strength: 5
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                {
                    id: magicFunction.castMultipleLocation,
                    modifier: {
                        formation: [
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "O", "O", "X", "X", "X", "O", "O" ],
                            [ "O", "O", "X", "O", "X", "O", "O" ],
                            [ "O", "O", "X", "X", "X", "O", "O" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                        ],
                        gap: 1.5,
                        ancor: [ 4, 4 ],
                        focus: "view",
                        offset: { x: 0, y: 3, z: 0 },
                        impact: {
                            id: magicFunction.summonAtFloor,
                            delay: 0,
                            modifier: {
                                do_not_spawn_at_actor: true,
                                type: "minecraft:evocation_fang",
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 1.5,
                                        exclude_families: [ "inanimate" ],
                                        impact: {
                                            id: magicFunction.sourceTest,
                                            modifier: {
                                                exclude_types: [ "minecraft:evocation_fang" ],
                                                spell: {
                                                    id: magicFunction.setFire,
                                                    modifier: {
                                                        strength: 5
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                {
                    id: magicFunction.castMultipleLocation,
                    modifier: {
                        formation: [
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "O", "O", "O", "X", "O", "O", "O" ],
                            [ "O", "O", "X", "O", "X", "O", "O" ],
                            [ "O", "X", "O", "O", "O", "X", "O" ],
                            [ "O", "O", "X", "O", "X", "O", "O" ],
                            [ "O", "O", "O", "X", "O", "O", "O" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                        ],
                        gap: 1.5,
                        ancor: [ 4, 4 ],
                        focus: "view",
                        offset: { x: 0, y: 3, z: 0 },
                        impact: {
                            id: magicFunction.summonAtFloor,
                            delay: 0,
                            modifier: {
                                do_not_spawn_at_actor: true,
                                type: "minecraft:evocation_fang",
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 1.5,
                                        exclude_families: [ "inanimate" ],
                                        impact: {
                                            id: magicFunction.sourceTest,
                                            modifier: {
                                                exclude_types: [ "minecraft:evocation_fang" ],
                                                spell: {
                                                    id: magicFunction.setFire,
                                                    modifier: {
                                                        strength: 5
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                {
                    id: magicFunction.castMultipleLocation,
                    modifier: {
                        formation: [
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "O", "O", "X", "X", "X", "O", "O" ],
                            [ "O", "X", "O", "O", "O", "X", "O" ],
                            [ "O", "X", "O", "O", "O", "X", "O" ],
                            [ "O", "X", "O", "O", "O", "X", "O" ],
                            [ "O", "O", "X", "X", "X", "O", "O" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                        ],
                        gap: 1.5,
                        ancor: [ 4, 4 ],
                        focus: "view",
                        offset: { x: 0, y: 3, z: 0 },
                        impact: {
                            id: magicFunction.summonAtFloor,
                            delay: 0,
                            modifier: {
                                do_not_spawn_at_actor: true,
                                type: "minecraft:evocation_fang",
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 1.5,
                                        exclude_families: [ "inanimate" ],
                                        impact: {
                                            id: magicFunction.sourceTest,
                                            modifier: {
                                                exclude_types: [ "minecraft:evocation_fang" ],
                                                spell: {
                                                    id: magicFunction.setFire,
                                                    modifier: {
                                                        strength: 5
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                {
                    id: magicFunction.castMultipleLocation,
                    modifier: {
                        formation: [
                            [ "O", "O", "O", "X", "O", "O", "O" ],
                            [ "O", "O", "X", "O", "X", "O", "O" ],
                            [ "O", "X", "O", "O", "O", "X", "O" ],
                            [ "X", "O", "O", "O", "O", "O", "X" ],
                            [ "O", "X", "O", "O", "O", "X", "O" ],
                            [ "O", "O", "X", "O", "X", "O", "O" ],
                            [ "O", "O", "O", "X", "O", "O", "O" ],
                        ],
                        gap: 1.5,
                        ancor: [ 4, 4 ],
                        focus: "view",
                        offset: { x: 0, y: 3, z: 0 },
                        impact: {
                            id: magicFunction.summonAtFloor,
                            delay: 0,
                            modifier: {
                                do_not_spawn_at_actor: true,
                                type: "minecraft:evocation_fang",
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 1.5,
                                        exclude_families: [ "inanimate" ],
                                        impact: {
                                            id: magicFunction.sourceTest,
                                            modifier: {
                                                exclude_types: [ "minecraft:evocation_fang" ],
                                                spell: {
                                                    id: magicFunction.setFire,
                                                    modifier: {
                                                        strength: 5
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                {
                    id: magicFunction.castMultipleLocation,
                    modifier: {
                        formation: [
                            [ "O", "O", "X", "X", "X", "O", "O" ],
                            [ "O", "X", "O", "O", "O", "X", "O" ],
                            [ "X", "O", "O", "O", "O", "O", "X" ],
                            [ "X", "O", "O", "O", "O", "O", "X" ],
                            [ "X", "O", "O", "O", "O", "O", "X" ],
                            [ "O", "X", "O", "O", "O", "X", "O" ],
                            [ "O", "O", "X", "X", "X", "O", "O" ],
                        ],
                        gap: 1.5,
                        ancor: [ 4, 4 ],
                        focus: "view",
                        offset: { x: 0, y: 3, z: 0 },
                        impact: {
                            id: magicFunction.summonAtFloor,
                            delay: 0,
                            modifier: {
                                do_not_spawn_at_actor: true,
                                type: "minecraft:evocation_fang",
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 1.5,
                                        exclude_families: [ "inanimate" ],
                                        impact: {
                                            id: magicFunction.sourceTest,
                                            modifier: {
                                                exclude_types: [ "minecraft:evocation_fang" ],
                                                spell: {
                                                    id: magicFunction.setFire,
                                                    modifier: {
                                                        strength: 5
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                {
                    id: magicFunction.castRotatedSpell,
                    modifier: {
                        count: 8,
                        degree: 360,
                        axis: "y",
                        reset_axis: "x",
                        spell: {
                            id: magicFunction.castSpellOrb,
                            modifier: {
                                type: "amw:magic_orb_dummy",
                                power: 0.75,
                                duration: 10,
                                ongoing: {
                                    id: magicFunction.summonAtFloor,
                                    delay: 0,
                                    modifier: {
                                        do_not_spawn_at_actor: true,
                                        type: "minecraft:evocation_fang",
                                        spell: {
                                            id: magicFunction.distanceTarget,
                                            modifier: {
                                                distance: 1.5,
                                                exclude_families: [ "inanimate" ],
                                                impact: {
                                                    id: magicFunction.sourceTest,
                                                    modifier: {
                                                        exclude_types: [ "minecraft:evocation_fang" ],
                                                        spell: {
                                                            id: magicFunction.setFire,
                                                            modifier: {
                                                                strength: 5
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                {
                    id: magicFunction.castMultipleLocation,
                    modifier: {
                        formation: [
                            [ "X", "O", "O", "O", "O", "O", "X" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "O", "O", "O", "O", "O", "O", "O" ],
                            [ "X", "O", "O", "O", "O", "O", "X" ],
                        ],
                        gap: 2,
                        ancor: [ 4, 4 ],
                        focus: { x: 0, y: 0, z: 0 },
                        offset: { x: 0, y: 3, z: 0 },
                        impact: {
                            id: magicFunction.sequenceCast,
                            modifier: {
                                delay: 4,
                                spell: [
                                    {
                                        id: magicFunction.summonAtFloor,
                                        modifier: {
                                            do_not_spawn_at_actor: true,
                                            type: "minecraft:evocation_fang",
                                            spell: {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: 1.5,
                                                    exclude_families: [ "inanimate" ],
                                                    impact: {
                                                        id: magicFunction.sourceTest,
                                                        modifier: {
                                                            exclude_types: [ "minecraft:evocation_fang" ],
                                                            spell: {
                                                                id: magicFunction.setFire,
                                                                modifier: {
                                                                    strength: 5
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.castMultipleLocation,
                                        modifier: {
                                            formation: [
                                                [ "O", "O", "O", "O", "O", "O", "O" ],
                                                [ "O", "O", "O", "O", "O", "O", "O" ],
                                                [ "O", "O", "O", "X", "O", "O", "O" ],
                                                [ "O", "O", "X", "O", "X", "O", "O" ],
                                                [ "O", "O", "O", "X", "O", "O", "O" ],
                                                [ "O", "O", "O", "O", "O", "O", "O" ],
                                                [ "O", "O", "O", "O", "O", "O", "O" ],
                                            ],
                                            gap: 1.5,
                                            ancor: [ 4, 4 ],
                                            focus: "view",
                                            offset: { x: 0, y: 3, z: 0 },
                                            impact: {
                                                id: magicFunction.summonAtFloor,
                                                delay: 0,
                                                modifier: {
                                                    do_not_spawn_at_actor: true,
                                                    type: "minecraft:evocation_fang",
                                                    spell: {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: 1.5,
                                                            exclude_families: [ "inanimate" ],
                                                            impact: {
                                                                id: magicFunction.sourceTest,
                                                                modifier: {
                                                                    exclude_types: [ "minecraft:evocation_fang" ],
                                                                    spell: {
                                                                        id: magicFunction.setFire,
                                                                        modifier: {
                                                                            strength: 5
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.castMultipleLocation,
                                        modifier: {
                                            formation: [
                                                [ "O", "O", "O", "O", "O", "O", "O" ],
                                                [ "O", "O", "O", "O", "O", "O", "O" ],
                                                [ "O", "O", "X", "X", "X", "O", "O" ],
                                                [ "O", "O", "X", "O", "X", "O", "O" ],
                                                [ "O", "O", "X", "X", "X", "O", "O" ],
                                                [ "O", "O", "O", "O", "O", "O", "O" ],
                                                [ "O", "O", "O", "O", "O", "O", "O" ],
                                            ],
                                            gap: 1.5,
                                            ancor: [ 4, 4 ],
                                            focus: "view",
                                            offset: { x: 0, y: 3, z: 0 },
                                            impact: {
                                                id: magicFunction.summonAtFloor,
                                                delay: 0,
                                                modifier: {
                                                    do_not_spawn_at_actor: true,
                                                    type: "minecraft:evocation_fang",
                                                    spell: {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: 1.5,
                                                            exclude_families: [ "inanimate" ],
                                                            impact: {
                                                                id: magicFunction.sourceTest,
                                                                modifier: {
                                                                    exclude_types: [ "minecraft:evocation_fang" ],
                                                                    spell: {
                                                                        id: magicFunction.setFire,
                                                                        modifier: {
                                                                            strength: 5
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.castMultipleLocation,
                                        modifier: {
                                            formation: [
                                                [ "O", "O", "O", "O", "O", "O", "O" ],
                                                [ "O", "O", "O", "X", "O", "O", "O" ],
                                                [ "O", "O", "X", "O", "X", "O", "O" ],
                                                [ "O", "X", "O", "O", "O", "X", "O" ],
                                                [ "O", "O", "X", "O", "X", "O", "O" ],
                                                [ "O", "O", "O", "X", "O", "O", "O" ],
                                                [ "O", "O", "O", "O", "O", "O", "O" ],
                                            ],
                                            gap: 1.5,
                                            ancor: [ 4, 4 ],
                                            focus: "view",
                                            offset: { x: 0, y: 3, z: 0 },
                                            impact: {
                                                id: magicFunction.summonAtFloor,
                                                delay: 0,
                                                modifier: {
                                                    do_not_spawn_at_actor: true,
                                                    type: "minecraft:evocation_fang",
                                                    spell: {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: 1.5,
                                                            exclude_families: [ "inanimate" ],
                                                            impact: {
                                                                id: magicFunction.sourceTest,
                                                                modifier: {
                                                                    exclude_types: [ "minecraft:evocation_fang" ],
                                                                    spell: {
                                                                        id: magicFunction.setFire,
                                                                        modifier: {
                                                                            strength: 5
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.castMultipleLocation,
                                        modifier: {
                                            formation: [
                                                [ "O", "O", "O", "O", "O", "O", "O" ],
                                                [ "O", "O", "X", "X", "X", "O", "O" ],
                                                [ "O", "X", "O", "O", "O", "X", "O" ],
                                                [ "O", "X", "O", "O", "O", "X", "O" ],
                                                [ "O", "X", "O", "O", "O", "X", "O" ],
                                                [ "O", "O", "X", "X", "X", "O", "O" ],
                                                [ "O", "O", "O", "O", "O", "O", "O" ],
                                            ],
                                            gap: 1.5,
                                            ancor: [ 4, 4 ],
                                            focus: "view",
                                            offset: { x: 0, y: 3, z: 0 },
                                            impact: {
                                                id: magicFunction.summonAtFloor,
                                                delay: 0,
                                                modifier: {
                                                    do_not_spawn_at_actor: true,
                                                    type: "minecraft:evocation_fang",
                                                    spell: {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: 1.5,
                                                            exclude_families: [ "inanimate" ],
                                                            impact: {
                                                                id: magicFunction.sourceTest,
                                                                modifier: {
                                                                    exclude_types: [ "minecraft:evocation_fang" ],
                                                                    spell: {
                                                                        id: magicFunction.setFire,
                                                                        modifier: {
                                                                            strength: 5
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.castMultipleLocation,
                                        modifier: {
                                            formation: [
                                                [ "O", "O", "O", "X", "O", "O", "O" ],
                                                [ "O", "O", "X", "O", "X", "O", "O" ],
                                                [ "O", "X", "O", "O", "O", "X", "O" ],
                                                [ "X", "O", "O", "O", "O", "O", "X" ],
                                                [ "O", "X", "O", "O", "O", "X", "O" ],
                                                [ "O", "O", "X", "O", "X", "O", "O" ],
                                                [ "O", "O", "O", "X", "O", "O", "O" ],
                                            ],
                                            gap: 1.5,
                                            ancor: [ 4, 4 ],
                                            focus: "view",
                                            offset: { x: 0, y: 3, z: 0 },
                                            impact: {
                                                id: magicFunction.summonAtFloor,
                                                delay: 0,
                                                modifier: {
                                                    do_not_spawn_at_actor: true,
                                                    type: "minecraft:evocation_fang",
                                                    spell: {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: 1.5,
                                                            exclude_families: [ "inanimate" ],
                                                            impact: {
                                                                id: magicFunction.sourceTest,
                                                                modifier: {
                                                                    exclude_types: [ "minecraft:evocation_fang" ],
                                                                    spell: {
                                                                        id: magicFunction.setFire,
                                                                        modifier: {
                                                                            strength: 5
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.castMultipleLocation,
                                        modifier: {
                                            formation: [
                                                [ "O", "O", "X", "X", "X", "O", "O" ],
                                                [ "O", "X", "O", "O", "O", "X", "O" ],
                                                [ "X", "O", "O", "O", "O", "O", "X" ],
                                                [ "X", "O", "O", "O", "O", "O", "X" ],
                                                [ "X", "O", "O", "O", "O", "O", "X" ],
                                                [ "O", "X", "O", "O", "O", "X", "O" ],
                                                [ "O", "O", "X", "X", "X", "O", "O" ],
                                            ],
                                            gap: 1.5,
                                            ancor: [ 4, 4 ],
                                            focus: "view",
                                            offset: { x: 0, y: 3, z: 0 },
                                            impact: {
                                                id: magicFunction.summonAtFloor,
                                                delay: 0,
                                                modifier: {
                                                    do_not_spawn_at_actor: true,
                                                    type: "minecraft:evocation_fang",
                                                    spell: {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: 1.5,
                                                            exclude_families: [ "inanimate" ],
                                                            impact: {
                                                                id: magicFunction.sourceTest,
                                                                modifier: {
                                                                    exclude_types: [ "minecraft:evocation_fang" ],
                                                                    spell: {
                                                                        id: magicFunction.setFire,
                                                                        modifier: {
                                                                            strength: 5
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.castRotatedSpell,
                                        modifier: {
                                            count: 8,
                                            degree: 360,
                                            axis: "y",
                                            reset_axis: "x",
                                            spell: {
                                                id: magicFunction.castSpellOrb,
                                                modifier: {
                                                    type: "amw:magic_orb_dummy",
                                                    power: 0.5,
                                                    duration: 10,
                                                    ongoing: {
                                                        id: magicFunction.summonAtFloor,
                                                        delay: 2,
                                                        modifier: {
                                                            do_not_spawn_at_actor: true,
                                                            type: "minecraft:evocation_fang",
                                                            spell: {
                                                                id: magicFunction.distanceTarget,
                                                                modifier: {
                                                                    distance: 1.5,
                                                                    exclude_families: [ "inanimate" ],
                                                                    impact: {
                                                                        id: magicFunction.sourceTest,
                                                                        modifier: {
                                                                            exclude_types: [ "minecraft:evocation_fang" ],
                                                                            spell: {
                                                                                id: magicFunction.setFire,
                                                                                modifier: {
                                                                                    strength: 5
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                ]
                            }
                        }
                    }
                }
            ]
        },
        description: "Creates a large area filled with multiple evoker fangs that erupt from the ground"
    },
    "fang_buffer": {
        name: "Fang Buffer",
        path: "textures/ui/magic_list/fang_buffer",
        attribute: [ "creation", "conjuration", "dark" ],
        grade: "advance",
        type: "summon",
        cast_duration: 30,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 14,
        function: magicFunction.castSpellAtView,
        modifier: {
            distance: 32,
            create_new_source: true,
            impact: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.castCooldown,
                            modifier: {
                                target: "actor",
                                cooldown_spell: "fang_buffer",
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "dark_magic",
                                            multiply: -10,
                                            additive: 300
                                        }
                                    ]
                                }
                            }
                        },
                        {
                            id: magicFunction.createParticle,
                            modifier: {
                                particle: "magic:area_circle",
                                offset: {
                                    x: 0,
                                    y: 0.01,
                                    z: 0
                                },
                                data: [
                                    {
                                        name: "data",
                                        data: {
                                            x: 8,
                                            y: 15,
                                            z: 30
                                        }
                                    },
                                    {
                                        name: "data_2",
                                        data: {
                                            x: 0,
                                            y: 0,
                                            z: 0
                                        }
                                    },
                                    {
                                        name: "color",
                                        data: {
                                            red: 0.9,
                                            green: 0.86,
                                            blue: 1.0,
                                            alpha: 0.5
                                        }
                                    }
                                ]
                            }
                        },
                        {
                            id: magicFunction.createParticle,
                            modifier: {
                                particle: "magic:area_circle_blend",
                                offset: {
                                    x: 0,
                                    y: 0.01,
                                    z: 0
                                },
                                data: [
                                    {
                                        name: "data",
                                        data: {
                                            x: 8,
                                            y: 15,
                                            z: 30
                                        }
                                    },
                                    {
                                        name: "color",
                                        data: {
                                            red: 0.9,
                                            green: 0.86,
                                            blue: 1.0,
                                            alpha: 0.5
                                        }
                                    }
                                ]
                            }
                        },
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 299,
                                delay: 15,
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 8,
                                        include_actor: false,
                                        exclude_families: [ "inanimate" ],
                                        impact: {
                                            id: magicFunction.sourceTest,
                                            modifier: {
                                                exclude_types: [ "minecraft:evocation_fang" ],
                                                spell: {
                                                    id: magicFunction.createSourceDummy,
                                                    modifier: {
                                                        spell: {
                                                            id: magicFunction.sequenceCast,
                                                            modifier: {
                                                                delay: 9,
                                                                spell: [
                                                                    {
                                                                        id: magicFunction.createCircleBlastFromSource,
                                                                        modifier: {
                                                                            r: 0.9,
                                                                            g: 0.86,
                                                                            b: 1,
                                                                            a: 0.5,
                                                                            size: 1,
                                                                            duration: 1,
                                                                            offset: {x: 0, y: 0.2, z: 0}
                                                                        }
                                                                    },
                                                                    {
                                                                        id: magicFunction.summonAtFloor,
                                                                        modifier: {
                                                                            type: "minecraft:evocation_fang"
                                                                        }
                                                                    }
                                                                ]
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Places an enchantment on an area causing it to periodically summon evoker fangs for 30 seconds"
    },
    "wind_blows": {
        name: "Wind Blows",
        path: "textures/ui/magic_list/wind_blows",
        attribute: [ "transmutation", "conjuration", "wind" ],
        grade: "basic",
        type: "action",
        cast_duration: 6,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 8,
        function: magicFunction.distanceTarget,
        modifier: {
            include_actor: true,
            include_source: true,
            distance: 4,
            impact: {
                id: magicFunction.windBlows,
                modifier: {
                    power: {
                        magic_attributes: [
                            {
                                magic_type: "wind_magic",
                                multiply: 0.2,
                                additive: 2
                            }
                        ]
                    }
                }
            }
        },
        description: "Unleashes a powerful gust of wind that launches both the caster and any targeted entity into the air"
    },
    "wind_projectile": {
        name: "Wind Projectile",
        path: "textures/ui/magic_list/wind_projectile",
        attribute: [ "transmutation", "wind" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 15,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 28,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:magic_orb<wind_orb>",
            power: {
                magic_attributes: [
                    {
                        magic_type: "wind_magic",
                        multiply: 0.1,
                        additive: 0.5
                    }
                ]
            },
            duration: 40,
            impact: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.createParticle,
                            modifier: {
                                particle: "magic:magic_swirl",
                                offset: {
                                    x: 0,
                                    y: 1,
                                    z: 0
                                },
                                data: [
                                    {
                                        name: "modifier",
                                        data: {
                                            x: 4,
                                            y: 0.4,
                                            z: 0
                                        }
                                    },
                                    {
                                        name: "color",
                                        data: {
                                            red: 0.65,
                                            green: 1.0,
                                            blue: 0.75,
                                            alpha: 1.0
                                        }
                                    }
                                ]
                            }
                        },
                        {
                            id:  magicFunction.distanceTarget,
                            modifier: {
                                distance: {
                                    magic_attributes: [
                                        {
                                            magic_type: "wind_magic",
                                            multiply: 0.33,
                                            additive: 3
                                        }
                                    ]
                                },
                                impact: {
                                    id: magicFunction.burstCast,
                                    modifier: {
                                        duration: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "wind_magic",
                                                    multiply: 2,
                                                    additive: 5
                                                }
                                            ]
                                        },
                                        delay: 2,
                                        spell: {
                                            id: magicFunction.setKnockbackToTarget,
                                            modifier: {
                                                target: "self",
                                                offset: { x: 0, y: 0.1, z: 0 }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Fires a projectile of compressed air that creates a blast upon impact knocking entities back"
    },
    "orb_of_thunder": {
        name: "Orb Of Thunder",
        path: "textures/ui/magic_list/thunder_orb",
        attribute: [ "transmutation", "thunder" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 15,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 28,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:magic_orb<hard_thunder_orb>",
            power: 0.15,
            duration: 200,
            ongoing: {
                id: magicFunction.distanceTarget,
                delay: 10,
                exclude_families: [ "inanimate" ],
                modifier: {
                    distance: 8,
                    impact: {
                        id: magicFunction.thunderStreak,
                        modifier: {
                            strength: {
                                magic_attributes: [
                                    {
                                        magic_type: "thunder_magic",
                                        multiply: 0.5,
                                        additive: 1
                                    }
                                ]
                            }
                        }
                    }
        
                }
            }
        },
        description: "Creates a hovering orb of lightning that periodically strikes all targets within an 8-block radius"
    },
    "blast_force": {
        name: "Blast Force",
        path: "textures/ui/magic_list/blast_force",
        attribute: [ "transmutation", "destruction" , "light", "void"],
        grade: "expert",
        type: "create",
        cast_duration: 44,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 53,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castSpellInlineView,
                    modifier: {
                        distance: 32,
                        deadzone: 3,
                        gap: 0.5,
                        spell: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.explosion,
                                        modifier: {
                                            radius: 2,
                                            break: true,
                                            underwater: true
                                        }
                                    },
                                    {
                                        id: magicFunction.distanceTarget,
                                        modifier: {
                                            distance: 3,
                                            impact: {
                                                id: magicFunction.damageToSource,
                                                modifier: {
                                                    strength: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "light_magic",
                                                                multiply: 2,
                                                                additive: 15
                                                            },
                                                            {
                                                                magic_type: "void_magic",
                                                                multiply: 2,
                                                                additive: 0
                                                            }
                                                        ]
                                                    },
                                                    from: "actor"
                                                }
                                            }
                                        }
                                    }
                                ]
                            }
                        }
                    }
                },
                {
                    id: magicFunction.createParticleSourceToTarget,
                    modifier: {
                        particle: "magic:blast_force_effect",
                        distance: 32
                    }
                }
            ]
        },
        description: "Unleashes a raw blast of force energy in a direction damaging entities and destroying blocks in its path"
    },
    "frostbite": {
        name: "Frostbite",
        path: "textures/ui/magic_list/frostbite",
        attribute: [ "conjuration", "ice"],
        grade: "intermediate",
        type: "action",
        cast_duration: 22,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 43,
        function: magicFunction.burstCast,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "ice_magic",
                        multiply: 80,
                        additive: 120
                    }
                ]
            },
            enable_cooldown: true,
            delay: 4,
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.castSpellInlineView,
                            modifier: {
                                distance: 6,
                                deadzone: 0.5,
                                gap: 0.5,
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 3,
                                        exclude_families: [ "inanimate" ],
                                        impact: {
                                            id: magicFunction.setFreeze,
                                            modifier: {
                                                type: "stunt",
                                                duration: {
                                                    magic_attributes: [
                                                        {
                                                            magic_type: "ice_magic",
                                                            multiply: 90,
                                                            additive: 90
                                                        }
                                                    ]
                                                },
                                                strength: {
                                                    to_int: true,
                                                    magic_attributes: [
                                                        {
                                                            magic_type: "ice_magic",
                                                            multiply: 0.25,
                                                            additive: 0.1
                                                        }
                                                    ]
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.createParticleSourceToTarget,
                            modifier: {
                                particle: "magic:frostbite",
                                distance: 4,
                                start_distance: 0.5
                            }
                        },
                        {
                            id: magicFunction.createParticle,
                            modifier: {
                                particle: "magic:spreading_particle",
                                offset: {
                                    x: 0,
                                    y: 1.5,
                                    z: 0
                                },
                                data: [
                                    {
                                        name: "spread_curve",
                                        data: 1.0
                                    },
                                    {
                                        name: "duration_speed_density",
                                        data: {
                                            x: 3,
                                            y: 2,
                                            z: 3
                                        }
                                    },
                                    {
                                        name: "direction",
                                        data: "view"
                                    },
                                    {
                                        name: "offset_and_size",
                                        data: {
                                            x: 0,
                                            y: 0,
                                            z: 0.1
                                        }
                                    },
                                    {
                                        name: "gap_and_frame",
                                        data: {
                                            x: 8,
                                            y: 0,
                                            z: 7
                                        }
                                    }
                                ]
                            }
                        }
                    ]
                }
            }
        },
        description: "Blasts a cone of freezing wind that inflicts the freeze effect on any entity caught within"
    },
    "blink": {
        name: "Blink",
        path: "textures/ui/magic_list/blink",
        attribute: [ "conjuration", "void" ],
        grade: "basic",
        type: "action",
        cast_duration: 6,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 11,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: {
                magic_attributes: [
                    {
                        magic_type: "void_magic",
                        multiply: 1,
                        additive: 12
                    }
                ]
            },
            impact: {
                id: magicFunction.teleport,
                modifier: {
                }
            }
        },
        description: "Instantly teleports the caster up to 16 blocks in the direction they are facing"
    },
    "swap_teleportation": {
        name: "Swap Teleportation",
        path: "textures/ui/magic_list/swap_teleportation",
        attribute: [ "conjuration", "void" ],
        grade: "advance",
        type: "action",
        cast_duration: 26,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 31,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: {
                magic_attributes: [
                    {
                        magic_type: "void_magic",
                        multiply: 8,
                        additive: 10
                    }
                ]
            },
            impact: {
                id: magicFunction.distanceTarget,
                modifier: {
                    distance: 4,
                    include_source: true,
                    single_scan: true,
                    exclude_families: [ "inanimate" ],
                    impact: {
                        id: magicFunction.swapLocation,
                        modifier: {
                            from: "actor",
                            to: "self"
                        }
                    }
                }
            }
        },
        description: "Instantly swaps the positions of the caster and the targeted entity"
    },
    "alternate_damage": {
        name: "Alternate Damage",
        path: "textures/ui/magic_list/alternate_damage",
        attribute: [ "conjuration", "dark" ],
        grade: "advance",
        type: "curse",
        cast_duration: 34,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 41,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:magic_orb<dark_orb>",
            power: {
                magic_attributes: [
                    {
                        magic_type: "dark_magic",
                        multiply: 0.2,
                        additive: 0.6
                    }
                ]
            },
            duration: 80,
            particles: "minecraft:mob_portal",
            impact: {
                id: magicFunction.distanceTarget,
                modifier: {
                    single_scan: true,
                    distance: 3,
                    impact: {
                        id: magicFunction.sequenceCast,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.castCooldown,
                                    modifier: {
                                        cooldown_spell: "alternate_damage",
                                        duration: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "dark_magic",
                                                    multiply: -10,
                                                    additive: 300
                                                }
                                            ]
                                        }
                                    }
                                },
                                {
                                    id: magicFunction.setupVoodoo,
                                    modifier: {}
                                },
                                {
                                    id: magicFunction.castAtActor,
                                    modifier: {
                                        spell: {
                                            id: magicFunction.castSpellAtView,
                                            modifier: {
                                                range: 3,
                                                create_new_source: true,
                                                impact: {
                                                    id: magicFunction.castMultipleSpell,
                                                    modifier: {
                                                        spell: [
                                                            {
                                                                id: magicFunction.createParticle,
                                                                modifier: {
                                                                    particle: "magic:pop_effect",
                                                                    data: [
                                                                        {
                                                                            name: "color",
                                                                            data: {
                                                                                red: 0.35,
                                                                                green: 0.22,
                                                                                blue: 0.1,
                                                                                alpha: 1
                                                                            }
                                                                        },
                                                                        {
                                                                            name: "modifier",
                                                                            data: {
                                                                                x: 1,
                                                                                y: 20,
                                                                                z: 0.6
                                                                            }
                                                                        }
                                                                    ]
                                                                }
                                                            },
                                                            {
                                                                id: magicFunction.summonVoodooTarget,
                                                                modifier: {
                                                                    strength: 0.7,
                                                                    duration: 300,
                                                                    spell: {
                                                                        id: magicFunction.burstCast,
                                                                        modifier: {
                                                                            duration: 300,
                                                                            spell: {
                                                                                id: magicFunction.createLineSpellActorToSource,
                                                                                modifier: {
                                                                                    r: 1,
                                                                                    g: 0.92,
                                                                                    b: 0.84,
                                                                                    start: "self",
                                                                                    end: "source"
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        ]
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Creates a voodoo link puppet that redirects damage taken by the caster to a selected target entity"
    },
    "teleport": {
        name: "Teleport",
        path: "textures/ui/magic_list/teleport",
        attribute: [ "conjuration", "void" ],
        grade: "advance",
        type: "action",
        cast_duration: 66,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 20,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.createCircleBlastFromSource,
                    modifier: {
                        r: 0.4,
                        g: 0.2,
                        b: 0.8,
                        a: 0.5,
                        size: 1,
                        duration: 1,
                        offset: {x: 0, y: 0.1, z: 0}
                    }
                },
                {
                    id: magicFunction.castSpellAtView,
                    modifier: {
                        range: 256,
                        set_to_floor: true,
                        impact: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.sequenceCast,
                                        modifier: {
                                            delay: 20,
                                            spell: [
                                                {
                                                    id: magicFunction.limitMovementCooldown,
                                                    modifier: {
                                                        duration: 20
                                                    }
                                                },
                                                {
                                                    id: magicFunction.teleport,
                                                    modifier: {
                                                    }
                                                }
                                            ]
                                        }
                                    },
                                    {
                                        id: magicFunction.createBoxParticleFromSource,
                                        modifier: {
                                            size: 2,
                                            duration: 20,
                                            height: 5,
                                            r: 0.15,
                                            g: 0.06,
                                            b: 0.38,
                                            a: 0.88
                                        }
                                    }
                                ]
                            }
                        }
                    }
                }
            ]
        },
        description: "Instantly teleports the caster a long distance (up to 256 blocks) in the direction they are facing"
    },
    "warp": {
        name: "Warp",
        path: "textures/ui/magic_list/warp",
        attribute: [ "conjuration", "void" ],
        grade: "expert",
        type: "action",
        cast_duration: 76,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 66,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "warp_control",
                        restart_cluster: true,
                        duration: 100
                    }
                },
                {
                    id: magicFunction.createSourceDummy,
                    modifier: {
                        spell: {
                            id: magicFunction.sequenceCast,
                            modifier: {
                                delay: 95,
                                start_delay: true,
                                spell: [
                                    {
                                        id: magicFunction.distanceTarget,
                                        modifier: {
                                            distance: 4,
                                            include_actor: true,
                                            include_source: true,
                                            impact: {
                                                id: magicFunction.addSingleScanEntity,
                                                modifier: {
                                                    cluster_name: "warp_control",
                                                    duration: 5
                                                }
                                            }
                                        }
                                    }
                                ]
                            }
                        }
                    }
                },
                {
                    id: magicFunction.createParticle,
                    modifier: {
                        particle: "magic:area_circle_blend",
                        offset: {
                            x: 0,
                            y: 0.01,
                            z: 0
                        },
                        data: [
                            {
                                name: "data",
                                data: {
                                    x: 4,
                                    y: 5,
                                    z: 31
                                }
                            },
                            {
                                name: "color",
                                data: {
                                    red: 0.6,
                                    green: 0.77,
                                    blue: 1.0,
                                    alpha: 0.5
                                }
                            }
                        ]
                    }
                },
                {
                    id: magicFunction.createParticle,
                    modifier: {
                        particle: "magic:area_circle",
                        offset: {
                            x: 0,
                            y: 0.01,
                            z: 0
                        },
                        data: [
                            {
                                name: "data",
                                data: {
                                    x: 4,
                                    y: 5,
                                    z: 31
                                }
                            },
                            {
                                name: "data_2",
                                data: {
                                    x: 0,
                                    y: 0,
                                    z: 0
                                }
                            },
                            {
                                name: "color",
                                data: {
                                    red: 0.19,
                                    green: 0.47,
                                    blue: 0.84,
                                    alpha: 1
                                }
                            }
                        ]
                    }
                },
                {
                    id: magicFunction.createCircleBlastFromSource,
                    modifier: {
                        r: 0.5,
                        g: 0.63,
                        b: 1.0,
                        a: 0.4,
                        size: 4,
                        duration: 5,
                        offset: {x: 0, y: 0.01, z: 0}
                    }
                },
                {
                    id: magicFunction.castSpellAtView,
                    modifier: {
                        range: 256,
                        set_to_floor: true,
                        impact: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.sequenceCast,
                                        modifier: {
                                            delay: 98,
                                            start_delay: true,
                                            spell: [
                                                {
                                                    id: magicFunction.castAtScanEntity,
                                                    modifier: {
                                                        cluster_name: "warp_control",
                                                        spell: {
                                                            id: magicFunction.teleportToTarget,
                                                            modifier: {
                                                                head_location: false,
                                                                use_rotation: true
                                                            }
                                                        }
                                                    }
                                                }
                                            ]
                                        }
                                    },
                                    {
                                        id: magicFunction.createParticle,
                                        modifier: {
                                            particle: "magic:area_circle_blend",
                                            offset: {
                                                x: 0,
                                                y: 0.01,
                                                z: 0
                                            },
                                            data: [
                                                {
                                                    name: "data",
                                                    data: {
                                                        x: 1,
                                                        y: 5,
                                                        z: 31
                                                    }
                                                },
                                                {
                                                    name: "color",
                                                    data: {
                                                        red: 0.6,
                                                        green: 0.77,
                                                        blue: 1.0,
                                                        alpha: 0.5
                                                    }
                                                }
                                            ]
                                        }
                                    },
                                    {
                                        id: magicFunction.createParticle,
                                        modifier: {
                                            particle: "magic:area_circle",
                                            offset: {
                                                x: 0,
                                                y: 0.01,
                                                z: 0
                                            },
                                            data: [
                                                {
                                                    name: "data",
                                                    data: {
                                                        x: 1,
                                                        y: 5,
                                                        z: 31
                                                    }
                                                },
                                                {
                                                    name: "data_2",
                                                    data: {
                                                        x: 0,
                                                        y: 0,
                                                        z: 0
                                                    }
                                                },
                                                {
                                                    name: "color",
                                                    data: {
                                                        red: 0.19,
                                                        green: 0.47,
                                                        blue: 0.84,
                                                        alpha: 1
                                                    }
                                                }
                                            ]
                                        }
                                    },
                                    {
                                        id: magicFunction.createBoxParticleFromSource,
                                        modifier: {
                                            size: 1.25,
                                            duration: 100,
                                            height: 2,
                                            r: 0.19,
                                            g: 0.47,
                                            b: 0.84,
                                            a: 0.5
                                        }
                                    }
                                ]
                            }
                        }
                    }
                }
            ]
        },
        description: "Creates a teleportation rune on the ground. Entities stepping on it are instantly teleported to the caster's current location"
    },
    "chaining_tnt": {
        name: "Chaining TNT",
        path: "textures/ui/magic_list/chaining_tnt",
        attribute: [ "transmutation", "nature", "fire" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 16,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 31,
        function: magicFunction.castProjectile,
        modifier: {
            type: "minecraft:tnt",
            power: 1.1,
            spell: {
                id: magicFunction.sequenceCast,
                modifier: {
                    delay : 75,
                    start_delay: true,
                    spell: [
                        {
                            id: magicFunction.createSourceDummy,
                            modifier: {
                                spell: {
                                    id: magicFunction.sequenceCast,
                                    modifier: {
                                        delay : 5,
                                        spell: [
                                            {
                                                id: magicFunction.createCircleBlastFromSource,
                                                modifier: {
                                                    r: 1.0,
                                                    g: 0.4,
                                                    b: 0.2,
                                                    a: 0.7,
                                                    size: 6,
                                                    duration: 0.3,
                                                    offset: {x: 0, y: 0.5, z: 0}
                                                }
                                            },
                                            {
                                                id: magicFunction.castRotatedSpell,
                                                modifier: {
                                                    degree: -65,
                                                    distance: 1,
                                                    axis: "x",
                                                    reset_axis: "x",
                                                    spell: {
                                                        id: magicFunction.castRotatedSpell,
                                                        modifier: {
                                                            count: 4,
                                                            degree: 270,
                                                            distance: 1,
                                                            axis: "y",
                                                            spell: {
                                                                id: magicFunction.castProjectile,
                                                                modifier: {
                                                                    type: "minecraft:tnt",
                                                                    power: 0.01,
                                                                    spell: {
                                                                        id: magicFunction.sequenceCast,
                                                                        modifier: {
                                                                            delay : 75,
                                                                            start_delay: true,
                                                                            spell: [
                                                                                {
                                                                                    id: magicFunction.createCircleBlastFromSource,
                                                                                    modifier: {
                                                                                        r: 1.0,
                                                                                        g: 0.4,
                                                                                        b: 0.2,
                                                                                        a: 0.7,
                                                                                        size: 6,
                                                                                        duration: 0.3,
                                                                                        offset: {x: 0, y: 0.5, z: 0}
                                                                                    }
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Throws a TNT that upon explosion spawns four additional TNTs which also explode"
    },
    "exploding_tnt": {
        name: "Exploding TNT",
        path: "textures/ui/magic_list/exploding_tnt",
        attribute: [ "transmutation", "nature", "fire" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 20,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 18,
        function: magicFunction.castProjectile,
        modifier: {
            type: "minecraft:tnt",
            power: 1.1,
            spell: {
                id: magicFunction.sequenceCast,
                modifier: {
                    delay : 80,
                    start_delay: true,
                    spell: [
                        {
                            id: magicFunction.createCircleBlastFromSource,
                            modifier: {
                                r: 1.0,
                                g: 0.4,
                                b: 0.2,
                                a: 0.7,
                                size: 6,
                                duration: 0.3,
                                offset: {x: 0, y: 0.5, z: 0}
                            }
                        }
                    ]
                }
            }
        },
        description: "Conjures and throws a primed TNT block in the direction the caster is facing"
    },
    "convert_soul": {
        name: "Convert Soul",
        path: "textures/ui/magic_list/convert_soul",
        attribute: [ "restoration", "light" ],
        grade: "advance",
        type: "action",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 0,
        function: magicFunction.burstCast,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "light_magic",
                        multiply: 10,
                        additive: 100
                    }
                ]
            },
            delay: 4,
            enable_cooldown: true,
            spell: {
                id: magicFunction.convertSoul,
                modifier: {
                }
            }
        },
        description: "Transforms the caster's experience orbs into collectible soul fragments"
    },
    "light_beam": {
        name: "Light Beam",
        path: "textures/ui/magic_list/light_beam",
        attribute: [ "transmutation", "light" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 20,
        function: magicFunction.castWhenCharging,
        modifier: {
            action_type: "hold",
            duration: {
                magic_attributes: [
                    {
                        magic_type: "light_magic",
                        multiply: 20,
                        additive: 100
                    }
                ]
            },
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.playAnimation,
                            modifier: {
                                animation: "animation.item_hand.center_pull",
                                controller: "pulling_controller"
                            }
                        },
                        {
                            id: magicFunction.castSpellAtView,
                            modifier: {
                                range: {
                                    magic_attributes: [
                                        {
                                            magic_type: "light_magic",
                                            multiply: 16,
                                            additive: 32
                                        }
                                    ]
                                },
                                impact: {
                                    id: magicFunction.lightBeam,
                                    modifier: {
                                        strength: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "light_magic",
                                                    multiply: 1,
                                                    additive: 2
                                                }
                                            ]
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Projects a continuous beam of concentrated light energy in the targeted direction for 5 seconds"
    },
    "poltergeist": {
        name: "Poltergeist",
        path: "textures/ui/magic_list/poltergeist",
        attribute: [ "conjuration", "void" ],
        grade: "advance",
        type: "action",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 40,
        function: magicFunction.castSpellOrb,
        modifier: {
            type: "amw:magic_orb<void_orb>",
            power: 0.9,
            duration: 40,
            particles: "minecraft:mob_portal",
            impact: {
                id: magicFunction.poltergeist,
                modifier: {
                    duration: {
                        magic_attributes: [
                            {
                                magic_type: "void_magic",
                                multiply: 40,
                                additive: 200
                            }
                        ]
                    }
                }
            }
        },
        description: "Takes temporary telekinetic control of a target entity allowing the caster to move it for 10 seconds"
    },
    "tornado": {
        name: "Tornado",
        path: "textures/ui/magic_list/tornado",
        attribute: [ "transmutation", "wind", "nature" ],
        grade: "basic",
        type: "create",
        cast_duration: 15,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 12,
        function: magicFunction.castSpellLinear,
        modifier: {
            type: "amw:tornado",
            power: 0.3,
            duration: 70,
            ongoing: {
                id: magicFunction.swirl,
                delay: 0,
                modifier: {
                }
            }
        },
        description: "Summons a swirling tornado that moves forward lifting and damaging entities caught in its vortex"
    },
    "thundering_arrow": {
        name: "Thundering Arrow",
        path: "textures/ui/magic_list/thundering_arrow",
        attribute: [ "conjuration", "thunder" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castProjectile,
        modifier: {
            type: "amw:magic_arrow<absolute>",
            power: 2.9,
            despawn: 200,
            spell: {
                id: magicFunction.projectileHitCast,
                modifier: {
                    impact: {
                        id: magicFunction.sequenceCast,
                        modifier: {
                            delay: 5,
                            enable_cooldown: false,
                            spell: [
                                {
                                    id: magicFunction.createCircleBlastFromSource,
                                    modifier: {
                                        r: 1,
                                        g: 1,
                                        b: 1,
                                        a: 0.5,
                                        size: 3,
                                        duration: 0.4,
                                        offset: {x: 0, y: 0.2, z: 0}
                                    }
                                },
                                {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.lightning,
                                                modifier: {
                                                }
                                            },
                                            {
                                                id: magicFunction.setCameraShake,
                                                modifier: {
                                                    radius: 16,
                                                    duration: 10,
                                                    strength: 0.1
                                                }
                                            }
                                        ]
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Fires a magical arrow that calls down a lightning strike upon hitting its target"
    },
    "ice_glace": {
        name: "Ice Glace",
        path: "textures/ui/magic_list/ice_glace",
        attribute: [ "conjuration", "ice" ],
        grade: "advance",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "ice_glace",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "ice_magic",
                                    multiply: -10,
                                    additive: 150
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castSpellAtView,
                    modifier: {
                        range: {
                            magic_attributes: [
                                {
                                    magic_type: "ice_magic",
                                    multiply: 16,
                                    additive: 32
                                }
                            ]
                        },
                        create_new_source: true,
                        impact: {
                            id: magicFunction.distanceTarget,
                            modifier: {
                                distance: 4,
                                single_scan: true,
                                impact: {
                                    id: magicFunction.summonAtLocation,
                                    modifier: {
                                        type: "amw:ice_chunk",
                                        despawn: 300,
                                        offset: { x: 0, y: 3, z: 0},
                                        source_target: "self",
                                        spell: {
                                            id: magicFunction.burstCast,
                                            modifier: {
                                                duration: 280,
                                                enable_cooldown: false,
                                                can_cancel: false,
                                                force_slot: false,
                                                spell: {
                                                    id: magicFunction.setKnockbackToTarget,
                                                    modifier: {
                                                        target: "source",
                                                        offset: { x: 0, y: 3, z: 0 },
                                                        strength: 0.25
                                                    }
                                                },
                                                stop_spell: {
                                                    id: magicFunction.sequenceCast,
                                                    modifier: {
                                                        delay: 5,
                                                        spell: [
                                                            {
                                                                id: magicFunction.playAnimation,
                                                                modifier: {
                                                                    animation: "animation.ice_chunk.slam",
                                                                    controller: "slamming_controller"
                                                                }
                                                            },
                                                            {
                                                                id: magicFunction.setKnockbackToTarget,
                                                                modifier: {
                                                                    target: "self",
                                                                    offset: { x: 0, y: -1, z: 0 },
                                                                    strength: 10
                                                                }
                                                            },
                                                            {
                                                                id: magicFunction.distanceTarget,
                                                                modifier: {
                                                                    distance: 3,
                                                                    impact: {
                                                                        id: magicFunction.castMultipleSpell,
                                                                        modifier: {
                                                                            spell: [
                                                                                {
                                                                                    id: magicFunction.setKnockbackToTarget,
                                                                                    modifier: {
                                                                                        target: "self",
                                                                                        offset: { x: 0, y: 1, z: 0 },
                                                                                        strength: 0.5
                                                                                    }
                                                                                },
                                                                                {
                                                                                    id: magicFunction.damageToSource,
                                                                                    modifier: {
                                                                                        strength: {
                                                                                            magic_attributes: [
                                                                                                {
                                                                                                    magic_type: "ice_magic",
                                                                                                    multiply: 1,
                                                                                                    additive: 1
                                                                                                }
                                                                                            ]
                                                                                        }
                                                                                    }
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        ]
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Summons a large block of ice above the target's head which falls and damages entities in the area upon impact"
    },
    "gravity_pull_arrow": {
        name: "Gravity Pull Arrow",
        path: "textures/ui/magic_list/gravity_pull_arrow",
        attribute: [ "manipulation", "void" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castProjectile,
        modifier: {
            type: "amw:magic_arrow",
            power: 2.9,
            despawn: 200,
            spell: {
                id: magicFunction.projectileHitCast,
                modifier: {
                    create_new_source: true,
                    impact: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.createParticle,
                                    modifier: {
                                        particle: "magic:animated_plane_circle",
                                        offset: {
                                            x: 0,
                                            y: 0.5,
                                            z: 0
                                        },
                                        data: [
                                            {
                                                name: "size",
                                                data: 4
                                            },
                                            {
                                                name: "offset",
                                                data: {
                                                    x: 0,
                                                    y: 31,
                                                    z: 0
                                                }
                                            },
                                            {
                                                name: "animation_and_duration",
                                                data: {
                                                    x: 1,
                                                    y: -1,
                                                    z: 0.75
                                                }
                                            },
                                            {
                                                name: "frame",
                                                data: {
                                                    x: 7,
                                                    y: 31,
                                                    z: 0
                                                }
                                            },
                                            {
                                                name: "color_from",
                                                data: {
                                                    red: 0.46,
                                                    green: 0.24,
                                                    blue: 1.0,
                                                    alpha: 1.0
                                                }
                                            },
                                            {
                                                name: "color_to",
                                                data: {
                                                    red: 1.0,
                                                    green: 1.0,
                                                    blue: 1.0,
                                                    alpha: 1.0
                                                }
                                            }
                                        ]
                                    }
                                },
                                {
                                    id:  magicFunction.burstCast,
                                    modifier: {
                                        duration: 20,
                                        enable_cooldown: false,
                                        can_cancel: false,
                                        force_slot: false,
                                        spell: {
                                            id:  magicFunction.distanceTarget,
                                            modifier: {
                                                distance: 4,
                                                impact: {
                                                    id: magicFunction.setKnockbackToTarget,
                                                    modifier: {
                                                        target: "source",
                                                        offset: { x: 0, y: -1, z: 0 },
                                                        strength: 1.25
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Fires a special arrow that creates a localized gravity well upon impact pulling nearby entities towards the strike point"
    },
    "explosive_arrow": {
        name: "Explosive Arrow",
        path: "textures/ui/magic_list/explosive_arrow",
        attribute: [ "destruction", "fire" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castProjectile,
        modifier: {
            type: "amw:magic_arrow",
            power: 2.9,
            despawn: 200,
            spell: {
                id: magicFunction.projectileHitCast,
                modifier: {
                    create_new_source: true,
                    impact: {
                        id: magicFunction.sequenceCast,
                        modifier: {
                            delay : 3,
                            spell: [
                                {
                                    id: magicFunction.createCircleBlastFromSource,
                                    modifier: {
                                        r: 1.0,
                                        g: 0.4,
                                        b: 0.2,
                                        a: 0.7,
                                        size: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "fire_magic",
                                                    multiply: 0.5,
                                                    additive: 3
                                                }
                                            ]
                                        },
                                        duration: 0.3,
                                        offset: {x: 0, y: 0.5, z: 0}
                                    }
                                },
                                {
                                    id: magicFunction.explosion,
                                    modifier: {
                                        radius: {
                                            to_int: true,
                                            magic_attributes: [
                                                {
                                                    magic_type: "fire_magic",
                                                    multiply: 0.5,
                                                    additive: 3
                                                }
                                            ]
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Fires an arrow tipped with explosives causing it to detonate on impact"
    },
    "healing_arrow": {
        name: "Healing Arrow",
        path: "textures/ui/magic_list/healing_arrow",
        attribute: [ "restoration", "light" ],
        grade: "intermediate",
        type: "enchance",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castProjectile,
        modifier: {
            type: "amw:magic_arrow",
            power: 2.9,
            despawn: 500,
            spell: {
                id: magicFunction.projectileHitCast,
                modifier: {
                    create_new_source: true,
                    impact: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.burstCast,
                                    modifier: {
                                        duration: 200,
                                        delay: 4,
                                        enable_cooldown: false,
                                        spell: {
                                            id: magicFunction.castMultipleSpell,
                                            modifier: {
                                                spell: [
                                                    {
                                                        id: magicFunction.createParticle,
                                                        modifier: {
                                                            particle: "magic:potion_effect",
                                                            data: [
                                                                {
                                                                    name: "size_density_and_duration",
                                                                    data: {
                                                                        x: 2,
                                                                        y: 20,
                                                                        z: 1
                                                                    }
                                                                },
                                                                {
                                                                    name: "color",
                                                                    data: {
                                                                        red: 0.43,
                                                                        green: 1,
                                                                        blue: 0.73,
                                                                        alpha: 1.0
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    },
                                                    {
                                                        id: magicFunction.distanceTarget,
                                                        modifier: {
                                                            distance: {x: 4, y: 4, z: 4},
                                                            include_actor: true,
                                                            include_source: true,
                                                            exclude_families: [ "monster" ],
                                                            impact: {
                                                                id: magicFunction.healing,
                                                                modifier: {
                                                                    strength: {
                                                                        magic_attributes: [
                                                                            {
                                                                                magic_type: "light_magic",
                                                                                multiply: 0.2,
                                                                                additive: 0.2
                                                                            }
                                                                        ]
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                ]
                                            }
                                        }
                                    }
                                },
                                {
                                    id: magicFunction.createBoxParticleFromSource,
                                    modifier: {
                                        size: 4,
                                        duration: 200,
                                        height: 1,
                                        r: 0.43,
                                        g: 1,
                                        b: 0.73,
                                        a: 0.25
                                    }
                                },
                                {
                                    id: magicFunction.createBoxParticleFromSource,
                                    modifier: {
                                        size: 0.3,
                                        duration: 200,
                                        height: 0.5,
                                        r: 0.43,
                                        g: 1,
                                        b: 0.73,
                                        a: 0.25
                                    }
                                },
                                {
                                    id: magicFunction.createBoxParticleFromSource,
                                    modifier: {
                                        size: 0.2,
                                        duration: 200,
                                        height: 2.5,
                                        r: 0.43,
                                        g: 1,
                                        b: 0.73,
                                        a: 0.5
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Fires an arrow infused with healing magic which releases a restorative burst upon hitting a surface or entity"
    },
    "gusting_arrow": {
        name: "Gusting Arrow",
        path: "textures/ui/magic_list/gusting_arrow",
        attribute: [ "conjuration", "wind" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castProjectile,
        modifier: {
            type: "amw:magic_arrow<absolute>",
            power: 2.9,
            despawn: 200,
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.changeProjectileComponents,
                            modifier: {
                                gravity: 0.0,
                                speed: 0.15,
                                air_inertia: 1.0,
                                liquid_inertia: 1.0,
                                destroy_on_projectile_hurt: false,
                                stop_on_hit: false
                            }
                        },
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 200,
                                enable_cooldown: false,
                                can_cancel: false,
                                force_slot: false,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: 7,
                                                    deadzone: 3,
                                                    impact: {
                                                        id: magicFunction.setKnockbackToTarget,
                                                        modifier: {
                                                            target: "source",
                                                            multiplier: 0.5
                                                        }
                                                    }
                                                }
                                            },
                                            {
                                                id: magicFunction.createParticle,
                                                modifier: {
                                                    particle: "magic:wind_circle_effect",
                                                    data: [
                                                        {
                                                            name: "direction",
                                                            data: "velocity"
                                                        },
                                                        {
                                                            name: "size",
                                                            data: 5
                                                        },
                                                        {
                                                            name: "time",
                                                            data: 1
                                                        }
                                                    ]
                                                }
                                            },
                                            {
                                                
                                                id: magicFunction.sourceTest,
                                                modifier: {
                                                    velocity: {
                                                        operator: "<",
                                                        value: 0.01
                                                    },
                                                    spell: {
                                                        id: magicFunction.stopCast,
                                                        modifier: {}
                                                    }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Fires an arrow that creates a powerful gust of wind along its flight path pushing entities aside"
    },
    "scorching_shoot": {
        name: "Scorching Shoot",
        path: "textures/ui/magic_list/scorching_shoot",
        attribute: [ "conjuration", "fire" ],
        grade: "advance",
        type: "create",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.afterProjectileCast,
        modifier: {
            count: {
                magic_attributes: [
                    {
                        magic_type: "fire_magic",
                        multiply: 0.5,
                        additive: 1
                    }
                ]
            },
            enable_cooldown: true,
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.changeProjectileComponents,
                            modifier: {
                                speed: 0.5,
                                destroy_on_projectile_hurt: false,
                                stop_on_hit: false,
                                crit_particles_on_projectile_hurt: true
                            }
                        },
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 200,
                                enable_cooldown: false,
                                can_cancel: false,
                                force_slot: false,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: 7,
                                                    impact: {
                                                        id: magicFunction.setFire,
                                                        modifier: {
                                                            strength: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "fire_magic",
                                                                        multiply: 1,
                                                                        additive: 2
                                                                    }
                                                                ]
                                                            }
                                                        }
                                                    }
                                                }
                                            },
                                            {
                                                id: magicFunction.createParticle,
                                                modifier: {
                                                    particle: "magic:fireball_effect",
                                                    data: []
                                                }
                                            },
                                            {
                                                
                                                id: magicFunction.sourceTest,
                                                modifier: {
                                                    velocity: {
                                                        operator: "<",
                                                        value: 0.01
                                                    },
                                                    spell: {
                                                        id: magicFunction.stopCast,
                                                        modifier: {}
                                                    }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Fires a fiery arrow that creates a blast of heat and fire upon impact burning nearby entities"
    },
    "armadillo_spinner": {
        name: "Armadillo Spinner",
        path: "textures/ui/magic_list/armadillo_spinner",
        attribute: [ "creation", "nature" ],
        grade: "advance",
        type: "summon",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castProjectile,
        modifier: {
            type: "amw:armadillo_projectile",
            power: 1.0,
            despawn: 400,
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.setBounceProjectile,
                            modifier: {}
                        },
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 200,
                                enable_cooldown: false,
                                can_cancel: false,
                                force_slot: false,
                                spell: {   
                                    id: magicFunction.sourceTest,
                                    modifier: {
                                        velocity: {
                                            operator: ">",
                                            value: 0.01
                                        },
                                        spell: {
                                            id: magicFunction.distanceTarget,
                                            modifier: {
                                                distance: 2,
                                                impact: {
                                                    id: magicFunction.castMultipleSpell,
                                                    modifier: {
                                                        spell: [
                                                            {
                                                                id: magicFunction.damageToSource,
                                                                modifier: {
                                                                    strength: 2
                                                                }
                                                            },
                                                            {
                                                                id: magicFunction.setKnockbackToTarget,
                                                                modifier: {
                                                                    target: "source",
                                                                    inverse: true,
                                                                    multiplier: 4
                                                                }
                                                            }
                                                        ]
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Summons a magical spiked armadillo shell that rolls around bouncing off surfaces and attacking nearby entities"
    },
    "targeting_shoot": {
        name: "Targeting Shoot",
        path: "textures/ui/magic_list/targeting_shoot",
        attribute: [ "manipulation", "void" ],
        grade: "advance",
        type: "curse",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "targeting_shoot",
                        restart_cluster: true,
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "void_magic",
                                    multiply: 80,
                                    additive: 150
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castSpellAtView,
                    modifier: {
                        range: 64,
                        impact: {
                            id: magicFunction.distanceTarget,
                            modifier: {
                                distance: 3,
                                single_scan: true,
                                include_source: true,
                                impact: {
                                    id: magicFunction.addSingleScanEntity,
                                    modifier: {
                                        cluster_name: "targeting_shoot"
                                    }
                                }
                            }
                        }
                    }
                },
                {
                    id: magicFunction.castAtScanEntity,
                    modifier: {
                        cluster_name: "targeting_shoot",
                        spell: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.castCooldown,
                                        modifier: {
                                            target: "actor",
                                            cooldown_spell: "targeting_shoot",
                                            duration: {
                                                magic_attributes: [
                                                    {
                                                        magic_type: "void_magic",
                                                        multiply: 80,
                                                        additive: 200
                                                    },
                                                    {
                                                        magic_type: "void_magic",
                                                        multiply: -16,
                                                        additive: 200
                                                    }
                                                ]
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.castAtActor,
                                        modifier: {
                                            spell: {
                                                id: magicFunction.afterProjectileCast,
                                                modifier: {
                                                    count: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "void_magic",
                                                                multiply: 80,
                                                                additive: 145
                                                            }
                                                        ]
                                                    },
                                                    enable_cooldown: false,
                                                    ticking_duration: true,
                                                    can_cancel: false,
                                                    passthru_source: true,
                                                    spell: {
                                                        id: magicFunction.burstCast,
                                                        modifier: {
                                                            duration: {
                                                                magic_attributes: [
                                                                    {
                                                                        magic_type: "void_magic",
                                                                        multiply: 80,
                                                                        additive: 145
                                                                    }
                                                                ]
                                                            },
                                                            delay: 4,
                                                            spell: {
                                                                id: magicFunction.castMultipleSpell,
                                                                modifier: {
                                                                    spell: [
                                                                        {
                                                                            id: magicFunction.setKnockbackToTarget,
                                                                            modifier: {
                                                                                target: "source",
                                                                                offset: {
                                                                                    x: 0,
                                                                                    y: 1,
                                                                                    z: 0
                                                                                },
                                                                                mix: {
                                                                                    magic_attributes: [
                                                                                        {
                                                                                            magic_type: "void_magic",
                                                                                            multiply: 0.05,
                                                                                            additive: 0.4,
                                                                                            max: 0.9,
                                                                                            min: 0.4
                                                                                        }
                                                                                    ]
                                                                                }
                                                                            }
                                                                        },
                                                                        {
                                                                            id: magicFunction.castAtScanEntity,
                                                                            modifier: {
                                                                                cluster_name: "targeting_shoot",
                                                                                empty_spell: {
                                                                                    id: magicFunction.stopCast,
                                                                                    modifier: {}
                                                                                }
                                                                            }
                                                                        },
                                                                        {   
                                                                            id: magicFunction.sourceTest,
                                                                            modifier: {
                                                                                blocking: {
                                                                                    operator: "<",
                                                                                    value: 0.1
                                                                                },
                                                                                spell: {
                                                                                    id: magicFunction.stopCast,
                                                                                    modifier: {}
                                                                                }
                                                                            }
                                                                        }
                                                                    ]
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.summonAtLocation,
                                        modifier: {
                                            type: "amw:targeting_placeholder",
                                            despawn: {
                                                magic_attributes: [
                                                    {
                                                        magic_type: "void_magic",
                                                        multiply: 80,
                                                        additive: 145
                                                    }
                                                ]
                                            },
                                            copy_rotation: false,
                                            spell: {
                                                id: magicFunction.burstCast,
                                                modifier: {
                                                    duration: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "void_magic",
                                                                multiply: 80,
                                                                additive: 140
                                                            }
                                                        ]
                                                    },
                                                    spell: {
                                                        id: magicFunction.castMultipleSpell,
                                                        modifier: {
                                                            spell: [
                                                                {
                                                                    id: magicFunction.playAnimation,
                                                                    modifier: {
                                                                        animation: "animation.general.invisible_root",
                                                                        show_to: "except_actor"
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.castAtScanEntity,
                                                                    modifier: {
                                                                        cluster_name: "targeting_shoot",
                                                                        empty_spell: {
                                                                            id: magicFunction.castMultipleSpell,
                                                                            modifier: {
                                                                                spell: [
                                                                                    {
                                                                                        id: magicFunction.despawnTarget,
                                                                                        modifier: {
                                                                                            target: "source"
                                                                                        }
                                                                                    },
                                                                                    {
                                                                                        id: magicFunction.stopCast,
                                                                                        modifier: {}
                                                                                    }
                                                                                ]
                                                                            }
                                                                        }
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.teleportToTarget,
                                                                    modifier: {
                                                                        use_rotation: false,
                                                                        offset: {
                                                                            x: 0, y: 1, z: 0
                                                                        }
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                ]
                            }
                        }
                    }
                }
            ]
        },
        description: "Marks a target making them the focus for other targeted spells or attacks"
    },
    "aqua_surfing": {
        name: "Aqua Surfing",
        path: "textures/ui/magic_list/aqua_surfing",
        attribute: [ "manipulation", "water" ],
        grade: "advance",
        type: "action",
        cast_duration: 20,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 27,
        function: magicFunction.burstCast,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "water_magic",
                        multiply: 200,
                        additive: 600
                    }
                ]
            },
            enable_cooldown: true,
            can_cancel: true,
            force_slot: false,
            spell: {   
                id: magicFunction.sourceTest,
                modifier: {
                    is_swimming: true,
                    spell: {
                        id: magicFunction.setKnockbackToTarget,
                        modifier: {
                            target: "view"
                        }
                    }
                }
            }
        },
        description: "Enhances the caster's swimming speed allowing them to move through water with great haste"
    },
    "portals": {
        name: "Portals",
        path: "textures/ui/magic_list/portals",
        attribute: [ "creation", "void" ],
        grade: "advance",
        type: "action",
        cast_duration: 50,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 46,
        function: magicFunction.castSpellInlineDistance,
        modifier: {
            range: 64,
            spell_from: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.castCooldown,
                            modifier: {
                                target: "actor",
                                cooldown_spell: "portals",
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "void_magic",
                                            multiply: 50,
                                            additive: 900
                                        }
                                    ]
                                }
                            }
                        },
                        {
                            id: magicFunction.setupSingleScan,
                            modifier: {
                                cluster_name: "portal_red",
                                restart_cluster: true,
                                duration: 360
                            }
                        },
                        {
                            id: magicFunction.setupSingleScan,
                            modifier: {
                                cluster_name: "portal_blue",
                                restart_cluster: true,
                                duration: 360
                            }
                        },
                        {
                            id: magicFunction.setupSingleScan,
                            modifier: {
                                cluster_name: "portal_teleported",
                                restart_cluster: true,
                                duration: 360
                            }
                        },
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 350,
                                delay: 2,
                                enable_cooldown: false,
                                spell: {
                                    id: magicFunction.sequenceCast,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: {
                                                        x: 4,
                                                        y: 4,
                                                        z: 4
                                                    },
                                                    offset: {
                                                        x: 0,
                                                        y: 2,
                                                        z: 0
                                                    },
                                                    include_actor: true,
                                                    impact: {
                                                        id: magicFunction.castMultipleSpell,
                                                        modifier: {
                                                            spell: [
                                                                {
                                                                    id: magicFunction.sourceTest,
                                                                    modifier: {
                                                                        single_scan: {
                                                                            exclude: {
                                                                                name: [ "portal_teleported" ]
                                                                            }
                                                                        },
                                                                        spell: {
                                                                            id: magicFunction.addSingleScan,
                                                                            modifier: {
                                                                                cluster_name: "portal_teleported",
                                                                                duration: 20
                                                                            }
                                                                        }
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.sourceTest,
                                                                    modifier: {
                                                                        single_scan: {
                                                                            include: {
                                                                                name: [ "portal_teleported" ]
                                                                            }
                                                                        },
                                                                        spell: {
                                                                            id: magicFunction.addSingleScanEntity,
                                                                            modifier: {
                                                                                cluster_name: "portal_blue",
                                                                                duration: 3
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    }
                                                }
                                            },
                                            {
                                                id: magicFunction.castAtScanEntity,
                                                modifier: {
                                                    cluster_name: "portal_red",
                                                    spell: {
                                                        id: magicFunction.sourceTest,
                                                        modifier: {
                                                            single_scan: {
                                                                include: {
                                                                    name: [ "portal_teleported" ]
                                                                }
                                                            },
                                                            spell: {
                                                                id: magicFunction.castMultipleSpell,
                                                                modifier: {
                                                                    spell: [
                                                                        {
                                                                            id: magicFunction.removeSingleScanEntity,
                                                                            modifier: {
                                                                                cluster_name: "portal_red"
                                                                            }
                                                                        },
                                                                        {
                                                                            id: magicFunction.addSingleScan,
                                                                            modifier: {
                                                                                cluster_name: "portal_teleported",
                                                                                duration: 20
                                                                            }
                                                                        },
                                                                        {
                                                                            id: magicFunction.teleportToTarget,
                                                                            modifier: {
                                                                                target: "source"
                                                                            }
                                                                        }
                                                                    ]
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 4,
                                duration: 350,
                                height: 2,
                                r: 0.6,
                                g: 0.1,
                                b: 0.3,
                                a: 0.3
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 1,
                                duration: 350,
                                height: 4,
                                r: 1.0,
                                g: 0.7,
                                b: 0.9,
                                a: 0.8
                            }
                        }
                    ]
                }
            },
            spell_to: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 350,
                                delay: 2,
                                enable_cooldown: false,
                                spell: {
                                    id: magicFunction.sequenceCast,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: {
                                                        x: 4,
                                                        y: 4,
                                                        z: 4
                                                    },
                                                    offset: {
                                                        x: 0,
                                                        y: 2,
                                                        z: 0
                                                    },
                                                    include_actor: true,
                                                    impact: {
                                                        id: magicFunction.castMultipleSpell,
                                                        modifier: {
                                                            spell: [
                                                                {
                                                                    id: magicFunction.sourceTest,
                                                                    modifier: {
                                                                        single_scan: {
                                                                            exclude: {
                                                                                name: [ "portal_teleported" ]
                                                                            }
                                                                        },
                                                                        spell: {
                                                                            id: magicFunction.addSingleScan,
                                                                            modifier: {
                                                                                cluster_name: "portal_teleported",
                                                                                duration: 20
                                                                            }
                                                                        }
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.sourceTest,
                                                                    modifier: {
                                                                        single_scan: {
                                                                            include: {
                                                                                name: [ "portal_teleported" ]
                                                                            }
                                                                        },
                                                                        spell: {
                                                                            id: magicFunction.addSingleScanEntity,
                                                                            modifier: {
                                                                                cluster_name: "portal_red",
                                                                                duration: 3
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    }
                                                }
                                            },
                                            {
                                                id: magicFunction.castAtScanEntity,
                                                modifier: {
                                                    cluster_name: "portal_blue",
                                                    spell: {
                                                        id: magicFunction.sourceTest,
                                                        modifier: {
                                                            single_scan: {
                                                                include: {
                                                                    name: [ "portal_teleported" ]
                                                                }
                                                            },
                                                            spell: {
                                                                id: magicFunction.castMultipleSpell,
                                                                modifier: {
                                                                    spell: [
                                                                        {
                                                                            id: magicFunction.removeSingleScanEntity,
                                                                            modifier: {
                                                                                cluster_name: "portal_blue"
                                                                            }
                                                                        },
                                                                        {
                                                                            id: magicFunction.addSingleScan,
                                                                            modifier: {
                                                                                cluster_name: "portal_teleported",
                                                                                duration: 20
                                                                            }
                                                                        },
                                                                        {
                                                                            id: magicFunction.teleportToTarget,
                                                                            modifier: {
                                                                                target: "source"
                                                                            }
                                                                        }
                                                                    ]
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 4,
                                duration: 350,
                                height: 2,
                                r: 0.1,
                                g: 0.3,
                                b: 0.6,
                                a: 0.3
                            }
                        },
                        {
                            id: magicFunction.createBoxParticleFromSource,
                            modifier: {
                                size: 1,
                                duration: 350,
                                height: 4,
                                r: 0.7,
                                g: 0.9,
                                b: 1.0,
                                a: 0.8
                            }
                        }
                    ]
                }
            }
        },
        description: "Creates two linked portals: an entry point and an exit point allowing instant travel between them"
    },
    "wind_whirl": {
        name: "Wind Whirl",
        path: "textures/ui/magic_list/wind_whirl",
        attribute: [ "manipulation", "wind" ],
        grade: "intermediate",
        type: "combat",
        cast_duration: 13,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 20,
        function: magicFunction.burstCast,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "wind_magic",
                        multiply: 40,
                        additive: 80
                    }
                ]
            },
            delay: 4,
            enable_cooldown: true,
            use_animation: false,
            can_cancel: true,
            force_slot: true,
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 4,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.sourceTest,
                                                modifier: {
                                                    is_on_ground: true,
                                                    spell: {
                                                        id: magicFunction.setKnockbackToTarget,
                                                        modifier: {
                                                            target: "view",
                                                            strength: 0.7,
                                                            multiplier: { x: 1, y: 0, z: 1 }
                                                        }
                                                    }
                                                }
                                            },
                                            {
                                                id: magicFunction.sourceTest,
                                                modifier: {
                                                    is_on_ground: false,
                                                    spell: {
                                                        id: magicFunction.setKnockbackToTarget,
                                                        modifier: {
                                                            target: "view",
                                                            strength: 0.8,
                                                            offset: { x: 0, y: -1, z: 0 }
                                                        }
                                                    }
                                                }
                                            },
                                            {
                                                id: magicFunction.playAnimation,
                                                modifier: {
                                                    animation: "animation.item_hand.center_pull",
                                                    controller: "pulling_controller"
                                                }
                                            },
                                            {
                                                id: magicFunction.playAnimation,
                                                modifier: {
                                                    animation: "animation.item_hand.rotation_left",
                                                    stop_state: "query.cooldown_time_remaining <= 0"
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.distanceTarget,
                            modifier: {
                                distance: 2,
                                exclude_families: "none",
                                impact: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.damageToSource,
                                                modifier: {
                                                    from: "actor",
                                                    strength: {
                                                        magic_attributes: [
                                                            {
                                                                magic_type: "wind_magic",
                                                                multiply: 2,
                                                                additive: 2
                                                            }
                                                        ]
                                                    }
                                                }
                                            },
                                            {
                                                id: magicFunction.setKnockbackToTarget,
                                                modifier: {
                                                    target: "source",
                                                    inverse: true,
                                                    multiplier: { x: 4, y: 0.5, z: 4 },
                                                    offset: { x: 0, y: -1, z: 0 }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Channels wind magic into a spinning melee attack damaging all entities surrounding the caster"
    },
    "electrocute": {
        name: "Electrocute",
        path: "textures/ui/magic_list/electrocute",
        attribute: [ "manipulation", "thunder" ],
        grade: "intermediate",
        type: "combat",
        cast_duration: 13,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 30,
        function: magicFunction.castSpellAtHit,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "thunder_magic",
                        multiply: 3,
                        additive: 2
                    }
                ]
            },
            enable_cooldown: true,
            can_cancel: true,
            ticking_duration: false,
            spell: {
                id: magicFunction.sequenceCast,
                modifier: {
                    delay: 5,
                    spell: [
                        {
                            id: magicFunction.thunderStreak,
                            modifier: {
                                strength: {
                                    magic_attributes: [
                                        {
                                            magic_type: "thunder_magic",
                                            multiply: 1,
                                            additive: 2
                                        }
                                    ]
                                }
                            }
                        },
                        {
                            id: magicFunction.distanceTarget,
                            modifier: {
                                single_scan: true,
                                distance: 7,
                                exclude_families: [ "inanimate" ],
                                impact: {
                                    id: magicFunction.thunderStreak,
                                    modifier: {
                                        strength: {
                                            magic_attributes: [
                                                {
                                                    magic_type: "thunder_magic",
                                                    multiply: 0.5,
                                                    additive: 1
                                                }
                                            ]
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            },
            stop_spell: {
                id: magicFunction.castCooldown,
                modifier: {
                    cooldown_spell: "electrocute",
                    duration: {
                        magic_attributes: [
                            {
                                magic_type: "thunder_magic",
                                multiply: -15,
                                additive: 200
                            }
                        ]
                    }
                }
            }
        },
        description: "Imbues the caster's next melee attack with lightning energy shocking the target"
    },
    "gravity_pull_attack": {
        name: "Gravity Pull Attack",
        path: "textures/ui/magic_list/gravity_pull_attack",
        attribute: [ "manipulation", "void" ],
        grade: "intermediate",
        type: "combat",
        cast_duration: 18,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 20,
        function: magicFunction.castSpellAtHit,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "void_magic",
                        multiply: 1,
                        additive: 2
                    }
                ]
            },
            enable_cooldown: true,
            can_cancel: true,
            ticking_duration: false,
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.createParticle,
                            modifier: {
                                particle: "magic:animated_plane_circle",
                                offset: {
                                    x: 0,
                                    y: 0.5,
                                    z: 0
                                },
                                data: [
                                    {
                                        name: "size",
                                        data: 4
                                    },
                                    {
                                        name: "offset",
                                        data: {
                                            x: 0,
                                            y: 31,
                                            z: 0
                                        }
                                    },
                                    {
                                        name: "animation_and_duration",
                                        data: {
                                            x: 1,
                                            y: -1,
                                            z: 0.75
                                        }
                                    },
                                    {
                                        name: "frame",
                                        data: {
                                            x: 7,
                                            y: 31,
                                            z: 0
                                        }
                                    },
                                    {
                                        name: "color_from",
                                        data: {
                                            red: 0.46,
                                            green: 0.24,
                                            blue: 1.0,
                                            alpha: 1.0
                                        }
                                    },
                                    {
                                        name: "color_to",
                                        data: {
                                            red: 1.0,
                                            green: 1.0,
                                            blue: 1.0,
                                            alpha: 1.0
                                        }
                                    }
                                ]
                            }
                        },
                        {
                            id:  magicFunction.burstCast,
                            modifier: {
                                duration: 20,
                                enable_cooldown: false,
                                can_cancel: false,
                                force_slot: false,
                                spell: {
                                    id:  magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 4,
                                        impact: {
                                            id: magicFunction.setKnockbackToTarget,
                                            modifier: {
                                                target: "source",
                                                offset: { x: 0, y: -1, z: 0 },
                                                strength: 1.25
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            },
            stop_spell: {
                id: magicFunction.castCooldown,
                modifier: {
                    cooldown_spell: "gravity_pull_attack",
                    duration: {
                        magic_attributes: [
                            {
                                magic_type: "void_magic",
                                multiply: -15,
                                additive: 300
                            }
                        ]
                    }
                }
            }
        },
        description: "Imbues the caster's next melee attack with gravitational force pulling the struck target closer"
    },
    "magical_sword": {
        name: "Magical Sword",
        path: "textures/ui/magic_list/magical_sword",
        attribute: [ "creation", "void" ],
        grade: "intermediate",
        type: "combat",
        cast_duration: 5,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 15,
        function: magicFunction.castStackedSpell,
        modifier: {
            texture: "textures/ui/magic_cast_stack_combat",
            amount: 5,
            reset_cooldown: false,
            render_type: "asc",
            duration: 500,
            spell: {
                id: magicFunction.castProjectile,
                modifier: {
                    type: "amw:thrown_item_projectile<absolute>",
                    power: 3,
                    despawn: 600,
                    spell: {
                        id: magicFunction.addSingleScanEntity,
                        modifier: {
                            cluster_name: "magical_sword_entity"
                        }
                    }
                }
            },
            start_spell: {
                id: magicFunction.setupSingleScan,
                modifier: {
                    cluster_name: "magical_sword_entity",
                    restart_cluster: true,
                    duration: 620
                }
            },
            stop_spell: {
                id: magicFunction.castAtScanEntity,
                modifier: {
                    cluster_name: "magical_sword_entity",
                    spell: {
                        id: magicFunction.sequenceCast,
                        modifier: {
                            delay: 100,
                            spell: [
                                {
                                    id: magicFunction.setKnockbackToTarget,
                                    modifier: {
                                        target: "actor",
                                        offset: { x: 0, y: 2, z: 0 },
                                        strength: 3
                                    }
                                },
                                {
                                    id: magicFunction.despawnTarget,
                                    modifier: {}
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Conjures a sword made of pure magic and hurls it towards the targeted direction"
    },
    "burning_slash": {
        name: "Burning Slash",
        path: "textures/ui/magic_list/burning_slash",
        attribute: [ "manipulation", "fire" ],
        grade: "intermediate",
        type: "combat",
        cast_duration: 5,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 15,
        function: magicFunction.castStackedSpell,
        modifier: {
            texture: "textures/ui/magic_cast_stack_combat",
            amount: {
                magic_attributes: [
                    {
                        magic_type: "fire_magic",
                        multiply: 0.5,
                        additive: 1,
                        max: 4,
                        to_int: true
                    }
                ]
            },
            reset_cooldown: true,
            render_type: "asc",
            duration: 200,
            spell: {
                id: magicFunction.castMultipleSpell,
                modifier: {
                    spell: [
                        {
                            id: magicFunction.burstCast,
                            modifier: {
                                duration: 4,
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.playAnimation,
                                                modifier: {
                                                    animation: "animation.item_hand.rotation_left",
                                                    blend: 0.6
                                                }
                                            },
                                            {
                                                id: magicFunction.playAnimation,
                                                modifier: {
                                                    animation: "animation.item_hand.center_pull",
                                                    controller: "pulling_controller"
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.createSourceDummy,
                            modifier: {
                                spell: {
                                    id: magicFunction.castMultipleSpell,
                                    modifier: {
                                        spell: [
                                            {
                                                id: magicFunction.createParticle,
                                                modifier: {
                                                    particle: "magic:fire_slash",
                                                    offset: {
                                                        x: 0,
                                                        y: 1.25,
                                                        z: 0
                                                    },
                                                    data: [
                                                        {
                                                            name: "rotation",
                                                            data: "rotation"
                                                        },
                                                        {
                                                            name: "distance",
                                                            data: 270
                                                        },
                                                        {
                                                            name: "speed",
                                                            data: 4
                                                        },
                                                        {
                                                            name: "amount",
                                                            data: 4
                                                        }
                                                    ]
                                                }
                                            },
                                            {
                                                id: magicFunction.distanceTarget,
                                                modifier: {
                                                    distance: 6,
                                                    impact: {
                                                        id: magicFunction.castMultipleSpell,
                                                        modifier: {
                                                            spell: [
                                                                {
                                                                    id: magicFunction.setKnockbackToTarget,
                                                                    modifier: {
                                                                        target: "source",
                                                                        inverse: true,
                                                                        offset: { x: 0, y: -1, z: 0 },
                                                                        strength: 1.25
                                                                    }
                                                                },
                                                                {
                                                                    id: magicFunction.setFire,
                                                                    modifier: {
                                                                        strength: {
                                                                            magic_attributes: [
                                                                                {
                                                                                    magic_type: "fire_magic",
                                                                                    multiply: 1,
                                                                                    additive: 2
                                                                                }
                                                                            ]
                                                                        }
                                                                    }
                                                                }
                                                            ]
                                                        }
                                                    }
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        }
                    ]
                }
            },
            stop_spell: {
                id: magicFunction.castCooldown,
                modifier: {
                    cooldown_spell: "burning_slash",
                    duration: {
                        magic_attributes: [
                            {
                                magic_type: "fire_magic",
                                multiply: -5,
                                additive: 100,
                                min: 20
                            }
                        ]
                    }
                }
            }
        },
        description: "Imbues the caster's next melee attack with fire setting the target ablaze"
    },
    "chain_damage": {
        name: "Chain Damage",
        path: "textures/ui/magic_list/chain_damage",
        attribute: [ "manipulation", "void" ],
        grade: "intermediate",
        type: "combat",
        cast_duration: 18,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 33,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.setupSingleScan,
                    modifier: {
                        cluster_name: "chain_damage_control",
                        restart_cluster: true,
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "thunder_magic",
                                    multiply: 40,
                                    additive: 205
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castSpellAtHit,
                    modifier: {
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "thunder_magic",
                                    multiply: 40,
                                    additive: 200
                                }
                            ]
                        },
                        enable_cooldown: true,
                        can_cancel: true,
                        ticking_duration: true,
                        set_damage_path: "modifier>spell>0>modifier>spell>modifier>strength",
                        damage_percentage: {
                            magic_attributes: [
                                {
                                    magic_type: "thunder_magic",
                                    multiply: 0.09,
                                    additive: 0.1
                                }
                            ]
                        },
                        spell: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.castAtScanEntity,
                                        modifier: {
                                            cluster_name: "chain_damage_control",
                                            spell: {
                                                id: magicFunction.castMultipleSpell,
                                                modifier: {
                                                    spell: [
                                                        {
                                                            id: magicFunction.damageToSource,
                                                            modifier: {
                                                                strength: 1
                                                            }
                                                        },
                                                        {
                                                            id: magicFunction.createLineSpellActorToSource,
                                                            modifier: {
                                                                r: 0.39,
                                                                g: 0.1,
                                                                b: 0.6,
                                                                duration: 5,
                                                                start: "self",
                                                                end: "source"
                                                            }
                                                        }
                                                    ]
                                                }
                                            }
                                        }
                                    },
                                    {
                                        id: magicFunction.addSingleScanEntity,
                                        modifier: {
                                            cluster_name: "chain_damage_control"
                                        }
                                    }
                                ]
                            }
                        },
                        stop_spell: {
                            id: magicFunction.castCooldown,
                            modifier: {
                                cooldown_spell: "gravity_pull_attack",
                                duration: 100
                            }
                        }
                    }
                }
            ]
        },
        description: "Imbues the caster's attack with chaining energy causing it to jump from the primary target to additional nearby enemies"
    },
    "poisonus_attack": {
        name: "Poisonus Attack",
        path: "textures/ui/magic_list/poisonus_attack",
        attribute: [ "manipulation", "water", "dark" ],
        grade: "intermediate",
        type: "combat",
        cast_duration: 18,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 43,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.castCooldown,
                    modifier: {
                        cooldown_spell: "poisonus_attack",
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "water_magic",
                                    multiply: 60,
                                    additive: 250
                                },
                                {
                                    magic_type: "water_magic",
                                    multiply: -10,
                                    additive: 120
                                }
                            ]
                        }
                    }
                },
                {
                    id: magicFunction.castSpellAtHit,
                    modifier: {
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "water_magic",
                                    multiply: 60,
                                    additive: 200
                                }
                            ]
                        },
                        enable_cooldown: true,
                        can_cancel: false,
                        ticking_duration: true,
                        spell: {
                            id: magicFunction.setEffect,
                            modifier: {
                                effect: "poison",
                                particle: true,
                                amplifier: {
                                    magic_attributes: [
                                        {
                                            magic_type: "dark_magic",
                                            multiply: 0.4,
                                            additive: 0
                                        }
                                    ],
                                    to_int: true
                                },
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "water_magic",
                                            multiply: 10,
                                            additive: 30
                                        }
                                    ]
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Imbues the caster's next melee attack with venom poisoning the target"
    },
    "provoke": {
        name: "Provoke",
        path: "textures/ui/magic_list/provoke",
        attribute: [ "manipulation", "light" ],
        grade: "intermediate",
        type: "combat",
        cast_duration: 13,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 42,
        function: magicFunction.castMultipleSpell,
        modifier: {
            spell: [
                {
                    id: magicFunction.createParticle,
                    modifier: {
                        particle: "magic:animated_plane_circle",
                        offset: {
                            x: 0,
                            y: 0.5,
                            z: 0
                        },
                        data: [
                            {
                                name: "size",
                                data: 12
                            },
                            {
                                name: "offset",
                                data: {
                                    x: 0,
                                    y: 31,
                                    z: 0
                                }
                            },
                            {
                                name: "animation_and_duration",
                                data: {
                                    x: 1,
                                    y: -1,
                                    z: 0.35
                                }
                            },
                            {
                                name: "frame",
                                data: {
                                    x: 2,
                                    y: 31,
                                    z: 0
                                }
                            },
                            {
                                name: "color_from",
                                data: {
                                    red: 1.0,
                                    green: 0.91,
                                    blue: 0.38,
                                    alpha: 0.1
                                }
                            },
                            {
                                name: "color_to",
                                data: {
                                    red: 1.0,
                                    green: 1.0,
                                    blue: 1.0,
                                    alpha: 1.0
                                }
                            }
                        ]
                    }
                },
                {
                    id: magicFunction.setAttributeTarget,
                    modifier: {
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: 20,
                                    additive: 60
                                }
                            ]
                        },
                        attributes: [
                            {
                                type: "minecraft:movement",
                                multiply: 0.4
                            }
                        ],
                        prevent_jump: true
                    }
                },
                {
                    id: magicFunction.burstCast,
                    modifier: {
                        duration: {
                            magic_attributes: [
                                {
                                    magic_type: "light_magic",
                                    multiply: 20,
                                    additive: 60
                                }
                            ]
                        },
                        enable_cooldown: true,
                        use_animation: false,
                        can_cancel: true,
                        spell: {
                            id: magicFunction.castMultipleSpell,
                            modifier: {
                                spell: [
                                    {
                                        id: magicFunction.createBoxParticleFromSource,
                                        modifier: {
                                            size: 0.75,
                                            duration: 5,
                                            height: 1.5,
                                            r: 1.0,
                                            g: 0.91,
                                            b: 0.38,
                                            a: 0.4
                                        }
                                    },
                                    {
                                        id: magicFunction.playAnimation,
                                        modifier: {
                                            animation: "animation.item_hand.rising",
                                            controller: "pulling_controller"
                                        }
                                    },
                                    {
                                        id: magicFunction.distanceTarget,
                                        modifier: {
                                            distance: 21,
                                            exclude_families: [ "inanimate", "animal" ],
                                            impact: {
                                                id: magicFunction.navigationToTarget,
                                                modifier: {
                                                    multiply: 0.6,
                                                    offset: {
                                                        x: 0, 
                                                        y: 1, 
                                                        z: 0
                                                    }
                                                }
                                            }
                                        }
                                    }
                                ]
                            }
                        },
                        stop_spell: {
                            id: magicFunction.castCooldown,
                            modifier: {
                                cooldown_spell: "provoke",
                                duration: {
                                    magic_attributes: [
                                        {
                                            magic_type: "light_magic",
                                            multiply: -5,
                                            additive: 100
                                        }
                                    ]
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Provokes and taunts nearby entities forcing them to target and move towards the caster"
    },
    "blood_surge": {
        name: "Blood Surge",
        path: "textures/ui/magic_list/blood_surge",
        attribute: [ "manipulation", "dark", "water" ],
        grade: "intermediate",
        type: "combat",
        cast_duration: 9,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 12,
        function: magicFunction.castStackedSpell,
        modifier: {
            texture: "textures/ui/magic_cast_stack_combat",
            amount: 3,
            render_type: "desc",
            duration: {
                magic_attributes: [
                    {
                        magic_type: "dark_magic",
                        multiply: -50,
                        additive: 600,
                        min: 200
                    }
                ]
            },
            spell: {
                id: magicFunction.sequenceCast,
                modifier: {
                    delay: 1,
                    spell: [
                        {
                            id: magicFunction.createParticle,
                            modifier: {
                                particle: "magic:animated_moving_dots",
                                offset: {
                                    x: 0,
                                    y: 1.5,
                                    z: 0
                                },
                                data: [
                                    {
                                        name: "size_and_lifetime",
                                        data: {
                                            x: 0.025,
                                            y: 0.3,
                                            z: 1
                                        }
                                    },
                                    {
                                        name: "direction",
                                        data: "view"
                                    },
                                    {
                                        name: "distance",
                                        data: 20
                                    },
                                    {
                                        name: "color",
                                        data: {
                                            red: 0.7,
                                            green: 0.1,
                                            blue: 0.08,
                                            alpha: 1.0
                                        }
                                    }
                                ]
                            }
                        },
                        {
                            id: magicFunction.castSpellInlineView,
                            modifier: {
                                distance: 1.5,
                                deadzone: 1,
                                gap: 0.5,
                                spell: {
                                    id: magicFunction.createParticle,
                                    modifier: {
                                        particle: "magic:animated_plane_circle_direction",
                                        data: [
                                            {
                                                name: "size",
                                                data: 3.5
                                            },
                                            {
                                                name: "offset",
                                                data: {
                                                    x: 0,
                                                    y: 2,
                                                    z: 0
                                                }
                                            },
                                            {
                                                name: "direction",
                                                data: "view"
                                            },
                                            {
                                                name: "animation_and_duration",
                                                data: {
                                                    x: 0,
                                                    y: 1,
                                                    z: 0.35
                                                }
                                            },
                                            {
                                                name: "frame",
                                                data: {
                                                    x: 0,
                                                    y: 8,
                                                    z: 0
                                                }
                                            },
                                            {
                                                name: "color_from",
                                                data: {
                                                    red: 0.7,
                                                    green: 0.1,
                                                    blue: 0.08,
                                                    alpha: 1.0
                                                }
                                            },
                                            {
                                                name: "color_to",
                                                data: {
                                                    red: 0.4,
                                                    green: 0.0,
                                                    blue: 0.0,
                                                    alpha: 0.6
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castSpellInlineView,
                            modifier: {
                                distance: 2,
                                deadzone: 1.5,
                                gap: 0.5,
                                spell: {
                                    id: magicFunction.createParticle,
                                    modifier: {
                                        particle: "magic:animated_plane_circle_direction",
                                        data: [
                                            {
                                                name: "size",
                                                data: 1
                                            },
                                            {
                                                name: "offset",
                                                data: {
                                                    x: 0,
                                                    y: 2,
                                                    z: 0
                                                }
                                            },
                                            {
                                                name: "direction",
                                                data: "view"
                                            },
                                            {
                                                name: "animation_and_duration",
                                                data: {
                                                    x: 0,
                                                    y: 1,
                                                    z: 0.35
                                                }
                                            },
                                            {
                                                name: "frame",
                                                data: {
                                                    x: 0,
                                                    y: 8,
                                                    z: 0
                                                }
                                            },
                                            {
                                                name: "color_from",
                                                data: {
                                                    red: 0.7,
                                                    green: 0.1,
                                                    blue: 0.08,
                                                    alpha: 1.0
                                                }
                                            },
                                            {
                                                name: "color_to",
                                                data: {
                                                    red: 0.4,
                                                    green: 0.0,
                                                    blue: 0.0,
                                                    alpha: 0.6
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castSpellInlineView,
                            modifier: {
                                distance: 3.5,
                                deadzone: 2.5,
                                gap: 0.5,
                                spell: {
                                    id: magicFunction.createParticle,
                                    modifier: {
                                        particle: "magic:animated_plane_circle_direction",
                                        data: [
                                            {
                                                name: "size",
                                                data: 0.5
                                            },
                                            {
                                                name: "offset",
                                                data: {
                                                    x: 0,
                                                    y: 2,
                                                    z: 0
                                                }
                                            },
                                            {
                                                name: "direction",
                                                data: "view"
                                            },
                                            {
                                                name: "animation_and_duration",
                                                data: {
                                                    x: 0,
                                                    y: 1,
                                                    z: 0.35
                                                }
                                            },
                                            {
                                                name: "frame",
                                                data: {
                                                    x: 0,
                                                    y: 8,
                                                    z: 0
                                                }
                                            },
                                            {
                                                name: "color_from",
                                                data: {
                                                    red: 0.7,
                                                    green: 0.1,
                                                    blue: 0.08,
                                                    alpha: 1.0
                                                }
                                            },
                                            {
                                                name: "color_to",
                                                data: {
                                                    red: 0.4,
                                                    green: 0.0,
                                                    blue: 0.0,
                                                    alpha: 0.6
                                                }
                                            }
                                        ]
                                    }
                                }
                            }
                        },
                        {
                            id: magicFunction.castSpellInlineView,
                            modifier: {
                                distance: {
                                    magic_attributes: [
                                        {
                                            magic_type: "dark_magic",
                                            multiply: 1,
                                            additive: 4
                                        },
                                        {
                                            magic_type: "water_magic",
                                            multiply: 1.5,
                                            additive: 0
                                        }
                                    ]
                                },
                                deadzone: 1,
                                gap: 1,
                                enable_intersect: true,
                                spell: {
                                    id: magicFunction.distanceTarget,
                                    modifier: {
                                        distance: 2,
                                        include_actor: false,
                                        include_source: true,
                                        impact: {
                                            id: magicFunction.damageToSource,
                                            modifier: {
                                                strength: {
                                                    to_int: true,
                                                    magic_attributes: [
                                                        {
                                                            magic_type: "dark_magic",
                                                            multiply: 0.2,
                                                            additive: 1
                                                        },
                                                        {
                                                            magic_type: "water_magic",
                                                            multiply: 0.2,
                                                            additive: 0
                                                        }
                                                    ]
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ]
                }
            }
        },
        description: "Conjures and projects a sharp spike of solidified blood towards the target"
    },
    "blood_slash": {
        name: "Blood Slash",
        path: "textures/ui/magic_list/blood_slash",
        attribute: [ "manipulation", "dark", "water" ],
        grade: "intermediate",
        type: "create",
        cast_duration: 24,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 28,
        function: magicFunction.sequenceCast,
        modifier: {
            delay: 3,
            spell: [
                {
                    id: magicFunction.createParticle,
                    modifier: {
                        particle: "magic:magic_slash",
                        offset: {
                            x: 0,
                            y: 1.25,
                            z: 0
                        },
                        data: [
                            {
                                name: "size_duration_and_speed",
                                data: {
                                    x: 1,
                                    y: 0.5,
                                    z: 10
                                }
                            },
                            {
                                name: "direction",
                                data: "view"
                            },
                            {
                                name: "color",
                                data: {
                                    red: 0.7,
                                    green: 0.1,
                                    blue: 0.08,
                                    alpha: 1.0
                                }
                            }
                        ]
                    }
                },
                {
                    id: magicFunction.castSpellInlineView,
                    modifier: {
                        distance: 16,
                        deadzone: 1,
                        gap: 2,
                        enable_intersect: true,
                        spell: {
                            id: magicFunction.distanceTarget,
                            modifier: {
                                distance: 3,
                                include_actor: false,
                                include_source: true,
                                impact: {
                                    id: magicFunction.damageToSource,
                                    modifier: {
                                        strength: {
                                            to_int: true,
                                            magic_attributes: [
                                                {
                                                    magic_type: "dark_magic",
                                                    multiply: 0.4,
                                                    additive: 0.2
                                                },
                                                {
                                                    magic_type: "water_magic",
                                                    multiply: 0.4,
                                                    additive: 0.2
                                                }
                                            ]
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            ]
        },
        description: "Conjures a blade of blood energy and unleashes a ranged slash attack against the target"
    },
    "scorching_ash": {
        name: "Scorching Ash",
        path: "textures/ui/magic_list/scorching_ash",
        attribute: [ "manipulation", "fire", "wind" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 24,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 36,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: 32,
            create_new_source: true,
            impact: {
                id: magicFunction.distanceTarget,
                modifier: {
                    distance: {
                        magic_attributes: [
                            {
                                magic_type: "fire_magic",
                                multiply: 0.35,
                                additive: 3
                            },
                            {
                                magic_type: "wind_magic",
                                multiply: 0.35,
                                additive: 0
                            }
                        ]
                    },
                    include_actor: false,
                    include_source: true,
                    impact: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.createParticle,
                                    modifier: {
                                        particle: "magic:smoke_ash",
                                    }
                                },
                                {
                                    id: magicFunction.burstCast,
                                    modifier: {
                                        duration: 20,
                                        delay: 4,
                                        enable_cooldown: false,
                                        can_cancel: false,
                                        spell: {
                                            id: magicFunction.damageToSource,
                                            modifier: {
                                                strength: {
                                                    to_int: true,
                                                    magic_attributes: [
                                                        {
                                                            magic_type: "fire_magic",
                                                            multiply: 0.2,
                                                            additive: 0.2
                                                        },
                                                        {
                                                            magic_type: "wind_magic",
                                                            multiply: 0.2,
                                                            additive: 0.2
                                                        }
                                                    ]
                                                }
                                            }
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            }
        },
        description: "Ignites the air around the targeted entity scorching both the target and those nearby"
    },
    "ricochet_trident": {
        name: "Ricochet Trident",
        path: "textures/ui/magic_list/ricochet_trident",
        attribute: [ "transmutation", "nature" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 25,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 17,
        function: magicFunction.castProjectile,
        modifier: {
            type: "amw:magic_thrown_trident",
            power: 2.9,
            despawn: 200,
            spell: {
                id: magicFunction.setBounceProjectile,
                modifier: {
                    max_step: 2,
                    bounce_strength: 1.0
                }
            }
        },
        description: "Throws a magical trident that ricochets between multiple targets"
    },
    "everlasting_jump": {
        name: "Everlasting Jump",
        path: "textures/ui/magic_list/everlasting_jump",
        attribute: [ "manipulation", "wind" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 35,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 19,
        function: magicFunction.burstCast,
        modifier: {
            duration: {
                magic_attributes: [
                    {
                        magic_type: "wind_magic",
                        multiply: 80,
                        additive: 100
                    }
                ]
            },
            can_cancel: true,
            enable_cooldown: true,
            use_animation: false,
            spell: {
                id: magicFunction.sourceTest,
                modifier: {
                    is_pressing_jumping: true,
                    spell: {
                        id: magicFunction.castMultipleSpell,
                        modifier: {
                            spell: [
                                {
                                    id: magicFunction.createParticle,
                                    modifier: {
                                        particle: "magic:wind_magic_effect",
                                        offset: {
                                            x: 0,
                                            y: 0.1,
                                            z: 0
                                        },
                                        data: []
                                    }
                                },
                                {
                                    id: magicFunction.setKnockbackToTarget,
                                    modifier: {
                                        target: "self",
                                        offset: {
                                            x: 0,
                                            y: 0.15,
                                            z: 0
                                        }
                                    }
                                }
                            ]
                        }
                    }
                }
            },
            stop_spell: {
                id: magicFunction.castCooldown,
                modifier: {
                    cooldown_spell: "everlasting_jump",
                    duration: {
                        magic_attributes: [
                            {
                                magic_type: "wind_magic",
                                multiply: -18,
                                additive: 200
                            }
                        ]
                    }
                }
            }
        },
        description: "Creates a sustaining vortex of air at the caster's feet granting them the ability to jump repeatedly in mid-air"
    },
    "arrow_rain": {
        name: "Arrow Rain",
        path: "textures/ui/magic_list/arrow_rain",
        attribute: [ "creation", "dark", "nature" ],
        grade: "intermediate",
        type: "action",
        cast_duration: 10,
        incompatible_attributes_multiplier: 0.8,
        compatible_attributes_multiplier: 1,
        soul_cost: 12,
        function: magicFunction.castSpellAtView,
        modifier: {
            range: {
                magic_attributes: [
                    {
                        magic_type: "dark_magic",
                        multiply: 4,
                        additive: 16
                    },
                    {
                        magic_type: "nature_magic",
                        multiply: 2,
                        additive: 0
                    }
                ]
            },
            set_to_floor: true,
            impact: {
                id: magicFunction.castRandomLocationSpell,
                modifier: {
                    size: { x: 8, y: 1, z: 8 },
                    offset: { x: 0, y: 5, z: 0 },
                    strength: 1,
                    focus: "source",
                    spell: {
                        id: magicFunction.iterationCast,
                        modifier: {
                            iteration: {
                                magic_attributes: [
                                    {
                                        magic_type: "dark_magic",
                                        multiply: 3,
                                        additive: 5
                                    },
                                    {
                                        magic_type: "nature_magic",
                                        multiply: 2,
                                        additive: 0
                                    }
                                ]
                            },
                            delay: 2,
                            iteration_node: [
                                {
                                    path: "modifier>offset",
                                    node: {
                                        '0': { x: 0, y: 0, z: 0 },
                                        '5': { x: 0, y: 3, z: 0 },
                                        '10': { x: 0, y: 5, z: 0 },
                                        '15': { x: 0, y: 7, z: 0 },
                                        '20': { x: 0, y: 8, z: 0 },
                                        '25': { x: 0, y: 8.5, z: 0 },
                                        '30': { x: 0, y: 9, z: 0 }
                                    }
                                }
                            ],
                            spell:  {
                                id: magicFunction.castRandomLocationSpell,
                                modifier: {
                                    size: { x: 1, y: 1, z: 1 },
                                    offset: { x: 0, y: 0, z: 0 },
                                    strength: 1,
                                    focus: "view",
                                    spell: {
                                        id: magicFunction.castRandomRotatedSpell,
                                        modifier: {
                                            strength: 0.1,
                                            spell: {
                                                id: magicFunction.castProjectile,
                                                modifier: {
                                                    type: "amw:magic_arrow",
                                                    power: 2.9,
                                                    despawn: 200
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        description: "Creates a line of magical energy in the air at the target location from which a rain of arrows falls along the defined path"
    }
};

export function getMagicData(){
    return magic_data;
}
export function importMagicData(id, data){
    magic_data[id] = data;
}

const spell_keys = [ "name", "path", "attribute", "grade", "type", "cast_duration", "soul_cost", "incompatible_attributes_multiplier", "compatible_attributes_multiplier", "description" ]

export function registerMagicData(id, data){
    if(magic_data[data.identifier] != undefined){
        spell_keys.forEach(key =>{
            magic_data[data.identifier][key] = data[key];
        })
    }else{
        magic_data[data.identifier] = {
            function: data.identifier
        }
        spell_keys.forEach(key =>{
            magic_data[data.identifier][key] = data[key];
        })
    }
}

// let key = Object.keys(magic_data);
// let data = "";

// key.forEach(k =>{
//     data += k + ",\"" + magic_data[k].description + "\"\n";
// })

// console.warn(data)