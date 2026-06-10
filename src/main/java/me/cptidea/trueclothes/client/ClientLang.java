package me.cptidea.trueclothes.client;

import net.minecraft.client.Minecraft;

/** Client-only: the active language code (e.g. "ru_ru"); "en_us" if unavailable. */
public final class ClientLang {
    public static String code() {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.options != null && mc.options.languageCode != null) {
            return mc.options.languageCode;
        }
        return "en_us";
    }

    private ClientLang() {}
}
