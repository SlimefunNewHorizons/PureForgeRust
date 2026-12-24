# PureForgeRust

<img src="src/loader/resources/icon.png" width="128" align="right" alt="PureForgeRust logo">

**The same game in less memory.**

PureForgeRust is a Java and Rust mod for Forge that lowers how much memory Minecraft needs. It works on clients and on servers. Everything is on from the first start, and every optimization has its own switch.

## Memory & Performance

PureForgeRust keeps rarely used data out of the Java heap, skips data the game does not need yet, and lets go of what it no longer needs.

This is the same game without and with PureForgeRust. No other mod was installed, and Java could use up to 3 GB:

| Minecraft | Scene | Whole game | Java heap |
| --- | --- | --- | --- |
| 1.18.2 | Title screen | 2,292 → 904 MB (−61%) | 371 → 225 MB (−39%) |
| 1.19.2 | Title screen | 1,344 → 986 MB (−27%) | 272 → 255 MB (−6%) |
| 1.20.1 | World, render distance 12 | 2,524 → 1,665 MB (−34%) | 624 → 449 MB (−28%) |
| 26.1.2 | World, render distance 12 | 3,511 → 3,521 MB (+0%) | 617 → 550 MB (−11%) |

*Whole game* is what the system counts after five quiet minutes. *Java heap* is what remains there after a full garbage collection. The numbers are means of a few games on Linux, some of a single one, with development builds of version 1.0. Minecraft versions that are not in the table were not measured.

Since Minecraft 26.1 the launcher uses a garbage collector (ZGC) that holds on to its memory, so there only the heap has more room.

Creating or opening a world took about as long as before. What you gain depends on your mods, hardware, JVM flags and world.

## Tested in Modpacks

Each pack was played twice on the same computer (Windows 11, 4 cores, 20 GB of RAM), once without and once with PureForgeRust. A script did the same in every game: it created a new world with the same seed, waited, moved 1,920 blocks away in six jumps, and waited again.

| Modpack | Limit for Java | Needed by Java | Objects in memory | Whole game |
| --- | --- | --- | --- | --- |
| NightfallCraft (1.20.1, 200 mods) | 6 GB | 2,708 → 1,598 MB (−41%) | 65.6 → 34.1 million (−48%) | 10,419 → 8,932 MB (−14%) |
| Better MC BMC4 (1.20.1, 386 mods) | 6 GB | 4,096 → 3,779 MB (−8%) | 88.3 → 81.4 million (−8%) | 11,747 → 11,235 MB (−4%) |

*Needed by Java* is what a full garbage collection left at the end. *Whole game* is the memory that Windows had set aside for the game just before. These are single games with a development build of version 1.0, so a small difference proves nothing.

What stood out:

* **NightfallCraft needs 1.1 GB less.** The blocks of its structure templates were 466 MB of objects, and now they are compact arrays. Another 224 MB was data that Forge kept twice or empty, mostly JARs. C2ME for Forge never let go of the noise of 3,422 chunks, and now 232 remain.
* **Java has more room.** In NightfallCraft the heap grew to its limit of 6 GB without the mod, and to 5.1 GB with it. While in the world, the garbage collector spent 22% of the time marking memory in the background without the mod and 4% with it. In Better MC it was 55% and 27%.
* **Better MC gains less.** Other things fill its memory, such as 2.7 million block states, recipes and models, and PureForgeRust does not change those.
* **Loading takes longer.** NightfallCraft reached the title screen after 185 to 194 seconds with the mod and after 170 without it. The part that frees the copies of JARs seems to cause that: with `slim-loader=false` in `config/pureforgerust.properties` it took 169 seconds in one game.
* **FPS and ticks** varied too much from game to game to show a difference.

## What It Optimizes

### Lower RAM Usage

* Frees what Forge keeps in memory twice or empty: the contents and indexes of JARs, and the event lists of every mod.
* Packs structure templates, which mods bring by the thousand, instead of keeping two objects per block. Templates that nothing used for five minutes are forgotten.
* Builds the converter for old worlds, one of the largest things in memory, only when old data shows up.
* Keeps translations compressed in Rust memory. Only the texts in use are in the Java heap.
* Forgets the noise of a chunk once its terrain is finished, like Minecraft 26.3 does. It also lets go of the noise that C2ME for Forge keeps forever.
* Forgets the parsed source of a shader pack a minute after Oculus built it. A large pack leaves more than a million objects.
* Reserves memory for building chunks when it is needed, not 27 MB per thread in advance (up to Minecraft 1.20.1).
* Stores the light of a section as a single number when every block in it has the same level.
* Drops the debug lock that vanilla keeps in every block and biome container, and decoded sounds when you leave a world.
* Lets the G1 garbage collector, the default before Minecraft 26.1, return unused heap to your system once the game has loaded. On Linux, the memory that the game freed outside the heap goes back too, 44 to 165 MB in the tests. Your own JVM flags always win.

### Faster Loading & World Generation

* Decompresses saved chunks with Rust in less than half the time Java needs, and compresses them in 30% less time. The files stay in the vanilla format, so you can remove the mod at any time.
* Unpacks saved chunks on worker threads instead of a single one (Minecraft 1.19.2 and newer).
* Starts the game without preparing the converter for old worlds first. On Minecraft 1.18.2 the game finished loading 9 seconds sooner in the test. An old world still gets converted, and the converter is prepared then.
* Large modpacks start more slowly at the moment. [Tested in Modpacks](#tested-in-modpacks) says how much, and which option avoids it.
* Leaves world generation alone: same seeds, same terrain.

### Smoother FPS & Server Ticks

* Takes no debug lock on every block change.
* Leaves the garbage collector less to scan. In the 1.20.1 world of the first table it was 8.6 instead of 10.4 million objects.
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
2. Download the PureForgeRust build for the same version: 1.18.2, 1.19.2, 1.20.1, 1.21.1, 1.21.4, 26.1.2 or 26.3.
3. Put the JAR in your `mods` folder and start the game.

PureForgeRust works on clients and dedicated servers, and only one side needs it. It is made for Forge, not for NeoForge.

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
