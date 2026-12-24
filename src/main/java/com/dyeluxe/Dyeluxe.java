package com.dyeluxe;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.Identifier;

public final class Dyeluxe {
	public static final String ID = "dyeluxe";
	public static final Logger LOGGER = LoggerFactory.getLogger("Dyeluxe");

	private Dyeluxe() {}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}
}
