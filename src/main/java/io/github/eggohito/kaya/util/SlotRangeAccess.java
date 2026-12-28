package io.github.eggohito.kaya.util;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Iterators;
import it.unimi.dsi.fastutil.ints.IntCollection;
import it.unimi.dsi.fastutil.ints.IntIterator;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.inventory.SlotRange;

import java.util.function.IntFunction;

public interface SlotRangeAccess extends Iterable<SlotAccess> {

	SlotRangeAccess EMPTY = MiscUtil::emptyIterator;

	static SlotRangeAccess forContainer(Container container) {
		return () -> new AbstractIterator<>() {

			int index = 0;

			@Override
			protected SlotAccess computeNext() {

				if (index < container.getContainerSize()) {
					return SlotAccess.forContainer(container, index++);
				}

				else {
					return endOfData();
				}

			}

		};
	}

	static SlotRangeAccess forContainer(Container container, SlotRange range) {
		return of(
			slot -> slot >= 0 && slot < container.getContainerSize()
				? SlotAccess.forContainer(container, slot)
				: SlotAccess.NULL,
			range.slots()
		);
	}

	static SlotRangeAccess forEntity(Entity entity, SlotRange range) {
		return of(entity::getSlot, range.slots());
	}

	static SlotRangeAccess singleton(SlotAccess slot) {
		return () -> Iterators.singletonIterator(slot);
	}

	static SlotRangeAccess of(IntFunction<SlotAccess> getter, IntCollection slots) {
		return () -> new AbstractIterator<>() {

			final IntIterator slotIterator = slots.iterator();

			@Override
			protected SlotAccess computeNext() {

				while (slotIterator.hasNext()) {

					int slot = slotIterator.nextInt();
					SlotAccess access = getter.apply(slot);

					if (access != SlotAccess.NULL) {
						return access;
					}

				}

				return endOfData();

			}

		};
	}

}
