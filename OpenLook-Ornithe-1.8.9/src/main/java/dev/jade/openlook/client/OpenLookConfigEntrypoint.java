package dev.jade.openlook.client;

import org.polyfrost.oneconfig.api.config.v1.ConfigEntrypoint;

/** OneConfig discovers this entrypoint only when OneConfig is installed. */
public final class OpenLookConfigEntrypoint implements ConfigEntrypoint {
    @Override
    public void registerConfigs(Context context) {
        context.register(new OpenLookOneConfig());
    }
}
