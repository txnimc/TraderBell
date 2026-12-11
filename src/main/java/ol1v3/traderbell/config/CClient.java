package ol1v3.traderbell.config;

import toni.lib.config.ConfigBase;

public class CClient extends ConfigBase {

    public final ConfigInt radius = i(64, 8, 256, "Radius",
        "How close a wandering trader has to be, in blocks, before the bell rings.",
        "The server only tells your game about mobs within its entity tracking range, so very large values change nothing.");

    public final ConfigBool toast = b(true, "Toast", "Show a message in the corner of the screen when a wandering trader arrives.");
    public final ConfigFloat toastSeconds = f(7f, 2f, 30f, "Toast Seconds", "How long the message stays on screen.");
    public final ConfigBool direction = b(true, "Direction", "Say which way the trader is and how far away, under the message.");

    public final ConfigBool sound = b(true, "Sound", "Ring a bell when a wandering trader arrives.");
    public final ConfigString soundId = s("minecraft:block.bell.use", "Sound Id",
        "The sound to play, by its id, for example minecraft:block.bell.use or minecraft:entity.wandering_trader.yes.");
    public final ConfigFloat soundVolume = f(1f, 0f, 2f, "Sound Volume", "Volume of the bell.");
    public final ConfigFloat soundPitch = f(1f, 0.5f, 2f, "Sound Pitch", "Pitch of the bell.");

    public final ConfigBool highlight = b(true, "Highlight", "Outline the trader so you can see it through walls. Only you see the outline.");
    public final ConfigInt highlightSeconds = i(60, 1, 600, "Highlight Seconds", "How long the trader stays outlined.");
    public final ConfigString highlightColor = s("#4FA3E3", "Highlight Color", "Color of the outline, as #RRGGBB.");

    @Override
    public String getName() {
        return "client";
    }
}
