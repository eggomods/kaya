package io.github.eggohito.kaya.provider.manager;

import com.google.common.collect.ImmutableMap;
import io.github.eggohito.kaya.provider.ValueProvider;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class ClientValueProviderManager<P extends ValueProvider<?>> extends ServerValueProviderManager<P> {

	public ClientValueProviderManager(String name, ValueProvider.Kind<P> kind) {
		super(name, kind);
	}

	public ClientValueProviderManager(ValueProvider.Kind<P> kind) {
		super(kind, "Client", "ProviderManager");
	}

	@Override
	public void init() {

		super.init();

		ClientPlayNetworking.registerGlobalReceiver(this.packetType, (payload, context) -> this.receive(payload));
		ClientPlayConnectionEvents.DISCONNECT.register(this.getFabricId(), (handler, client) -> this.clear());

	}

	private void receive(ClientboundUpdateValueProvidersPacket payload) {
		this.contents = ImmutableMap.copyOf(payload.contents());
	}

	private void clear() {
		this.contents = ImmutableMap.of();
	}

}
