# PureForgeRust

<img src="src/loader/resources/icon.png" width="128" align="right" alt="PureForgeRust logo">

**The same game in less memory.**

PureForgeRust is a Java and Rust mod for Forge that lowers how much memory Minecraft needs. It works on clients and on servers. Everything is on from the first start, and every optimization has its own switch.

## Memory & Performance

PureForgeRust keeps rarely used data out of the Java heap, skips data the game does not need yet, and lets go of what it no longer needs.

This is the same game without and with PureForgeRust. No other mod was installed, and Java could use up to 3 GB:

| Minecraft | Scene | Whole game | Java heap |
| --- | --- | --- | --- |
| 1.18.2 | Title screen | 2,155 → 626 MB (−71%) | 371 → 174 MB (−53%) |
| 1.19.2 | Title screen | 1,220 → 683 MB (−44%) | 272 → 194 MB (−29%) |
| 1.20.1 | World, render distance 12 | 2,488 → 1,426 MB (−43%) | 620 → 409 MB (−34%) |
| 26.1.2 | World, render distance 12 | 3,539 → 3,069 MB (−13%) | 628 → 529 MB (−16%) |

*Whole game* is what the system counts after five quiet minutes, or twelve on Minecraft 26.1.2. *Java heap* is what remains there after a full garbage collection. The numbers are means of 3 to 12 games each, on Linux, with version 1.1. Minecraft versions that are not in the table were not measured.

Since Minecraft 26.1 the launcher uses a garbage collector (ZGC) that holds on to its memory for longer, so the whole game shrinks less there.

Creating a world took as long as before. Opening one did too on Minecraft 1.20.1, and took 0.3 seconds longer on 26.1.2 (3.1 instead of 2.8). What you gain depends on your mods, hardware, JVM flags and world.

## Tested in Modpacks

Each pack was played without and with PureForgeRust on the same computer (Windows 11, 4 cores, 20 GB of RAM). A script did the same in every game: it created a new world with the same seed, waited, moved 1,920 blocks away in six jumps, and waited again.

| Modpack | Limit for Java | Needed by Java | Objects in memory | Whole game |
| --- | --- | --- | --- | --- |
| NightfallCraft (1.20.1, 200 mods) | 6 GB | 2,708 → 1,531 MB (−43%) | 65.6 → 30.9 million (−53%) | 10,419 → 8,078 MB (−22%) |
| NightfallCraft (1.20.1, 200 mods) | 4 GB | 2,447 → 1,684 MB (−31%) | 56.7 → 35.9 million (−37%) | 8,269 → 7,770 MB (−6%) |
| Better MC BMC4 (1.20.1, 386 mods) | 6 GB | 4,096 → 3,027 MB (−26%) | 88.3 → 59.9 million (−32%) | 11,747 → 11,518 MB (−2%) |
| DeceasedCraft (1.20.1, 409 mods) | 6 GB | 2,803 → 2,138 MB (−24%) | 56.4 → 46.6 million (−17%) | 12,914 → 11,510 MB (−11%) |

*Needed by Java* is what a full garbage collection left at the end. *Whole game* is the memory that Windows had set aside for the game just before. The games with 6 GB were played with version 1.1 or a late test build of it, and the ones with 4 GB with 1.0. Each line compares two single games, so a small difference proves nothing.

What stood out:

* **NightfallCraft needs 1.1 GB less.** With 6 GB, Java needed 2.7 GB in three games without the mod, 1.6 to 1.7 GB in three games with version 1.0, and 1.5 GB with 1.1. The whole game took 8.1 GB instead of 9.5 to 10.4 GB.
* **Better MC needs about 1 GB less.** Java needed 3.9 and 4.1 GB without the mod, 3.8 GB with version 1.0, and 3.0 GB with 1.1. The whole game is as large as before, because Java fills its 6 GB before it cleans up.
* **DeceasedCraft needs 0.7 GB less.** Java needed 2.8 GB in two games without the mod and 2.1 GB with 1.1. About 0.5 GB of that is data that Forge kept twice or empty, and most of the rest is the source that Oculus keeps of its shaders. A small part is not from the mod: 1,783 chunks were loaded at the end, and 2,728 without it.
* **Where the difference comes from.** In NightfallCraft the blocks of its structure templates were 466 MB of objects, and now they are compact arrays. Another 224 MB was data that Forge kept twice or empty, mostly JARs. C2ME for Forge never let go of the noise of 3,422 chunks, and now 280 remain. In Better MC it is mostly what other mods keep and never use again: Puzzles Lib and Continuity list the model of every block state, CIT Resewn gives every item four empty references, and Oculus keeps the source of its shaders.
* **With 4 GB the heap no longer ran full.** Without the mod it was completely full once, and the game stood still for 1.6 seconds to clean it up. With the mod that did not happen, and the longest pause was 0.2 seconds. In about the same time in the world, the garbage collector went through the whole heap 21 times instead of 40.
* **Loading takes as long as before.** NightfallCraft reached the title screen after 164, 148 and 152 seconds with version 1.0, and after 165, 153 and 151 seconds without it. Two more pairs are left out, because other programs kept the computer busy: 349 and 222 seconds, and 260 and 190 seconds.
* **FPS and ticks** are not compared, because the computer was also used for other things during some of the games.

## What It Optimizes

### Lower RAM Usage

* Frees what Forge keeps in memory twice or empty: the contents and indexes of JARs, and the event lists of every mod. Also what its model loader keeps after loading (up to Minecraft 1.20.1).
* Packs structure templates, which mods bring by the thousand, instead of keeping two objects per block. Templates that nothing used for five minutes are forgotten.
* Builds the converter for old worlds, one of the largest things in memory, only when old data shows up.
* Keeps translations compressed in Rust memory. Only the texts in use are in the Java heap.
* Forgets the noise of a chunk once its terrain is finished, like Minecraft 26.3 does. It also lets go of the noise that C2ME for Forge keeps forever.
* Forgets the parsed source of a shader pack a minute after Oculus built it. A large pack leaves more than a million objects.
* Reserves memory for building chunks when it is needed, not 27 MB per thread in advance (up to Minecraft 1.20.1).
* Stores the light of a section as a single number when every block in it has the same level.
* Drops the debug lock that vanilla keeps in every block and biome container, and decoded sounds when you leave a world.
* Keeps NBT, the data of items, chests and structures, without the empty space around it, in less than half the memory.
* Keeps once what the game repeats: the parts that are the same in every empty chunk section, and the name of a mod in each of its identifiers.
* Finds the model of a block state by its name instead of keeping a list of all names (up to Minecraft 1.21.4).
* Lets go of lists that Puzzles Lib, Resourceful Lib, CIT Resewn, Continuity and KubeJS fill and then never use again.
* Keeps once what WorldEdit before 7.4 knows about block states, instead of one table for each state. In a Fabric pack with 300,000 block states that is 570 MB.
* Lets the G1 garbage collector, the default before Minecraft 26.1, return unused heap to your system once the game has loaded. On Linux, the memory that the game freed outside the heap goes back too, 44 to 165 MB in the tests. ZGC, the default since, gets a soft limit of twice what the game needs, so it no longer fills up to yours. Your own JVM flags always win.

### Faster Loading & World Generation

* Decompresses saved chunks with Rust in less than half the time Java needs, and compresses them in 30% less time. The files stay in the vanilla format, so you can remove the mod at any time.
* Starts the game without preparing the converter for old worlds first. On Minecraft 1.18.2 the game finished loading 9 seconds sooner in the test. An old world still gets converted, and the converter is prepared then.
* Leaves world generation alone: same seeds, same terrain.

### Smoother FPS & Server Ticks

* Takes no debug lock on every block change.
* Leaves the garbage collector less to scan. In the 1.20.1 world of the first table it was 7.6 instead of 10.4 million objects.
* Does not touch rendering. For more FPS, add a rendering mod such as Embeddium.

## Compatibility

PureForgeRust runs next to other performance mods such as Embeddium, Oculus, FerriteCore, ModernFix and ImmediatelyFast.

* **Automatic stand-down:** when C2ME, ModernFix or Starlight is installed, PureForgeRust switches off the optimizations that mod already covers. `/pureforgerust status` tells you which.
* **Configurable:** turn single optimizations on or off in `config/pureforgerust.properties`.

## Native Runtime & Platforms

You do not need to install Rust. Everything is inside the JAR:

* **Native Rust library:** Windows x64, Linux x64 and macOS (Apple Silicon and Intel).
* **Automatic Java fallback:** on any other system, or with `native=false` in the config, Minecraft's own Java code does the two jobs that need Rust. The other optimizations keep working.

**Security & Privacy:** PureForgeRust compares the library on disk with the one in the JAR before every load. It collects no data and never uses the network.

## Installation

1. Install [Forge](https://files.minecraftforge.net/) for your Minecraft version.
2. Download the PureForgeRust build for the same version: 1.18.2, 1.19.2, 1.20.1, 1.21.1, 1.21.4, 26.1.2, 26.3 or 26.4.1.
3. Put the JAR in your `mods` folder and start the game.

PureForgeRust works on clients and dedicated servers, and only one side needs it. It is made for Forge, not for NeoForge.

**Minecraft 26.4.1** needs version 1.1.1 or newer. Version 1.1 cannot load a world there.

Back up your worlds before you install or update any mod, and report problems on [GitHub](https://github.com/SlimefunNewHorizons/PureForgeRust/issues).

## FAQ

**Will PureForgeRust increase my FPS?**
Its focus is memory and loading. If your game stutters because it runs out of memory, it can help. For a higher frame rate, use a rendering mod as well.

**Does it replace FerriteCore, ModernFix, Sodium or Lithium?**
No. It does other things, and you can use them together.

**How much RAM will I save?**
It depends on your mods and your world. The tables above show how far apart the results are. To see yours, play the same world with and without PureForgeRust and compare the memory in your task manager.

**Can I use it on a dedicated server?**
Yes. What only a client needs, such as the optimizations for translations and sounds, stays off there.

## Commands

* `/pureforgerust status`: shows every optimization, and the reason when one is off.
* `/pureforgerust memory`: shows how much memory Java and the Rust library use.
* `/pureforgerust diagnostics`: shows both, plus the versions of your game, loader, Java and system. Add it to bug reports.

On a dedicated server, only operators can use them.

## License

PureForgeRust is free software under the [GNU General Public License v3.0](https://github.com/SlimefunNewHorizons/PureForgeRust/blob/main/LICENSE). You can use it, share it, change it and add it to modpacks. Versions you change and share must keep this license.

PureForgeRust is an independent project inspired by ForgeRust for NeoForge. It contains none of its code and is not affiliated with it.

## Links

* **Bug reports and issues:** [GitHub Issues](https://github.com/SlimefunNewHorizons/PureForgeRust/issues)
* **Support development:** [Ko-fi](https://ko-fi.com/chagui68)
