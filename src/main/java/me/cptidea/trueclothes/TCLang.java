package me.cptidea.trueclothes;

import net.neoforged.fml.loading.FMLEnvironment;

/** Current language code for resolving inline names; falls back to en_us off-client. */
public final class TCLang {
    public static String current() {
        if (FMLEnvironment.dist.isClient()) {
            return me.cptidea.trueclothes.client.ClientLang.code();
        }
        return "en_us";
    }

    private TCLang() {}
}
