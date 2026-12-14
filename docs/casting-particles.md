# Casting particles

The current port covers the five effects used by `main_a_magic_way.js` while
charging a spell. The ordinary `fireball` spell uses the original native fireball
entity; `fireball_effect` and `fire_impact` belong to other spells and are not
added to its flight or impact.

## Source data and renderer

Particle Storm **1.6.5** is an external dependency on both client and server.
Gradle downloads it from `https://maven.confluence.ink/releases`. Players install
the NeoForge 1.21.1 Particle Storm mod alongside AMW. Development clients and
GameTest servers receive it from Gradle without copying a JAR into `run/mods`.

- Original definitions: `assets/amw/bedrock/particles/*.particle.json`.
- Java-compatible definitions: `assets/amw/particle_definitions/*.json`.
- Original PNGs: `assets/amw/textures/particle/casting/`.

Only the definition IDs and texture references change in the compatible JSON.
Curves, nodes, gradients, motion, sizes and flipbook expressions remain from
A Magic Way Resource v1.9. The four PNGs are copied without pixel changes.

## Trigger schedule

The first four accepted charge ticks produce no new emitters. After that, the
world tick determines each layer's cadence, matching the original script:

| Effect | Interval |
| --- | --- |
| `amw:spell_particle` | 2 ticks |
| `amw:spell_circle` | 4 ticks |
| `amw:casting_effect_particle` | 4 ticks |
| `amw:spell_trail` | 10 ticks |
| `amw:spell_light` | Every tick |

The origin is two blocks ahead of the caster's eyes. The server selects the first
recognized elemental color from the effective spell definition's attributes and
syncs that color when needed. Unknown elements use white. The existing server
`CASTABLE` state controls whether clients emit anything; pending/cooldown/locked
use does not start particles. This adds no per-tick particle packets.

Each world tick is processed once. Pausing the integrated world or freezing game
ticks suspends emission, matching Particle Storm's simulation pause; client UI
ticks must not queue a burst of new emitters for resume.

The client renders nearby tracked players within 64 blocks. Minecraft's reduced
particle setting reduces emission; minimal disables it. Active AMW emitter leases
are capped at 2048 per client. These are presentation limits, not casting rules.

## Compatibility boundary

`CastingParticles` contains common color/cadence data and the color stream codec.
`CastingParticleRenderer` owns client scheduling, world cleanup and emitter leases.
`ParticleStormCompat` contains the library/renderer adaptations:

1. Particle Storm 1.6.5's linear interpolation reads beyond its last node at the
   lifetime endpoint. The preset-loaded event installs endpoint-safe linear
   sampling for these five effects only, using the unchanged source expressions
   and nodes. No library fork or Mixin is needed.
2. Some source UV expressions can step beyond their standalone PNG. Java packs
   particles into a shared atlas, where such UVs could display another sprite.
   A final component clamps sampling to the source sprite and applies the
   appropriate UV scale, preserving the source frames without atlas leakage.
3. Particle Storm 1.6.5 passes parametric rotation degrees directly to Java's
   radian billboard angle. A final component converts the unchanged source
   expression to radians during initialization and each update. This affects
   `spell_particle`, `spell_light` and `spell_trail`; initial spin already has its
   own correct conversion and is not converted again.

The current adapter limits each trigger to one one-second emitter cycle to avoid
accumulating infinite looping emitters. This adapter policy has not yet been
verified against the reference video's emitter behavior. Already-emitted
particles retain their own lifetimes and fade naturally. Level changes and
resource reloads clear leases.
Missing definitions are logged once per effect/reload instead of falling back to
the library's unrelated loading effect.

## Validation and next work

Server GameTests cover cadence, element priority, color encoding and invalid
network values. The private client fixture exercises actual item use, checks all
five effects produced particles and checks emitter cleanup after release.
Screenshots and logs supplement these checks; matching source definitions does
not alone certify visual identity with Bedrock. The user reported a substantial
behavior difference. The degree/radian mismatch is confirmed and corrected;
the overall particle behavior is still awaiting comparison and acceptance.

See [casting behavior](casting-system.md) for movement and spell selection.
