package ol1v3.traderbell.playtest;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import ol1v3.comparator.api.CheckSet;
import ol1v3.traderbell.client.TraderWatch;
import ol1v3.traderbell.config.AllConfigs;

/**
 * Trader Bell's playtest checks (`java <name> [argument]` in dev/playtest scripts). Only part of dev runs, never of
 * the release jar. They read the counters TraderWatch keeps and ask the game itself whether a trader is outlined.
 */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        // how many traders were announced since the last trader_reset
        ol1v3.comparator.api.Checks.registerWithArgument("trader_announced", arg -> ol1v3.comparator.api.Checks.equal(
            "announced", Integer.parseInt(arg.trim()), TraderWatch.announcements));
        // the toast was shown and the bell rang once per announcement
        ol1v3.comparator.api.Checks.register("trader_toast_and_bell", () -> ol1v3.comparator.api.Checks.result(
            TraderWatch.toasts == TraderWatch.announcements && TraderWatch.bells == TraderWatch.announcements && TraderWatch.toasts > 0,
            TraderWatch.toasts + " toasts, " + TraderWatch.bells + " bells, " + TraderWatch.announcements + " announced"));
        // the nearest trader is drawn with the outline, in the configured color
        ol1v3.comparator.api.Checks.register("trader_outlined", () -> {
            Entity trader = nearestTrader();
            if (trader == null) return ol1v3.comparator.api.Checks.result(false, "no trader in the client world");
            boolean glowing = Minecraft.getInstance().shouldEntityAppearGlowing(trader);
            int color = trader.getTeamColor();
            return ol1v3.comparator.api.Checks.result(glowing && color == TraderWatch.highlightColor(),
                "outlined " + glowing + ", color #" + Integer.toHexString(color) + ", the entity's own glowing flag " + trader.isCurrentlyGlowing());
        });
        ol1v3.comparator.api.Checks.register("trader_not_outlined", () -> {
            Entity trader = nearestTrader();
            if (trader == null) return ol1v3.comparator.api.Checks.result(false, "no trader in the client world");
            boolean glowing = Minecraft.getInstance().shouldEntityAppearGlowing(trader);
            return ol1v3.comparator.api.Checks.result(!glowing, "outlined " + glowing + ", " + TraderWatch.highlightedCount() + " highlighted");
        });
        // forgets announced traders and sets Highlight Seconds (in memory only) for the next part of the script
        ol1v3.comparator.api.Checks.registerWithArgument("trader_reset", arg -> {
            TraderWatch.forget();
            AllConfigs.client().highlightSeconds.set(Integer.parseInt(arg.trim()));
            return ol1v3.comparator.api.Checks.result(true, "highlight seconds " + arg.trim());
        });
    }

    private static Entity nearestTrader() {
        var minecraft = Minecraft.getInstance();
        Entity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            if (!(entity instanceof WanderingTrader)) continue;
            double distance = entity.distanceToSqr(minecraft.player);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }
        return best;
    }
}
