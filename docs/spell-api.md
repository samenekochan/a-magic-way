# Spell registration and extension policies

AMW uses complete namespaced IDs, such as `amw:fireball` and `example:fireball`.
These are different spells. Book contents store that ID and the selected slot;
they do not store a copy of the spell definition.

Use `SpellRegistry.INSTANCE` from **enqueued `FMLCommonSetupEvent` work**.
`CastingService.register(definition)` remains an alias for registering a base
definition. AMW finalizes the registry in enqueued `FMLLoadCompleteEvent` work,
after every mod's common setup work. Registration and policy changes after that
point throw `IllegalStateException`. This API is not a datapack/reload system.

## Operations

| Operation | Discovery/learning lists | Existing books | Server casting |
| --- | --- | --- | --- |
| `register(definition)` | Included by default | Resolves its full ID | Uses the definition |
| `hide(requestId, spellId)` | Excluded | Preserved | Still allowed |
| `disable(requestId, spellId)` | Excluded | Preserved | Rejected |
| `replace(requestId, spellId, definition)` | Uses effective definition and existing policies | Same stored ID | Uses replacement data and effect |

Request IDs name the extension responsible, for example `balance:slower_fireball`.
Include your mod's namespace. They identify requests in diagnostic reports; they
do not register new spell IDs. A request can be submitted before its target spell
is registered, so mods do not need to arrange their common setup queue order.

Hiding/disabling is additive: any such request applies. A replacement does not
undo either policy. There is deliberately no load-order priority, unhide/enable
override, or automatic winner between competing replacement requests.

## Register a spell that grants night vision

This example uses a separate NeoForge mod with the ID `example`. Compile it
against AMW and declare a required dependency on `amw` in `neoforge.mods.toml`.
For AMW `0.0.0-alpha`, a lower bound of `[0.0.0-alpha,)` includes the current
prerelease. A lower bound of `[0,)` excludes it.

```java
package example;

import java.util.List;
import com.github.samenekochan.amagicway.spell.SpellDefinition;
import com.github.samenekochan.amagicway.spell.SpellRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod("example")
public final class ExampleMod {
    public ExampleMod(IEventBus bus) {
        bus.addListener(ExampleMod::setup);
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            var nightSight = new SpellDefinition(
                ResourceLocation.parse("example:night_sight"),
                List.of("light"), "action", 0, 10, 4, 1, 1,
                (player, hand) -> player.addEffect(
                    new MobEffectInstance(MobEffects.NIGHT_VISION, 600)));
            SpellRegistry.INSTANCE.register(nightSight);
        });
    }
}
```

With the example mod installed, hold a staff and equip this book in the offhand.

```mcfunction
/give @s amw:staff
/give @s amw:grimore[amw:spell_book_contents={spells:["amw:fireball","example:night_sight"]}]
/amw:soul @s set 50
```

Sneak and release use to select the second slot. Stop sneaking, hold use until
ready, then release. A default staff and grimore with no player bonuses require
27 ticks and 4 soul. The caster gains 600 ticks of night vision.

### Effect contract

The last constructor argument is a `SpellDefinition.Effect`. Its only required
method, `cast`, receives the server player and the hand holding the casting item.
The example returns the result of
`player.addEffect`, so the spell succeeds only when the effect changes.

- Early release and insufficient soul skip `cast`.
- AMW charges soul before calling the effect. Return `true` to confirm the cast
  and apply normal durability, cooldown and release feedback.
- Returning `false` or throwing a `RuntimeException` refunds the spell cost and
  skips success feedback, durability and cooldown. AMW logs exceptions.
  Validate prerequisites before modifying the world. A refund cannot undo
  changes your callback has already made.

### Optional charging and preview hooks

Existing lambdas still work. Implement `SpellDefinition.Effect` to override any
of the following default methods. Register the spell on both sides during common
setup. Keep the effect free of client-only class references so a dedicated
server can load it.

| Method | When it runs |
| --- | --- |
| `onStart(SpellDefinition.Charge charge)` | Once on the server when charging starts. Waiting for cooldown does not count. |
| `onCastingTick(SpellDefinition.Charge charge)` | Each active server tick, including time held after `charge.ready()` becomes true. |
| `onPreview(SpellPreview frame)` | Each rendered frame for the caster during server-confirmed charging and ready phases. |
| `onCancel(SpellDefinition.Charge charge, CastingService.ReleaseResult reason)` | Once on the server if an accepted charge ends without success. |

The registered effect is shared across players. Keep player-specific state
separate and release it on success and cancellation. A start or tick exception
interrupts the charge. The other cancellation reasons are `TOO_EARLY`,
`INSUFFICIENT_SOUL` and `EFFECT_FAILED`. A successful cast skips `onCancel`.

For a placement preview, add this method to an effect implementation. Import
`SpellPreview` from the AMW spell package and `AABB`, `BlockHitResult` and
`HitResult` from `net.minecraft.world.phys`.

```java
@Override
public void onPreview(SpellPreview frame) {
    var hit = frame.player().pick(6, frame.partialTick(), false);
    if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK) {
        var pos = block.getBlockPos().relative(block.getDirection());
        frame.drawing().box(new AABB(pos), 0xff50ff70);
    }
}
```

Draw in world coordinates using ARGB colors. Use `frame.drawing().line(from, to, color)`
for trajectory segments. The frame and its drawing operations expire at the end of
the callback. Read `frame.state().progress()` for confirmed progress. The preview
never supplies a target to the server. Recompute the target in `cast` and check
reach, permissions and placement conditions before changing blocks.

## Example: balance an existing spell

```java
import com.github.samenekochan.amagicway.registry.ModSpells;
import com.github.samenekochan.amagicway.spell.SpellDefinition;
import com.github.samenekochan.amagicway.spell.SpellRegistry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@EventBusSubscriber(modid = "balance")
public final class BalanceSpells {
    @SubscribeEvent
    public static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            var original = ModSpells.FIREBALL;
            var slower = new SpellDefinition(
                original.id(), original.attributes(), original.type(), original.grade(),
                50, original.soulCost(), original.compatibleMultiplier(),
                original.incompatibleMultiplier(), original.effect());

            SpellRegistry.INSTANCE.replace(
                ResourceLocation.fromNamespaceAndPath("balance", "slower_fireball"),
                original.id(), slower);
        });
    }
}
```

This changes the base charge duration to 50 ticks; weapon and player modifiers
still apply. Existing books containing `amw:fireball` need no migration. To add a
new spell instead, construct a definition with your own ID and call `register`.
Effects execute on the server; do not reference client-only rendering classes
from common registration code.

## Queries and presentation

Queries are available after load complete:

- `entries()` returns an immutable map containing every registered ID, its
  effective definition, hidden/disabled flags and optional replacement request.
- `castable(id)` returns the effective definition only when it is enabled. The
  authoritative server casting path uses this query before starting a session.
- `discoverable()` returns an immutable list excluding hidden and disabled
  entries. Acquisition and learning interfaces should use this query.

There is currently no learning-table interface wired to this list. Hiding is an
API policy ready for that interface, not an implemented learning screen. A hidden
spell already selected in a book still shows its HUD icon and can be cast. HUD
resources alone do not register or enable spells. Custom spell names/icons remain
client resource data in `assets/<namespace>/magic_hud/*.json`.

## Errors and conflicts

- Duplicate base IDs throw instead of silently replacing another mod's spell.
- A replacement definition must retain the target ID. Duplicate replacement
  request IDs for the same target throw instead of overwriting earlier requests.
- Two or more distinct replacement requests for one target throw
  `SpellRegistry.ReplacementConflictException` during load completion and
  **abort game/server loading**. The error names every conflicting target and
  all request IDs. Equal replacement definitions still conflict, even when the
  target is missing or disabled. No original fallback or partial registry is
  published. The result does not depend on request order. Remove the competing
  request in the responsible extension's setup/configuration before restarting.
- Requests targeting an unregistered spell produce a **WARN** log naming the
  target and request IDs. They are ignored and cannot manufacture a new spell.
- After successful finalization, `freeze()` returns the immutable warning report;
  repeated calls return the same report. AMW logs it once during load completion.
  After a conflict, finalization, queries and registration continue to throw the
  fatal exception. Its `conflicts()` method exposes the immutable conflict report.

Because the registry is immutable during gameplay, a charged spell cannot change
its cost or effect halfway through a session. Configuration that changes policies
must be applied during setup and requires restarting the game/server. Server
casting remains authoritative even if a client has different presentation data.

## Spell scrolls

Attach the `amw:spell_scroll` component to any item. Its value is one complete
spell ID. For example, these stacks identify the same spell.

```mcfunction
/give @s amw:fireball_scroll
/give @s minecraft:paper[amw:spell_scroll="amw:fireball"]
```

Use `SpellScrolls.id(stack)` to read the stored ID and `SpellScrolls.resolve(stack)`
to obtain the effective definition, including replacements. Hidden spells still
resolve on existing items. Disabled or missing spells keep their IDs but do
not resolve. The component itself grants no right-click casting action.

`SpellScrolls.create(id)` returns the original AMW scroll when available.
Other IDs use `amw:spell_scroll` with the same component. Provide a translation
like `spell.example.fireball` for the generic scroll name. Only discoverable
spells appear as scrolls in the Ingredients tab. For custom artwork, put the
component on your own item with its own model.

## Tables and item components

The Magic Learning Station lists discoverable spells in grade and ID order.
The server checks the station, distance, nearby bookshelves and ingredients
again when a player crafts a scroll. Grades 0 through 4 require 0, 7, 13, 19
and 25 ordinary bookshelves respectively within two blocks on each axis.
Creative players bypass the material and bookshelf requirements.

The Spell Binding Table accepts any stack with `amw:spell_book`. A fresh book
has one available slot. Each `amw:spell_paper` opens one more, up to the book's
capacity. A scroll fills the first empty slot within the book's grade range.
Right-click a spell to extract it. Later spells shift forward and unused
capacity appears as trailing `amw:none` entries. Drag an icon to insert it
before or after another spell. The mouse wheel turns pages during a drag.
Set `amw:locked_slots=[0,2]` to prevent extraction of the first and third
spells. Locks and the selection follow individual spells through reordering,
even when two spells have the same ID. Removing the selected spell selects
its successor, or the last remaining spell when there is no successor.

The learning station reads an optional translation key for each description.
For example, `example:arc` uses `spell.example.arc.description`.

The Magic Reinforcement Table reads upgrade paths from the destination book's
**default item components**. For example, the Basic Spell Book has
`amw:reinforcement={cost:3,from:["minecraft:writable_book"]}`. A valid upgrade
preserves the name, lore, spells, selection, locks and allocated bonuses.

Set `amw:attribute_points` on a non-stackable item to allow attribute upgrades.
Each point costs three lapis lazuli and adds five soul capacity (up to 50) or
one elemental point (up to five per element). The `amw:allocations` component
stores the resulting bonuses separately from the item's base modifiers.
Armor bonuses apply in the corresponding armor slot. Other items apply their
bonuses while held in either hand.
