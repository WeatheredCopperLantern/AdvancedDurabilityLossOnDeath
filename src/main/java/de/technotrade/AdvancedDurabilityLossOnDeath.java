package de.technotrade;

import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

import javax.annotation.Nonnull;

public class AdvancedDurabilityLossOnDeath extends JavaPlugin {

	private static com.hypixel.hytale.server.core.util.Config<Config> config = null;

	public AdvancedDurabilityLossOnDeath(@Nonnull JavaPluginInit init) {
		super(init);
		config = this.withConfig("config", Config.CODEC);
	}

	@Override
	protected void setup() {
		config.save();
		getEntityStoreRegistry().registerSystem(new DeathDurabilitySystem());
		getEntityStoreRegistry().registerSystem(new DeathDurabilitySystem.RestoreDisplayedPercentage());
	}

	public static com.hypixel.hytale.server.core.util.Config<Config> getConfig() {
		return config;
	}
}