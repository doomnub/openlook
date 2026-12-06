package dev.jade.openlook.client;

import net.fabricmc.api.ClientModInitializer;

/** Ornithe/Fabric client entrypoint. This mod never loads on a dedicated server. */
public final class FreeLookMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FreeLookRuntime.initialize();
    }
}
