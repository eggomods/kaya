package io.github.eggohito.kaya.power.entity.impl;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSetMultimap;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.SetMultimap;
import io.github.eggohito.kaya.Kaya;
import io.github.eggohito.kaya.attachment.entity.PowersAttachment;
import io.github.eggohito.kaya.event.ServerResourceLoadingEvents;
import io.github.eggohito.kaya.network.packet.clientbound.ClientboundUpdatePowerDataPacket;
import io.github.eggohito.kaya.power.Power;
import io.github.eggohito.kaya.power.PowerIdentifier;
import io.github.eggohito.kaya.power.custom.MultiplePower;
import io.github.eggohito.kaya.power.entity.MutablePowers;
import io.github.eggohito.kaya.power.manager.PowerManager;
import io.github.eggohito.kaya.registry.attachment.KayaEntityAttachments;
import io.github.eggohito.kaya.util.MiscUtil;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.apache.commons.lang3.function.Consumers;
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


	private static void onResourceReload(ServerPlayer player, boolean joined) {

		if (joined) {
			return;
		}

		for (var level : player.server.getAllLevels()) {

			for (var entity : level.getAllEntities()) {
				onReload(entity);
			}

		}

	}

	private static void onReload(Entity holder) {

		MutablePowers mutable = MutablePowers.getNullable(holder);
		RegistryOps<Tag> ops = holder.registryAccess().createSerializationContext(NbtOps.INSTANCE);

		if (mutable == null) {
			return;
		}

		Map<PowerIdentifier, Tag> pendingDataSync = new Object2ObjectOpenHashMap<>();
		Map<PowerIdentifier, Power.Type<?>> oldTypes = new Object2ObjectOpenHashMap<>();

		try (mutable) {

			//  revoke all powers, and cache its previous data and type
			//  (unregistered powers will not have its type or data cached and stays removed)
			for (var id : mutable.getAllIds()) {

				if (!PowerManager.getInstance().contains(id)) {

					for (var source : mutable.getSources(id)) {
						mutable.revoke(id, source);
					}

					Kaya.LOGGER.warn("Removed unregistered {} from entity {}!", id.asDisplayString(false), holder.getName().getString());

				}

				else {

					Power.Instance<?> oldInstance = mutable.getInstance(id);
					Power.Type<?> oldType = oldInstance.power().getType();

					oldTypes.put(id, oldType);
					MiscUtil.handleResult(
						oldInstance.encodeData(ops),
						tag -> pendingDataSync.put(id, tag),
						warning -> Kaya.LOGGER.warn("Found warnings while encoding old data of {} from entity {} during the update process: {}", id.asDisplayString(false), holder.getName().getString(), warning),
						error -> Kaya.LOGGER.warn("Could not encode old data of {} from entity {} during the update process (skipping): {}", id.asDisplayString(false), holder.getName().getString(), error)
					);

				}

			}

			//  grant all powers back and check if it's previous and current type is the same. if so, try to decode
			//  and migrate its previous cached data
			for (var id : mutable.getAllIds()) {

				for (var source : mutable.getSources(id)) {
					mutable.revoke(id, source);
					mutable.grant(id, source);
				}

				if (pendingDataSync.containsKey(id)) {

					Tag oldData = pendingDataSync.get(id);
					Power.Instance<?> newInstance = mutable.getInstance(id);

					if (Objects.equals(oldTypes.get(id), newInstance.power().getType())) {
						MiscUtil.handleResult(
							newInstance.decodeData(ops, oldData),
							Consumers.nop(),
							warning -> Kaya.LOGGER.warn("Found warnings while decoding old data of {} from entity {} during the reloading process: {}", id.asDisplayString(false), holder.getName().getString(), warning),
							error -> Kaya.LOGGER.warn("Could not decode old data of {} from entity {} during the reloading process (skipping): {}", id.asDisplayString(false), holder.getName().getString(), error)
						);
					}

					else {
						Kaya.LOGGER.warn("Could not transfer old data of {} from entity {}, as it is now using a different type!", id.asDisplayString(false), holder.getName().getString());
					}

				}

			}

		}

		if (!pendingDataSync.isEmpty()) {
			MiscUtil.broadcastCustomToAll(holder, () -> new ClientboundUpdatePowerDataPacket(holder.getId(), pendingDataSync));
		}

	}


	static {
		ServerResourceLoadingEvents.RELOAD.addPhaseOrdering(PowerManager.ID, ID);
		ServerResourceLoadingEvents.RELOAD.register(ID, MutablePowersImpl::onResourceReload);
	}

}
