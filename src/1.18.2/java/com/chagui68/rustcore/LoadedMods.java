package com.chagui68.rustcore;

import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.loading.moddiscovery.ModFileInfo;

/** The list of mods, which Forge already has when the mixins are chosen. */
final class LoadedMods {
	private LoadedMods() {
	}

	/** Null when the mod is not installed. */
	static ModFileInfo file(String id) {
		return LoadingModList.get().getModFileById(id);
	}
}
