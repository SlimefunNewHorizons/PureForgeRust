package com.chagui68.rustcore;

import java.nio.file.Path;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Everything the shared code asks the mod loader. Works before the game has started. */
public final class Platform {
	public static final String ID = "pureforgerust";
	public static final String NAME = "PureForgeRust";
	public static final Logger LOG = LoggerFactory.getLogger(NAME);

	static final boolean NESTED_JARS_IN_MEMORY = true;

	private Platform() {
	}

	static Path gameDir() {
		return FMLPaths.GAMEDIR.get();
	}

	static boolean hasMod(String id) {
		return LoadedMods.file(id) != null;
	}

	static boolean isClient() {
		return FMLEnvironment.dist.isClient();
	}

	static String versions() {
		return NAME + " " + LoadedMods.file(ID).versionString() + ", Minecraft " + FMLLoader.versionInfo().mcVersion()
				+ ", Forge " + FMLLoader.versionInfo().forgeVersion();
	}
}
