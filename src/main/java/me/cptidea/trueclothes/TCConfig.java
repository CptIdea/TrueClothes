package me.cptidea.trueclothes;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Mod config. Button position is a client preference; dyeing is a common (both-sides) toggle. */
public final class TCConfig {
    // --- CLIENT: inventory button position ---
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec.IntValue BUTTON_X;
    public static final ModConfigSpec.IntValue BUTTON_Y;

    // --- COMMON: dyeing ---
    public static final ModConfigSpec COMMON_SPEC;
    public static final ModConfigSpec.BooleanValue DYEING_ENABLED;

    static {
        ModConfigSpec.Builder client = new ModConfigSpec.Builder();
        client.push("inventoryButton");
        BUTTON_X = client.comment("Clothing button X offset from the inventory window's top-left corner.")
                .defineInRange("x", 59, -10000, 10000);
        BUTTON_Y = client.comment("Clothing button Y offset from the inventory window's top-left corner.")
                .defineInRange("y", 62, -10000, 10000);
        client.pop();
        CLIENT_SPEC = client.build();

        ModConfigSpec.Builder common = new ModConfigSpec.Builder();
        DYEING_ENABLED = common.comment("Allow dyeing clothing (crafting with dyes and the in-screen palette).")
                .define("dyeingEnabled", true);
        COMMON_SPEC = common.build();
    }

    private TCConfig() {}
}
