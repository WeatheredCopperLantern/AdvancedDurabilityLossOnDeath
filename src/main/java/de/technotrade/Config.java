package de.technotrade;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;

public class Config {

	public static final BuilderCodec<Config> CODEC = BuilderCodec.builder(Config.class, Config::new)
		.append(
			new KeyedCodec<>("AffectArmorSlots", Codec.BOOLEAN),
			(config, value) -> config.affectArmorSlots = value,
			(config) -> config.affectArmorSlots
		).add()
		.append(
			new KeyedCodec<>("AffectHotbarSlots", Codec.BOOLEAN),
			(config, value) -> config.affectHotbarSlots = value,
			(config) -> config.affectHotbarSlots
		).add()
		.append(
			new KeyedCodec<>("AffectInventorySlots", Codec.BOOLEAN),
			(config, value) -> config.affectInventorySlots = value,
			(config) -> config.affectInventorySlots
		).add()
		.append(
			new KeyedCodec<>("AffectBackpackSlots", Codec.BOOLEAN),
			(config, value) -> config.affectBackpackSlots = value,
			(config) -> config.affectBackpackSlots
		).add()
		.append(
			new KeyedCodec<>("AffectUtilitySlots", Codec.BOOLEAN),
			(config, value) -> config.affectUtilitySlots = value,
			(config) -> config.affectUtilitySlots
		).add()
		.build();

	private boolean affectArmorSlots = true;
	private boolean affectHotbarSlots;
	private boolean affectInventorySlots;
	private boolean affectBackpackSlots;
	private boolean affectUtilitySlots;

	private Config() {
	}

	public boolean affectArmorSlots() {
		return affectArmorSlots;
	}

	public boolean affectHotbarSlots() {
		return affectHotbarSlots;
	}

	public boolean affectInventorySlots() {
		return affectInventorySlots;
	}

	public boolean affectBackpackSlots() {
		return affectBackpackSlots;
	}

	public boolean affectUtilitySlots() {
		return affectUtilitySlots;
	}
}
