package io.github.eggohito.kaya.mixin.impl.event.server_resource_loading;

import io.github.eggohito.kaya.event.ServerResourceLoadingEvents;
import net.minecraft.server.ReloadableServerResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReloadableServerResources.class)
public abstract class ReloadableServerResourcesMixin {

	@Inject(method = "updateStaticRegistryTags", at = @At("TAIL"))
	void onFinishLoading(CallbackInfo ci) {
		ServerResourceLoadingEvents.FINISH.invoker().onFinish((ReloadableServerResources) (Object) this);
	}

}
