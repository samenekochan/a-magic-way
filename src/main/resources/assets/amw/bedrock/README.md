First-person casting source data
===============================

The animations, item geometry and attachables are byte-for-byte copies from the
local A Magic Way Resource v1.9 reference. The runtime evaluates their Molang
expressions and keyframes; it does not replace the orbit or recoil with Java curves.

The casting and casting_done animations run on the PLAYER's rightitem slot.
The first_person and staff_size animations run on the attached ITEM's rightitem.
Those are separate parent/child nodes, not additive channels on one bone.

Vanilla desktop first-person arm pose:
https://github.com/Mojang/bedrock-samples/blob/v1.21.0.3/resource_pack/animations/player_firstperson.animation.json

Vanilla player entity scale (evaluated from scripts.scale, not a fitted multiplier):
https://github.com/Mojang/bedrock-samples/blob/v1.21.0.3/resource_pack/entity/player.entity.json

Player pivots (the older sample tag does not contain this geometry file):
https://github.com/Mojang/bedrock-samples/blob/d2c831e6028b60bb6bf19bc45de10b77df6eb8f0/resource_pack/models/entity/humanoid.custom.geo.json

The vanilla samples' terms are retained in vanilla/LICENSE.md.

Coordinate conventions were checked against Blockbench's Bedrock importer and
texture mesh preview, revision a9603c8f144de07ef2fad03102fe0ef648ff014e:
https://github.com/JannisX11/blockbench/blob/a9603c8f144de07ef2fad03102fe0ef648ff014e/js/formats/bedrock/bedrock.js
https://github.com/JannisX11/blockbench/blob/a9603c8f144de07ef2fad03102fe0ef648ff014e/js/outliner/types/texture_mesh.js

In that coordinate space, positions negate X, rotations negate X/Y, and rotations
apply X then Y then Z. Texture meshes use XZ texel geometry and ADD the converted
local pivot before rotation. Their origin conversion differs from a bone pivot.

Scope: the desktop first-person wield/charge/release rightitem chain. Java still
provides the item mesh, lighting, projection and existing staff crystal rendering.
This is not a general Bedrock renderer: VR, arbitrary attachable hierarchies and
every vanilla player animation are not interpreted here. Matching source data is
not proof of pixel-identical output across editions; gameplay comparison remains
necessary, especially for projection, idle movement and second-layer crystals.
