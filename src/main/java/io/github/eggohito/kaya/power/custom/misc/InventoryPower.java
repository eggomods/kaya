package io.github.eggohito.kaya.power.custom.misc;

import com.mojang.datafixers.util.Unit;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import io.github.eggohito.kaya.container_menu.ContainerMenu;
import io.github.eggohito.kaya.power.Power;
import io.github.eggohito.kaya.util.MiscUtil;
import io.github.eggohito.kaya.util.StackInContainer;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface InventoryPower extends Power {

	Component title();

	ContainerMenu menu();

	abstract class Instance<P extends InventoryPower> extends Power.Instance<P> implements Container {

		protected final ContainerMenu menu;
		protected final SimpleContainer container;
		protected final MutableBoolean changed;

		protected Instance(@NotNull P power) {
			super(power);
			this.menu = power.menu();
			this.container = new SimpleContainer(this.menu.size());
			this.changed = new MutableBoolean(true);
			this.container.addListener(ignored -> changed.setTrue());
		}

		@Override
		public void onTick(Entity holder) {

			if (!holder.level().isClientSide()) {
				this.syncData(holder);
			}

			changed.setFalse();

		}

		@Override
		public boolean shouldTick(Entity holder) {
			return changed.isTrue();
		}

		@Override
		public <I> DataResult<Unit> decodeData(DynamicOps<I> ops, MapLike<I> mapInput) {

			DataResult<Unit> identity = DataResult.success(Unit.INSTANCE);
			this.clearContent();

			I itemsInput = mapInput.get("items");

			if (itemsInput == null) {
				return identity;
			}

			DataResult<List<StackInContainer>> itemsResult = StackInContainer.LIST_CODEC.parse(ops, itemsInput);
			identity = identity.apply2stable((unit, ignoredItems) -> unit, itemsResult);

			if (!itemsResult.hasResultOrPartial()) {
				return identity;
			}

			List<StackInContainer> stacksInContainer = itemsResult
				.resultOrPartial()
				.orElseThrow();

			for (var stackInContainer : stacksInContainer) {

				ItemStack stack = stackInContainer.stack();
				this.setItem(stackInContainer.slot(), stack);

				stack.limitSize(this.getMaxStackSize(stack));

			}

			return DataResult.success(Unit.INSTANCE);

		}

		@Override
		public <O> RecordBuilder<O> encodeData(DynamicOps<O> ops, RecordBuilder<O> prefix) {

			List<StackInContainer> converted = new ObjectArrayList<>();
			MiscUtil.iterateList(
				container.getItems(),
				(index, stack) -> {

					if (!stack.isEmpty()) {
						converted.add(new StackInContainer(stack, index));
					}

				}
			);

			return prefix.add("items", StackInContainer.CODEC.listOf().encodeStart(ops, converted));

		}

		@Override
		public int getContainerSize() {
			return container.getContainerSize();
		}

		@Override
		public boolean isEmpty() {
			return container.isEmpty();
		}

		@Override
		public @NotNull ItemStack getItem(int slot) {
			return container.getItem(slot);
		}

		@Override
		public @NotNull ItemStack removeItem(int slot, int amount) {
			return container.removeItem(slot, amount);
		}

		@Override
		public @NotNull ItemStack removeItemNoUpdate(int slot) {
			return container.removeItemNoUpdate(slot);
		}

		@Override
		public void setItem(int slot, ItemStack stack) {
			container.setItem(slot, stack);
		}

		@Override
		public void setChanged() {
			container.setChanged();
		}

		@Override
		public boolean stillValid(Player player) {
			return container.stillValid(player);
		}

		@Override
		public void clearContent() {
			container.clearContent();
		}

	}

}
