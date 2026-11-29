package io.github.eggohito.kaya.recipe;

import io.github.eggohito.kaya.duck.internal.PowerRecipeDisplayHolder;
import io.github.eggohito.kaya.power.PowerIdentifier;
import io.github.eggohito.kaya.power.custom.CraftingRecipePower;
import io.github.eggohito.kaya.power.entity.Powers;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import lombok.Getter;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Getter
public class PowerStackedItemContents extends StackedItemContents {

	private final Player entity;
	private final PowerRecipeDisplayHolder displayHolder;

	public PowerStackedItemContents(Player entity, StackedItemContents delegate, PowerRecipeDisplayHolder displayHolder) {
		this.entity = entity;
		this.raw = delegate.raw;
		this.displayHolder = displayHolder;
	}

	public boolean canCraft(RecipeDisplayId display, List<? extends StackedContents.IngredientInfo<Holder<Item>>> ingredients, int maxCount, @Nullable StackedContents.Output<Holder<Item>> output) {
		return this.raw.tryPick(ingredients, maxCount, output)
			&& this.matches(display);
	}

	private boolean matches(RecipeDisplayId display) {

		Int2ObjectMap<PowerIdentifier> powerIds = this.getDisplayHolder().kaya$getPowerIdsByIndex();
		PowerIdentifier candidate = powerIds.get(display.index());

		return candidate != null && Powers.getOptional(this.getEntity())
			.flatMap(powers -> powers.getOptionalInstance(candidate))
			.filter(CraftingRecipePower.Instance.class::isInstance)
			.isPresent();

	}

}
