<p align="center"><img src="src/main/resources/bubie_logo.png" width="128" alt="Bubie"></p>

# Bubie

Bubie is a little helper robot (cream CRT screen, black hoodie). It follows you, carries items and, once given a job,
works on its own and stores everything in a chest. It does not depend on any other mod.

| Branch | Minecraft | Loader |
|---|---|---|
| `main` | 1.21.1 | NeoForge |
| `mc-26.3` | 26.3 | NeoForge |
| `forge-1.20.1` | 1.20.1 | Forge |

| | |
|---|---|
| ![Three Bubies](docs/screenshots/portrait.png) | ![Quarry with a staircase](docs/screenshots/quarry.png) |
| ![Editor](docs/screenshots/editor.png) | ![Menu: job](docs/screenshots/menu_job.png) |

## Getting started
1. Craft a **Bubie** and click the ground to switch it on. It is now yours.
2. With the **Bubie Clipboard**, Shift + click a chest (or a Station), then click the Bubie.
3. In the Bubie's menu (right-click), pick the job, give it a tool and redstone, and click **Work**.

With no area marked, it works within a radius around the chest (adjustable in the menu). For an exact area, click two corners
with the Clipboard before handing it over. Shift + click with an empty hand puts the Bubie in your inventory with everything it carries.

## Jobs
| Job | What it does |
|---|---|
| **Lumberjack** | Fells whole trees and replants the sapling. Leaves houses alone |
| **Digger** | Sand, gravel, dirt and clay, layer by layer |
| **Quarry** | Digs out the area, leaving a staircase along the walls. Seals off water and lava first |
| **Farmer** | Harvests and replants crops, sugar cane, cactus, pumpkins, melons and more |
| **Rancher** | Shears sheep, milks cows, feeds pairs so they breed |
| **Miner** | Exposed ore veins, or branching tunnels (tag `c:ores`) |
| **Collector** | Gathers dropped items in the area |
| **Guard** | Fights monsters with the weapon you give it (leaves creepers alone) |
| **Courier** | Collects items from chests and furnaces, or sorts chests using Item Frames |
| **Builder** | Builds a Base Blueprint block by block (needs the Base Blueprint mod) |
| **Dummy** | Training dummy: takes any hit and logs the damage |

A new Bubie has no job: it just follows you or stays put until you pick one in the Job tab. Several Bubies in the same area share the work. Each job has its own hat, which the editor can hide.

## Items
| Item | Recipe |
|---|---|
| **Bubie** | copper, glass pane, copper / copper, empty Hard Drive, copper / redstone, black wool, redstone |
| **Hard Drive** (18 slots) | iron, redstone, iron / redstone, gold, redstone / iron, redstone, iron |
| **Solid-State Drive** (36 slots) | quartz, gold, quartz / redstone, diamond, redstone / quartz, gold, quartz |
| **Bubie Clipboard** | _, redstone, _ / paper, stick, paper / paper, paper, paper |
| **Bubie Station** | copper, glass pane, copper / redstone, chest, redstone / iron, iron, iron |
| **Wireless Station** | _, redstone torch, _ / copper, glass pane, copper / copper, compass, copper |
| **Chips** | gold nuggets and redstone around: sugar (speed), compass (range), hopper (magnet), blast furnace (smelting), block of copper (efficiency), diamond (program) |

- **Drives:** the Bubie's cargo lives on the Hard Drive or Solid-State Drive. Take the drive out and the cargo goes with it.
- **Chips** (4 slots): Speed, Range, Magnet, Smelting, Efficiency and Program. Identical chips stack.
- **Station:** the Bubie's home. Charges with FE or redstone, stores 27 stacks and shows where its Bubies are.
- **Wireless Station:** linked to a Station (Shift + click), it shows the Bubies and refuels the Station (Fuel button) from anywhere.

## Rules
- **Energy:** one redstone dust gives 5 minutes of work, a block gives 45. Coal does not work.
- **It doesn't die:** players can't hurt it, and when its health hits zero it switches off and turns into an item without losing anything.
- It breaks blocks on its owner's behalf, so protections such as FTB Chunks apply to it.
- It uses the tool in its own slot, enchantments included, and stops before the tool breaks. If storage holds a better tool for the block, it swaps on its own.
- **Show in world:** from the menu, the camera flies in 3D around the Bubie so you can pick the chest and draw the area and the Miner's tunnel.
- **Bubie camera:** see through its eyes, live, in the menu or on the Wireless Station. **Esc** goes back.
- **3D icon:** the Bubie item shows the Bubie itself, with its colours, outfit, hat and tool.
- **Demo:** `/bubie demo` followed by `/bubie demo confirm` (needs cheats) builds a test village with one Bubie on each job. Use it in a throwaway world.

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

Code rules, branches and release cycle: [CONTRIBUTING.md](CONTRIBUTING.md). Look and palette:
[docs/DESIGN.md](docs/DESIGN.md). Bugs and suggestions: [issues](https://github.com/senna1147/bubie-mod/issues).

## License
[MIT](LICENSE).
