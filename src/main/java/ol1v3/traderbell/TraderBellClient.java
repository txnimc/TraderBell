package ol1v3.traderbell;

import ol1v3.traderbell.config.AllConfigs;

/** Client-only setup, called by each loader's client entry after {@link TraderBell#init}. Never runs on a dedicated server. */
public final class TraderBellClient {
    private TraderBellClient() {
    }

    public static void init() {
        AllConfigs.register();
        TraderBell.LOG.info("{} client ready", TraderBell.NAME);
    }
}
