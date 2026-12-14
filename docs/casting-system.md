# Casting system boundaries

| Responsibility | Owner |
| --- | --- |
| Namespaced spell definitions, extension policies, fatal replacement conflicts | `spell/SpellRegistry` |
| Book compatibility and spell effect callback | `spell/SpellDefinition` |
| Pure duration/cost/cooldown calculation and numeric validation | `spell/CastingParameters` |
| Server item-use intent, sessions, interruption, resource accounting and cooldown | `spell/CastingService` |
| Accepted-cast movement multiplier and vanilla input slowdown compensation | `item/CastingWeaponUse`, `client/CastingMovement` |
| Soul capacity, regeneration and accounting | `soul/SoulService`, `soul/SoulMath` |
| Owner-only confirmed progress | `soul/CastingHudState`, `soul/CastingHudSync` |
| Original audio layers | `spell/CastingSounds` |
| Common particle cadence/color data | `spell/CastingParticles` |
| Client particle lifecycle and Particle Storm compatibility | `client/CastingParticleRenderer`, `client/ParticleStormCompat` |
| Source first-person rig and accepted playback | `client/BedrockItemAnimation`, `client/FirstPersonCasting`, `client/FirstPersonRigResources` |

`CastingService` resolves a spell from the frozen registry and creates immutable
`CastingParameters` when accepting a charge. The same parameters are used for
progress, readiness, soul deduction/refund and cooldown. Presentation does not
decide whether a spell is ready or whether it executes.

Numeric rejection includes non-finite efficiencies, duration/cost overflow and
book-efficiency overflow. In particular, overflowing compatibility must not
silently turn a spell into a zero-cost cast. The normal rounding and minimum
multipliers remain the existing port behavior.

The system deliberately keeps one server state machine rather than splitting
each transition into a separate manager. The pure calculator can be tested
without creating players or sending packets; particle-library details remain
outside server gameplay classes.

Casting movement uses the existing behavior component. NeoForge's movement input
event runs before vanilla multiplies both horizontal input axes by 0.2, so AMW
compensates for that factor and applies the server-approved weapon multiplier
exactly once. Unapproved, locked and cooldown-waiting use keeps normal input.
Releasing or interrupting use restores it through the existing casting state.
Mounted players retain vanilla vehicle controls. No movement attribute is
rewritten, preserving equipment/potion modifiers and movement-based FOV.

Built-in examples: wand 0.45, staff 0.25, amethyst wand 0.95. A component-bearing
item without explicit casting behavior uses 0.2. Values 0 and 1 are supported;
non-finite/out-of-range programmatic values are rejected by server preparation.

## Spell selection

Sneak and use a casting item with at least two spells in the active book.
The offhand book takes priority. Only slots within the book's capacity appear.

- With `fastSwap: false`, release use while still sneaking to advance one slot.
  The last slot wraps to the first. Releasing sneak first cancels the change.
- With `fastSwap: true`, use opens a wheel with up to nine slots, clockwise
  from the top. Click an icon or use the corresponding hotbar key (default
  1–9). Gold marks the current spell. Escape or a click on empty space
  cancels selection.
- The client setting `hud.even_fast_swap_spacing` defaults to `true`. The
  first spell stays at the top and the rest are evenly spaced clockwise.
  Set it to `false` to fill the original nine positions in order. This
  changes only the layout and preserves the book's slot order and hotkeys.
- Books containing more than nine spells always open at the top level.
  Each group shows its slot range and previews up to three spells. Gold
  marks the group containing the current selection. Click or use hotbar keys
  at each level. Right-click or press Backspace to return one level.
  For example, to select slot 256, choose 244–256, then 253–256, then
  the fourth spell. Browsing groups never changes the book or sends a
  selection to the server.

The server checks both held stacks and their components before writing
`selectedSlot`. The menu accepts one valid selection. The client sends only
the menu and button IDs. Selection preserves cooldown, durability and soul.
Unknown or disabled entries retain their positions and remain uncastable.
