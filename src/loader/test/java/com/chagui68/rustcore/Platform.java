package com.chagui68.rustcore;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Replaces the loader's own Platform, which needs a running game. */
public final class Platform {
	public static final String ID = "rustcore-test";
	public static final String NAME = "Test";
	public static final Logger LOG = LoggerFactory.getLogger(NAME);
	static final boolean NESTED_JARS_IN_MEMORY = true;
	private static final Path DIR = tempDir();

	public static Path gameDir() {
		return DIR;
	}

	public static boolean hasMod(String id) {
		return false;
	}

	public static boolean isClient() {
		return true;
	}

	private static Path tempDir() {
		try {
			return Files.createTempDirectory(ID);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
