<p align="center"><img src="src/main/resources/bubie_logo.png" width="128" alt="Bubie"></p>

# Bubie

Bubie is a little helper robot (cream CRT screen, black hoodie). It follows you, carries items and, given a job,
works on its own and stores everything in a chest. It needs no other mod.

| Branch | Minecraft | Loader |
|---|---|---|
| `main` | 1.21.1 | NeoForge |
| `mc-26.3` | 26.3 | NeoForge |
| `forge-1.20.1` | 1.20.1 | Forge |

| | |
|---|---|
| ![Three Bubies](docs/screenshots/portrait.png) | ![Quarry with stairs](docs/screenshots/quarry.png) |
| ![Editor](docs/screenshots/editor.png) | ![Job menu](docs/screenshots/menu_job.png) |

## Getting started
1. Craft a **Bubie** and click the ground to switch it on. It is yours from then on.
2. With the **Bubie Clipboard**, Shift + click a chest (or a Station), then click the Bubie.
3. In the Bubie's menu (right-click), pick a job, give it a tool and some redstone, and click **Work**.

With no marked area, it works in a radius around its chest (adjustable in the menu). For an exact area, click two
corners with the Clipboard before handing it over. Shift + click with an empty hand picks the Bubie up with everything it has.

## Jobs
| Job | What it does |
|---|---|
| **Lumberjack** | Fells whole trees and replants the sapling. Leaves houses alone |
| **Digger** | Sand, gravel, dirt and clay, layer by layer |
| **Quarry** | Digs out the area, leaving stairs on the walls. Plugs water and lava first |
| **Farmer** | Harvests and replants crops, sugar cane, cactus, pumpkins, melons and more |
| **Rancher** | Shears sheep, milks cows, feeds pairs so they breed |
| **Miner** | Exposed ore veins or branch tunnels (`c:ores` tag) |
| **Collector** | Picks up the items on the ground in its area |
| **Guard** | Fights monsters with the weapon you give it (leaves creepers alone) |
| **Courier** | Gathers items from chests and furnaces, or sorts chests by Item Frames |
| **Builder** | Builds a Base Blueprint plan block by block (needs the Base Blueprint mod) |
| **Dummy** | A training dummy: takes any hit and logs the damage |

Several Bubies in the same area split the work. Each job has its own hat, which the look editor can hide.

## Items
| Item | Recipe |
|---|---|
| **Bubie** | copper, glass pane, copper / copper, empty Hard Drive, copper / redstone, black wool, redstone |
| **Hard Drive** (18 slots) | iron, redstone, iron / redstone, gold, redstone / iron, redstone, iron |
| **Solid-State Drive** (36 slots) | quartz, gold, quartz / redstone, diamond, redstone / quartz, gold, quartz |
| **Bubie Clipboard** | _, redstone, _ / paper, stick, paper / paper, paper, paper |
| **Bubie Station** | copper, glass pane, copper / redstone, chest, redstone / iron, iron, iron |
| **Wireless Station** | _, redstone torch, _ / copper, glass pane, copper / copper, compass, copper |
| **Chips** | gold nuggets and redstone around: sugar (speed), compass (range), hopper (magnet), blast furnace (smelting), copper block (efficiency), diamond (program) |

- **Drives:** the Bubie's cargo lives on its Hard Drive or SSD. Take the drive out and the cargo goes with it.
- **Chips** (4 slots): Speed, Range, Magnet, Smelting, Efficiency and Program. Identical chips stack.
- **Station:** the Bubie's home. Charges with FE or redstone, stores 27 stacks and shows where its Bubies are.
- **Wireless Station:** linked to a Station (Shift + click), shows its Bubies and its fuel from anywhere.

## Rules
- **Energy:** one redstone dust gives 5 minutes of work, a block 45. Coal does not work.
- **Never dies:** players cannot hurt it, and at zero health it shuts down into its item without losing anything.
- It breaks blocks on its owner's behalf, so claims such as FTB Chunks apply to it.
- It uses the tool in its slot, enchantments included, and stops before the tool breaks.

## Configuration
Server: `serverconfig/bubie-server.toml` (per-player limit, energy, speed, area size, Station chunk loading,
`advancedJobsNeedChip` and more). Client: `config/bubie-client.toml`.

## Development
| Command | What it does |
|---|---|
| `./gradlew build` | Builds `build/libs/bubie-<version>.jar` |
| `./gradlew runClient` | Launches the game with the mod |
| `./gradlew runGameTestServer` | Runs the GameTests |
| `tools/prepare-pack-test.sh` and `./gradlew runPackGameTest` | The same tests with the Bubie Pack mods |
| `python tools/gen_textures.py` | Generates the textures |

The original plan is in [docs/PLANO.md](docs/PLANO.md) and the release strategy in
[docs/RELEASE-STRATEGY.md](docs/RELEASE-STRATEGY.md).

## License
[MIT](LICENSE).
