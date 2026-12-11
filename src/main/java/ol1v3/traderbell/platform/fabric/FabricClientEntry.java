package ol1v3.traderbell.platform.fabric;

//? fabric {
import ol1v3.traderbell.TraderBellClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TraderBellClient.init();
    }
}
//?}
