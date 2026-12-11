package ol1v3.traderbell.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import ol1v3.traderbell.TraderBell;
import ol1v3.traderbell.config.AllConfigs;
import ol1v3.traderbell.config.CClient;
import toni.immersivemessages.api.ImmersiveMessage;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Client-side watch for wandering traders. Every few ticks it looks through the entities the server has sent this
 * client; a trader within the radius that was not seen before gets the toast, the bell and the outline. Nothing is
 * sent to or needed from the server, so it works on any server, vanilla included.
 */
public final class TraderWatch {
    private static final int SCAN_EVERY = 10;
    private static final int REMEMBERED = 256;
    private static final int TITLES = 6;

    /** Traders already announced, kept across worlds until the game closes, so rejoining doesn't ring again. */
    private static final Set<UUID> announced = new LinkedHashSet<>();
    /** Outlined traders and the client tick their outline ends at. */
    private static final Map<UUID, Long> highlighted = new HashMap<>();

    private static long ticks;
    private static ClientLevel lastLevel;

    // counters for the playtest checks
    public static int toasts, bells, announcements;

    private TraderWatch() {
    }

    public static void tick(Minecraft minecraft) {
        ticks++;
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level != lastLevel) {
            lastLevel = level;
            highlighted.clear();
        }
        if (level == null || player == null) return;

        if (!highlighted.isEmpty()) highlighted.values().removeIf(end -> end <= ticks);
        if (ticks % SCAN_EVERY != 0) return;

        CClient config = AllConfigs.client();
        double radius = config.radius.get();
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof WanderingTrader trader) || !trader.isAlive()) continue;
            if (announced.contains(trader.getUUID())) continue;
            if (trader.distanceToSqr(player) > radius * radius) continue;
            announce(minecraft, player, trader, config);
        }
    }

    private static void announce(Minecraft minecraft, LocalPlayer player, WanderingTrader trader, CClient config) {
        announced.add(trader.getUUID());
        if (announced.size() > REMEMBERED) announced.remove(announced.iterator().next());
        announcements++;

        if (config.highlight.get()) highlighted.put(trader.getUUID(), ticks + config.highlightSeconds.get() * 20L);
        if (config.toast.get()) showToast(player, trader, config);
        if (config.sound.get()) ringBell(minecraft, config);
    }

    private static void showToast(LocalPlayer player, WanderingTrader trader, CClient config) {
        String title = Component.translatable("traderbell.toast.title." + (1 + player.getRandom().nextInt(TITLES))).getString();
        String subtitle = "";
        if (config.direction.get()) {
            double dx = trader.getX() - player.getX(), dz = trader.getZ() - player.getZ();
            int distance = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
            subtitle = distance < 6
                ? Component.translatable("traderbell.toast.here").getString()
                : Component.translatable("traderbell.toast.direction", distance,
                    Component.translatable("traderbell.direction." + compass(dx, dz))).getString();
        }
        ImmersiveMessage.toast(config.toastSeconds.get().floatValue(), title, subtitle).sendLocal(player);
        toasts++;
    }

    /** One of eight compass points; Minecraft's north is -z, east is +x. */
    static String compass(double dx, double dz) {
        double degrees = Math.toDegrees(Math.atan2(dx, -dz));
        int index = (int) Math.round(((degrees % 360) + 360) % 360 / 45) % 8;
        return new String[]{"north", "north_east", "east", "south_east", "south", "south_west", "west", "north_west"}[index];
    }

    private static void ringBell(Minecraft minecraft, CClient config) {
        Identifier id = Identifier.tryParse(config.soundId.get().trim());
        if (id == null) {
            TraderBell.LOG.warn("Sound Id '{}' is not a valid id", config.soundId.get());
            return;
        }
        SoundEvent sound = SoundEvent.createVariableRangeEvent(id);
        float pitch = config.soundPitch.get().floatValue(), volume = config.soundVolume.get().floatValue();
        //? if >=26.4 {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(sound), pitch, volume));
        //?} else {
        /*minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
        *///?}
        bells++;
    }

    public static boolean isHighlighted(Entity entity) {
        return !highlighted.isEmpty() && highlighted.containsKey(entity.getUUID());
    }

    public static int highlightColor() {
        String value = AllConfigs.client().highlightColor.get().trim();
        if (value.startsWith("#")) value = value.substring(1);
        try {
            return Integer.parseInt(value, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return 0x4FA3E3;
        }
    }

    // playtest hooks
    public static int highlightedCount() {
        return highlighted.size();
    }

    public static void forget() {
        announced.clear();
        highlighted.clear();
        toasts = bells = announcements = 0;
    }
}
