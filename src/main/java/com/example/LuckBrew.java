package com.example;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LuckBrew implements ModInitializer {
	public static final String MOD_ID = "luckbrew";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		FishingLoot.register();
		LuckPerks.register();
		BlockLuckPerks.register();
		LOGGER.info("[{}] initialized", MOD_ID);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
