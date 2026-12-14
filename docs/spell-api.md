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

The last constructor argument is a server callback. It receives the caster and
the hand holding the casting item. The example returns the result of
`player.addEffect`, so the spell succeeds only when the effect changes.

- Early release and insufficient soul skip the callback.
- AMW charges soul before calling the effect. Return `true` to confirm the cast
  and apply normal durability, cooldown and release feedback.
- Returning `false` or throwing a `RuntimeException` refunds the spell cost and
  skips success feedback, durability and cooldown. AMW logs exceptions.
  Validate prerequisites before modifying the world. A refund cannot undo
  changes your callback has already made.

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
