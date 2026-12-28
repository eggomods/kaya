package io.github.eggohito.kaya.power.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.eggohito.kaya.condition.Condition;
import io.github.eggohito.kaya.condition.custom.ConstantCondition;
import io.github.eggohito.kaya.container_menu.ContainerMenu;
import io.github.eggohito.kaya.context.Context;
import io.github.eggohito.kaya.key.KeyReference;
import io.github.eggohito.kaya.key.KeyState;
import io.github.eggohito.kaya.power.Power;
import io.github.eggohito.kaya.power.custom.misc.InventoryPower;
import io.github.eggohito.kaya.power.custom.misc.PrioritizedPower;
import io.github.eggohito.kaya.provider.custom.bool.BooleanProvider;
import io.github.eggohito.kaya.provider.custom.bool.ConstantBooleanProvider;
import io.github.eggohito.kaya.registry.KayaContainerMenuTypes;
import io.github.eggohito.kaya.registry.KayaPowerTypes;
import io.github.eggohito.kaya.registry.context.KayaContextParameters;
import io.github.eggohito.kaya.util.InventoryUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public record StandaloneInventoryPower(Component title, ContainerMenu menu, Condition dropOnDeathCondition, BooleanProvider recoverable, KeyReference key, int priority, Properties properties) implements InventoryPower, PrioritizedPower<StandaloneInventoryPower> {

	public static final MapCodec<StandaloneInventoryPower> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		ComponentSerialization.CODEC.optionalFieldOf("title", Component.translatable("container.inventory")).forGetter(StandaloneInventoryPower::title),
		ContainerMenu.CODEC.optionalFieldOf("menu", KayaContainerMenuTypes.GENERIC_3X3).forGetter(StandaloneInventoryPower::menu),
		Condition.CODEC.optionalFieldOf("drop_on_death_condition", new ConstantCondition(false)).forGetter(StandaloneInventoryPower::dropOnDeathCondition),
		BooleanProvider.CODEC.optionalFieldOf("recoverable", new ConstantBooleanProvider(true)).forGetter(StandaloneInventoryPower::recoverable),
		KeyReference.CODEC.fieldOf("key").forGetter(StandaloneInventoryPower::key),
		Codec.INT.optionalFieldOf("priority", 0).forGetter(StandaloneInventoryPower::priority),
		Power.propertiesCodecBuilder(true)
	).apply(instance, StandaloneInventoryPower::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, StandaloneInventoryPower> STREAM_CODEC = StreamCodec.composite(
		ComponentSerialization.TRUSTED_STREAM_CODEC, StandaloneInventoryPower::title,
		ContainerMenu.STREAM_CODEC, StandaloneInventoryPower::menu,
		Condition.STREAM_CODEC, StandaloneInventoryPower::dropOnDeathCondition,
		BooleanProvider.STREAM_CODEC, StandaloneInventoryPower::recoverable,
		KeyReference.STREAM_CODEC, StandaloneInventoryPower::key,
		ByteBufCodecs.INT, StandaloneInventoryPower::priority,
		Properties.STREAM_CODEC, StandaloneInventoryPower::properties,
		StandaloneInventoryPower::new
	);

	@Override
	public Type<?> getType() {
		return KayaPowerTypes.INVENTORY;
	}

	@Override
	public Instance createInstance() {
		return new Instance(this);
	}

	public static final class Instance extends InventoryPower.Instance<StandaloneInventoryPower> {

		Instance(@NotNull StandaloneInventoryPower power) {
			super(power);
		}

		@Override
		public void onRevoked(Entity holder) {

			super.onRevoked(holder);
			Context context = this.createHolderContext(holder);

			if (power.recoverable().getBoolean(context.forChild(".recoverable"))) {
				this.dropItemsOnLost(holder);
			}

		}

		public boolean shouldOpen(Context context, KeyState previous, KeyState current) {
			return previous.equals(current)
				&& current.pressed()
				&& this.isActive(context)
				&& power.key().continuouslyPressed(context, previous, current);
		}

		public boolean open(Player holder) {
			return holder.openMenu(new SimpleMenuProvider(menu.constructor(this), power.title())).isPresent();
		}

		public boolean shouldDropOnDeath(Context context) {
			return this.isActive(context)
				&& power.dropOnDeathCondition().test(context.forChild(".drop_on_death_condition"));
		}

		public void dropItemsOnLost(Entity holder) {

			if (!(holder.level() instanceof ServerLevel serverLevel)) {
				return;
			}

			for (int i = 0; i < this.getContainerSize(); i++) {

				ItemStack droppedItem = this.removeItemNoUpdate(i);

				if (holder instanceof Player player) {
					player.getInventory().placeItemBackInInventory(droppedItem);
				}

				else {
					InventoryUtil.dropItem(serverLevel, holder, droppedItem, true, true, 0);
				}

			}

		}

		public void dropItemsOnDeath(Entity holder) {

			if (!(holder.level() instanceof ServerLevel serverLevel)) {
				return;
			}

			for (int index = 0; index < this.getContainerSize(); index++) {

				Context itemContext = this.createHolderContextBuilder(holder)
					.withRequired(KayaContextParameters.ITEM_IN_CONTAINER, this.getItem(index))
					.build(serverLevel);

				if (this.shouldDropOnDeath(itemContext)) {
					InventoryUtil.dropItem(serverLevel, holder, this.removeItemNoUpdate(index), true, true);
				}

			}

		}

	}

}
