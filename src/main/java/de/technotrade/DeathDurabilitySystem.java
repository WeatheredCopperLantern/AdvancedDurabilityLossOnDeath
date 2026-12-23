package de.technotrade;

import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.dependency.Dependency;
import com.hypixel.hytale.component.dependency.Order;
import com.hypixel.hytale.component.dependency.SystemDependency;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.server.core.entity.ItemUtils;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathComponent;
import com.hypixel.hytale.server.core.modules.entity.damage.DeathSystems;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class DeathDurabilitySystem extends DeathSystems.OnDeathSystem {

	/**
	 * The durability loss percentage each dying player had before it was set to 0,
	 * kept until {@link RestoreDisplayedPercentage} puts it back for the respawn screen.
	 * Concurrent because each world ticks on its own thread.
	 */
	private static final Map<Ref<EntityStore>, Double> ORIGINAL_PERCENTAGES = new ConcurrentHashMap<>();

	@Nonnull
	private static final Set<Dependency<EntityStore>> DEPENDENCIES = Set.of(
		new SystemDependency<>(Order.AFTER, DeathSystems.PlayerDropItemsConfig.class),
		new SystemDependency<>(Order.BEFORE, DeathSystems.DropPlayerDeathItems.class)
	);

	@Nonnull
	@Override
	public Query<EntityStore> getQuery() {
		return Query.and(Player.getComponentType());
	}

	@Nonnull
	@Override
	public Set<Dependency<EntityStore>> getDependencies() {
		return DEPENDENCIES;
	}

	@Override
	public void onComponentAdded(@Nonnull Ref<EntityStore> ref, @Nonnull DeathComponent death, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
		final double durabilityLossPercent = death.getItemsDurabilityLossPercentage();
		ORIGINAL_PERCENTAGES.put(ref, durabilityLossPercent);
		// Disable vanilla durability loss for this death
		death.setItemsDurabilityLossPercentage(0.0);

		if (durabilityLossPercent <= 0.0 || !ItemUtils.canDecreaseItemStackDurability(ref, store)) {
			return;
		}

		final Config config = AdvancedDurabilityLossOnDeath.getConfig().get();
		final double lossRatio = durabilityLossPercent / 100.0;
		boolean armorBroken = false;

		if (config.affectArmorSlots()) {
			armorBroken = applyLoss(ref, store, InventoryComponent.Armor.getComponentType(), lossRatio);
		}
		if (config.affectHotbarSlots()) {
			applyLoss(ref, store, InventoryComponent.Hotbar.getComponentType(), lossRatio);
		}
		if (config.affectInventorySlots()) {
			applyLoss(ref, store, InventoryComponent.Storage.getComponentType(), lossRatio);
		}
		if (config.affectBackpackSlots()) {
			applyLoss(ref, store, InventoryComponent.Backpack.getComponentType(), lossRatio);
		}
		if (config.affectUtilitySlots()) {
			applyLoss(ref, store, InventoryComponent.Utility.getComponentType(), lossRatio);
		}

		// Broken armor no longer grants stats, so recalculate them (as vanilla does).
		if (armorBroken) {
			EntityStatMap statMap = commandBuffer.getComponent(ref, EntityStatMap.getComponentType());
			if (statMap != null) {
				statMap.getStatModifiersManager().scheduleRecalculate();
			}
		}
	}

	/**
	 * Applies the durability loss to every eligible item in one inventory section.
	 *
	 * @return true if something broke as a result
	 */
	private static boolean applyLoss(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store, @Nonnull ComponentType<EntityStore, ? extends InventoryComponent> type, double lossRatio) {
		InventoryComponent component = store.getComponent(ref, type);
		if (component == null) {
			return false;
		}

		ItemContainer container = component.getInventory();
		boolean somethingBroke = false;

		for (short slot = 0; slot < container.getCapacity(); slot++) {
			ItemStack item = container.getItemStack(slot);

			if (ItemStack.isEmpty(item) || !item.isValid() || item.getMaxDurability() <= 0 || item.isUnbreakable() || item.isBroken() || !item.getItem().getDurabilityLossOnDeath()) {
				continue;
			}

			double durabilityLoss = item.getMaxDurability() * lossRatio;
			var transaction = ItemUtils.updateItemStackDurability(ref, item, container, slot, -durabilityLoss, store);

			if (!somethingBroke && transaction.succeeded() && transaction.getSlotAfter() != null && transaction.getSlotAfter().isBroken()) {
				somethingBroke = true;
			}
		}

		return somethingBroke;
	}

	/**
	 * Restores the percentage on the DeathComponent after vanilla has run, so the
	 * respawn screen still shows the durability loss that was applied instead of 0%.
	 * Runs before the death screen opens, since it reads the percentage right away.
	 */
	public static class RestoreDisplayedPercentage extends DeathSystems.OnDeathSystem {

		@Nonnull
		private static final Set<Dependency<EntityStore>> DEPENDENCIES = Set.of(
			new SystemDependency<>(Order.AFTER, DeathSystems.DropPlayerDeathItems.class),
			new SystemDependency<>(Order.BEFORE, DeathSystems.PlayerDeathScreen.class)
		);

		@Nonnull
		@Override
		public Query<EntityStore> getQuery() {
			return Query.and(Player.getComponentType());
		}

		@Nonnull
		@Override
		public Set<Dependency<EntityStore>> getDependencies() {
			return DEPENDENCIES;
		}

		@Override
		public void onComponentAdded(@Nonnull Ref<EntityStore> ref, @Nonnull DeathComponent death, @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer) {
			Double original = ORIGINAL_PERCENTAGES.remove(ref);
			if (original != null) {
				death.setItemsDurabilityLossPercentage(original);
			}
		}
	}
}
