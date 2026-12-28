package io.github.eggohito.kaya.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public final class ItemUtil {

	public static SlotAccess createSlot(ItemStack stack) {
		return new SlotAccess() {

			ItemStack cache = stack.copy();

			@Override
			public @NotNull ItemStack get() {
				return cache;
			}

			@Override
			public boolean set(ItemStack carried) {

				boolean same = ItemStack.isSameItemSameComponents(cache, carried);
				cache = carried.copy();

				return !same;

			}

		};
	}

	public static boolean plop(ServerLevel level, Vec3 position, ItemStack stack, Consumer<ItemEntity> postPlop) {

		if (stack.isEmpty()) {
			return false;
		}

		ItemEntity itemEntity = new ItemEntity(EntityType.ITEM, level);
		itemEntity.setItem(stack);
		itemEntity.setPos(position);

		randomMotion(level.getRandom(), itemEntity);
		boolean added = level.addFreshEntity(itemEntity);

		if (added) {
			postPlop.accept(itemEntity);
		}

		return added;

	}

	public static void randomMotion(RandomSource random, ItemEntity itemEntity) {
		itemEntity.setDeltaMovement(random.nextDouble() * 0.2 - 0.1, 0.2, random.nextDouble() * 0.2 - 0.1);
	}

}
