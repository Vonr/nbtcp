package com.example.nbtcp;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Nbtcp implements ModInitializer {
	public static final String MOD_ID = "nbtcp";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final ExecutorService EXECUTOR = Executors.newVirtualThreadPerTaskExecutor();

	@Override
	public void onInitialize() {
	}
}
