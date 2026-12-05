# Bubie: mod plan

Bubie is a little helper robot for Minecraft. It follows the player, stores items and, when given a job, gathers resources on its own in an area: wood, sand, dirt, stone, food and ores. Then it leaves everything in a chest.

It looks like the bubie.gg mascot, with no extra parts.

## 1. What already exists and we will reuse

| What | Where | What it is for here |
|---|---|---|
| Bubie Pack: Minecraft **1.21.1 / NeoForge 21.1.265** | `~/www/minecraft-modpack` | Target version. The mod joins the pack as the third in-house mod. |
| Base Blueprint | `~/www/base-blueprint` | Project template: `build.gradle`, `gradle.properties`, GameTests and the block search in the inventory, backpack and nearby chests. That search is used to store items. |
| Voltaic Dynamics | `~/www/voltaic-dynamics` | Example of FE, Jade and JEI/EMI. Used for the charging station. |
| Default look | `bubie/frontend/features/my-bubie/appearance.ts` (`DEFAULT_APPEARANCE`) | `shell_crt` ivory, `eyes_dots` amber, `mouth_neutral` amber, `top_hoodie` black |
| Colour ramps | `bubie/frontend/features/my-bubie/manifest.ts` (`RAMP_KEYS`) | Exact texture colours (below) |
| Reference sprites | `bubie/frontend/public/my-bubie/v1/`, `bubie/frontend/docs/development/furniture-quality/bubie-scale.png` | Body proportions |

Pack mods that matter: GeckoLib 4.9.3, Jade, JEI/EMI, Curios, Sophisticated Backpacks/Storage, FTB Chunks, FTB Ultimine and All the Ores.

## 2. Look

It keeps the sprite's shape, rebuilt in blocks in Minecraft's style:

- **Head:** a cream CRT monitor, wider than tall and with depth, bigger than the body as in the sprite. The front has a dark recessed screen and a "chin" with an amber LED.
- **Face on the screen:** amber dot eyes and a straight mouth. It sits on an emissive layer, so it glows in the dark. Expressions only swap this texture.
- **Body:** black hoodie with the hood down at the back, drawstrings and a kangaroo pocket.
- **Arms, hands, legs and feet:** cream, short.
- **Size:** about 0.9 blocks tall and 0.6 wide. Fits through doors and 1×2 tunnels.

### Palette (copied from the site)

| Part | Colours |
|---|---|
| Cream shell (`shell` ivory) | `#FFF9EE` light, `#F3E7D5` base, `#DDCBB2` shadow, `#BFA586` deep shadow |
| Limbs (two-tone ivory) | `#F7EEE1`, `#E2D2BC` |
| Amber glow (`glow` amber) | `#FFE6B0`, `#F4BF69`, `#C98F3A` |
| Black hoodie (`cloth` black) | `#4C4547`, `#38333A`, `#29252B`, `#736B6C` (drawstrings), `#1B181E` (outline) |
| Screen | dark graphite grey, as in the logo (about `#2A2629`) |

### Expressions

| State | Face |
|---|---|
| Idle | dot eyes, straight mouth (default) |
| Happy (petted, job done) | `^^` eyes, smile, as in `bubie-scale.png` |
| Working | focused eyes |
| Inventory full, no tool, no chest | `404`, with a warning bubble |
| Low battery or sleeping | closed eyes, blinking "z" |
| Hurt | `><` eyes |

**Model:** made in Blockbench. Export as a NeoForge Java model, with vanilla keyframe animations (`AnimationDefinition`), without GeckoLib. The animations are walk, tool swing, sit, wave and shut down. If they turn out too limited, switch to GeckoLib (already in the pack). Source in `art-src/`, as in the other mods.

## 3. How the player uses it

1. **Get one:** craft a "Bubie (off)" (glass and copper shell, redstone board, black wool) and click the ground with it. The Bubie switches on and becomes yours (owner = the player's UUID).
2. **Modes (right-click opens the menu):**
   - **Follow:** walks behind its owner and picks up loose items nearby.
   - **Stay:** stands still and does nothing.
   - **Work:** does the chosen job in the marked area.
3. **Area:** marked with the **Bubie Clipboard** (two clicks, one on each corner, with Base Blueprint's outline preview) or as a radius around the charging station.
4. **Delivery chest:** with the clipboard, Shift + click a chest or a drawer. Works with any block that has an `IItemHandler`, including Sophisticated Storage, drawers and the AE2 Interface.
5. **Tool:** one tool slot. The Bubie uses the tool it is given and wears it down. The pickaxe tier limits what it mines. Fortune and Silk Touch apply, Mending repairs. It stops using the tool before it breaks, so it is never lost.

### Menu

Tabs **Job** (mode and job, with filters), **Inventory** (18 slots, tool, upgrades), **Area** (size, linked chest, "show in world") and **Status** (energy, health, what it is doing now).

## 4. Jobs

| Job | What it does | Details |
|---|---|---|
| **Lumberjack** | Cuts the whole tree (trunk and hanging leaves) and replants the sapling | Uses the `minecraft:logs` and `#c:saplings` tags, so it works with other mods' trees. Leaves trunks alone when player-placed blocks are around them (so it does not break houses). |
| **Digger** | Sand, gravel, dirt and clay | Digs layers from the top down. Block filter in the Job tab. |
| **Quarry** | Stone, deepslate, granite and other stone in an area | Goes down in layers and leaves stairs. Covers lava and water with whatever it has before digging. Never digs the block under itself. |
| **Farmer (food)** | Harvests ripe crops and replants | `#c:crops` tags and `CropBlock`. Includes sugar cane, pumpkins, melons and berries. Later: milking and caring for animals. |
| **Miner** | Ores | Two ways: **vein** (mines exposed ores in an area, the whole vein) and **tunnel** (branch-mining tunnels at a chosen height). `#c:ores` tag, so it picks up All the Ores' ores. |
| **Collector** | Gathers loose items in the area and stores them | Useful near automatic farms. |

Rules for every job:

- Blocks are broken by a **FakePlayer on the owner's behalf**. That applies FTB Chunks claims, `BlockEvent.BreakEvent` and the loot table with the right tool.
- Breaking takes time, as for the player, with the crack animation. On average it is slower than the player, so it does not unbalance the game.
- When the inventory is full, it goes to the chest, stores everything and comes back. With no chest, it stops and shows `404`.

## 5. Energy, health and upgrades

- **Energy:** internal battery. Recharges with coal, charcoal or redstone blocks in the fuel slot, or at the **Bubie Station**, which takes FE (Voltaic, Mekanism, Powah). It works about 10 minutes on one coal, adjustable in the config.
- **Bubie Station:** a block that is its home. It goes back there at night or on low battery. The station can keep its chunk loaded (config option, off by default on servers).
- **Health:** 20. It does not fight: it runs from monsters and goes back to work afterwards. At 0 it **shuts down** and turns into the "Bubie (off)" item with its inventory and settings saved. It never disappears for good.
- **Upgrade chips** (4 slots): speed, bigger inventory, area range, item magnet, auto-smelting (ore comes out as ingots, for extra energy) and one more job at the same time.

## 6. Technical architecture

```
com.bubie
├── Bubie.java                  // @Mod, registries
├── entity/BubieEntity.java     // PathfinderMob + OwnableEntity, inventory, energy, NBT
├── entity/ai/                  // Goals: Follow, Stay, Flee, ReturnHome, Deposit, Pickup
├── job/                        // Job (interface) + LumberJob, DigJob, QuarryJob, FarmJob, MineJob, CollectJob
│   └── JobRunner.java          // state machine: find target → walk → break → collect → store
├── work/BlockBreaker.java      // break progress, FakePlayer, loot, durability
├── work/AreaScanner.java       // target search with a per-tick block limit and a cache
├── storage/Deposit.java        // IItemHandler, reusing Base Blueprint's logic
├── item/                       // Bubie (off), Clipboard, Chips
├── block/BubieStation*         // block, BlockEntity, FE
├── menu/ + client/screen/      // tabbed menu
├── client/model/, renderer/    // model, emissive face layer, expressions
├── network/                    // clipboard and menu payloads
└── gametest/                   // tests for each job
```

Points to watch:

- **Performance:** the target search is split across ticks (a block limit per tick) and the target is kept until it is broken. A per-player Bubie limit in the config (default 3).
- **Unloaded chunks:** it only works while the chunk is loaded, unless the station keeps it loaded.
- **Paths:** vanilla ground navigation is enough for following and for the surface. In the quarry and the miner, it digs its own way (stairs and 1×2 tunnel) instead of relying on pathfinding.
- **Multiplayer:** only the owner (and the FTB Teams team, optional) opens the menu and gives orders.
- **Languages:** `pt_br` and `en_us` from the start, like the pack.

## 7. Phases

| Phase | Delivers | Done when |
|---|---|---|
| **0. Project** | Copy Base Blueprint's structure. `mod_id=bubie`, `com.bubie`, MIT license, `git init` | `gradlew runClient` opens the game with the mod loaded |
| **1. The Bubie exists** | Entity, model, texture, emissive face, walking, Follow/Stay, inventory, menu, "off" item | It shows up in game looking like the mascot, follows its owner and stores items |
| **2. Lumberjack + chest (MVP)** | Clipboard, area, `JobRunner`, `BlockBreaker`, storing in the chest, replanting | It clears a 16×16 forest, replants and stores everything in the chest. GameTest passing |
| **3. Digger and Quarry** | Layered digging, lava and water safety, stairs | It digs out 16×16×10 without dying or leaving dangerous holes |
| **4. Farmer** | Harvest and replant | The wheat, carrot and potato farm stays replanted |
| **5. Miner** | Vein and tunnel, limited by pickaxe tier | It mines All the Ores' ores and stops when the tool is about to break |
| **6. Station, energy, upgrades** | Block, FE, fuel, chips, going home | It works on its own by day and recharges at night |
| **7. Polish** | Expressions, sounds (beeps), particles, warning bubbles, Jade, recipes in JEI/EMI | A session with friends in the pack with nothing odd |
| **8. In the pack** | Quests in `gen_quests.py`, entry in `manifest.json`, CurseForge page | Published on CurseForge and in the Bubie Pack |

The MVP to try with friends is phases 0 to 2.

## 8. Decisions (made on 2026-11-20, the recommended ones)

1. **How to get one:** crafted early game (copper, glass, redstone, black wool). The reward quest waits until the mod joins the pack.
2. **Energy:** on, with `requireEnergy` in the config to turn it off. A new Bubie comes with one coal's worth of energy.
3. **Amount:** up to 3 per player (`maxPerPlayer`).
4. **Model:** vanilla, no GeckoLib. The mod depends on no other; Jade is optional.
5. **Name:** "Bubie".

## 9. Status (2026-11-20)

Phases 0 to 7 done, version 0.1.0:

- Entity, model, textures (generated by `tools/gen_textures.py` with the site's palette), emissive face with 6 expressions and blinking, problem bubble over the head.
- Follow, Stay, Work; menu with Job, Area and Status tabs; Clipboard with in-world preview; picking the Bubie up with Shift + click; shutting down instead of dying.
- The 6 jobs, storing in the chest with the lid opening, safety rules (water and lava, blocks under chests, houses, tool about to break).
- Station (FE or fuel, 27 slots, home, rest at night, optional chunk loading), 6 chips, energy, server config.
- Jade, 9 GameTests passing, automatic screenshots.

Changes from the plan:

- The "one more job at the same time" chip became the **Efficiency Chip** (−40% energy): two jobs in the same area muddled the work order.
- Only the left panel has tabs; the inventory is always visible on the right.
- Only coal goes into the fuel slot on its own. The first tests showed the Lumberjack burning its own wood.
- Sounds: note block notes (beeps), no sound files of its own.

Left (phase 8, up to you): publish on CurseForge and add to the Bubie Pack (`manifest.json` needs the CurseForge project id) with a quest that gives the first Bubie.
