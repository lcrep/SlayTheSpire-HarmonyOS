package sts2regent.util;

import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.core.Settings.GameLanguage;

public final class L {
    private L() {
    }

    public static boolean zh() {
        GameLanguage var0 = Settings.language;
        return var0 == null || var0 == GameLanguage.ZHS;
    }

    public static String s(String var0, String var1) {
        return zh() ? var0 : var1;
    }
}
