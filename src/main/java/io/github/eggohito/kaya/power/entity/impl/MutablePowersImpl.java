package io.github.eggohito.kaya.power.entity.impl;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSetMultimap;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.SetMultimap;
import io.github.eggohito.kaya.attachment.entity.PowersAttachment;
import io.github.eggohito.kaya.power.Power;
import io.github.eggohito.kaya.power.PowerIdentifier;
import io.github.eggohito.kaya.power.custom.MultiplePower;
import io.github.eggohito.kaya.power.entity.MutablePowers;
import io.github.eggohito.kaya.power.manager.PowerManager;
import io.github.eggohito.kaya.registry.attachment.KayaEntityAttachments;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Objects;

@SuppressWarnings("UnstableApiUsage")
public final class MutablePowersImpl extends AbstractPowers implements MutablePowers {

	private boolean changed = false;

	MutablePowersImpl(Entity holder, Map<PowerIdentifier, Power.Instance<?>> instances, SetMultimap<PowerIdentifier, ResourceLocation> sources) {
		super(holder, instances, sources);
	}

	@Override
	public boolean grant(PowerIdentifier id, ResourceLocation source) {
		return !holder.level().isClientSide()
			&& this.grantInternal(id, source);
	}

	@Override
	public boolean revoke(PowerIdentifier id, ResourceLocation source) {
		return !holder.level().isClientSide()
			&& this.revokeInternal(id, source);
	}

	@Override
	public void close() {

		if (!holder.level().isClientSide() && changed) {

			if (instances.isEmpty() || sources.isEmpty()) {
				this.holder.removeAttached(KayaEntityAttachments.POWERS);
			}

			else {
				this.holder.setAttached(KayaEntityAttachments.POWERS, new PowersAttachment(ImmutableMap.copyOf(this.instances), ImmutableSetMultimap.copyOf(this.sources)));
			}

		}

		this.changed = false;

	}

	private boolean grantInternal(PowerIdentifier id, ResourceLocation source) {

		if (!PowerManager.getInstance().contains(id) || !this.sources.put(id, source)) {
			return false;
		}

		Power power = PowerManager.getInstance().get(id).value();
		this.instances.computeIfAbsent(id, k -> power.createInstance());

		if (power instanceof MultiplePower multiplePower) {

			for (var subPower : multiplePower.subPowers()) {
				this.grantInternal(subPower.id(), source);
			}

		}

		return this.changed = true;

	}

	private boolean revokeInternal(PowerIdentifier id, ResourceLocation source) {

		if (!sources.remove(id, source) || instances.get(id) == null) {
			return false;
		}

		if (Objects.requireNonNull(instances.remove(id)).power() instanceof MultiplePower multiplePower) {

			for (var subPower : multiplePower.subPowers()) {
				this.revokeInternal(subPower.id(), source);
			}

		}

		return this.changed = true;

	}


	public static MutablePowers of(@NotNull Entity holder) {

		PowersAttachment attachment = holder.getAttached(KayaEntityAttachments.POWERS);

		Map<PowerIdentifier, Power.Instance<?>> instances = new Object2ObjectLinkedOpenHashMap<>();
		SetMultimap<PowerIdentifier, ResourceLocation> sources = LinkedHashMultimap.create();

		if (attachment != null) {
			instances.putAll(attachment.instances());
			sources.putAll(attachment.sources());
		}

		return new MutablePowersImpl(holder, instances, sources);

	}

}
