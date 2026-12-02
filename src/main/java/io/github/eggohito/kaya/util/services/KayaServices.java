package io.github.eggohito.kaya.util.services;

import io.github.eggohito.kaya.util.services.manager.KayaManagers;
import io.github.eggohito.kaya.util.services.manager.KayaServerManagers;

public final class KayaServices {

	public static final KayaManagers MANAGERS = ServiceHelper.loadOptionally(KayaManagers.class).orElseGet(KayaServerManagers::new);

}
